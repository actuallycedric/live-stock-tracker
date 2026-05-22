package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import com.clarencecesante.live_stock_tracker.repository.SnapshotRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PricePollerService {

    HoldingRepository holdingRepository;
    PortfolioRepository portfolioRepository;
    SnapshotRepository snapshotRepository;
    FinnhubClient finnhubClient;
    SimpMessagingTemplate template;

    @Autowired
    public PricePollerService(SimpMessagingTemplate template, SnapshotRepository snapshotRepository, FinnhubClient finnhubClient, PortfolioRepository portfolioRepository, HoldingRepository holdingRepository){
        this.finnhubClient = finnhubClient;
        this.snapshotRepository = snapshotRepository;
        this.holdingRepository = holdingRepository;
        this.portfolioRepository = portfolioRepository;
        this.template = template;
    }

    public Set<String> findAllUniqueHoldings(){
        Set<String> uniqueHoldings = new HashSet<>();

        List<Holding> holdings = holdingRepository.findDistinctByTicker();

        uniqueHoldings = holdings.stream().map(Holding::getTicker).collect(Collectors.toSet());

        return uniqueHoldings;
    }

    @Transactional
    @Scheduled(fixedRate = 15000)
    void logPrices(){
        Set<String> tickers = findAllUniqueHoldings();
        Map<String, String> stompData = new HashMap<>();

        snapshotRepository.deleteByTimeBefore(LocalDateTime.now().minusHours(24));

        tickers.forEach(t -> {
            String price = finnhubClient.getCurrentStockPrice(t).getC();

            PriceSnapshot snapshot = new PriceSnapshot();
            snapshot.setPrice(new BigDecimal(price));
            snapshot.setTicker(t);
            snapshot.setTime(LocalDateTime.now());

            stompData.put(t, price);

            snapshotRepository.save(snapshot);
        });

        template.convertAndSend("/topic/prices", stompData);
    }
}
