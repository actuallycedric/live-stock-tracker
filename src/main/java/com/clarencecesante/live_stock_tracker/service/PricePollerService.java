package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import com.clarencecesante.live_stock_tracker.repository.SnapshotRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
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
    Logger logger = LoggerFactory.getLogger(LoggerFactory.class);

    @Autowired
    public PricePollerService(SimpMessagingTemplate template, SnapshotRepository snapshotRepository, FinnhubClient finnhubClient, PortfolioRepository portfolioRepository, HoldingRepository holdingRepository){
        this.finnhubClient = finnhubClient;
        this.snapshotRepository = snapshotRepository;
        this.holdingRepository = holdingRepository;
        this.portfolioRepository = portfolioRepository;
        this.template = template;
    }

    public List<String> findAllUniqueHoldings(){

        List<String> holdings = holdingRepository.findDistinctByTicker();

        return holdings;
    }

    @Transactional
    @Scheduled(fixedRate = 15000)
    void logPrices(){
        LocalDateTime now = LocalDateTime.now();
        boolean isWeekend = (now.getDayOfWeek() == DayOfWeek.SATURDAY || now.getDayOfWeek() == DayOfWeek.SUNDAY);
        List<String> tickers = findAllUniqueHoldings();
        Map<String, String> stompData = new HashMap<>();


        snapshotRepository.deleteByTimeBefore(LocalDateTime.now().minusHours(24));

        tickers.forEach(t -> {
            try{
                String price = finnhubClient.getCurrentStockPrice(t).getC();

                PriceSnapshot snapshot = new PriceSnapshot();
                snapshot.setPrice(new BigDecimal(price));
                snapshot.setTicker(t);
                snapshot.setTime(LocalDateTime.now());

                stompData.put(t, price);

                snapshotRepository.save(snapshot);
            }
            catch(RestClientException e){
                logger.warn("Something occurred when fetching the price for ticker " + t, e);
            }
        });


        template.convertAndSend("/topic/prices", stompData);
    }
}
