package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.HoldingResponse;
import com.clarencecesante.live_stock_tracker.dto.StompPayload;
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
    StockTrackerService stockTrackerService;

    @Autowired
    public PricePollerService(SimpMessagingTemplate template, SnapshotRepository snapshotRepository, FinnhubClient finnhubClient, PortfolioRepository portfolioRepository, HoldingRepository holdingRepository, StockTrackerService stockTrackerService){
        this.finnhubClient = finnhubClient;
        this.snapshotRepository = snapshotRepository;
        this.holdingRepository = holdingRepository;
        this.portfolioRepository = portfolioRepository;
        this.template = template;
        this.stockTrackerService = stockTrackerService;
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

        snapshotRepository.deleteByTimeBefore(LocalDateTime.now().minusHours(24));

        Map<String, String> priceData = new HashMap<>();

        tickers.forEach(t -> {
            try{
                String price = finnhubClient.getCurrentStockPrice(t).getC();

                if(price == null){
                    BigDecimal latestSnapshotPrice = snapshotRepository.findFirstByTickerOrderByTimeDesc(t).getPrice();

                    price = latestSnapshotPrice.toString();
                }

                PriceSnapshot snapshot = new PriceSnapshot();
                snapshot.setPrice(new BigDecimal(price));
                snapshot.setTicker(t);
                snapshot.setTime(LocalDateTime.now());

                priceData.put(t, price);

                snapshotRepository.save(snapshot);
            }
            catch(RestClientException e){
                logger.warn("Something occurred when fetching the price for ticker " + t, e);
            }
        });


        List<Portfolio> portfolioList = portfolioRepository.findAll();

        Map<String, List<HoldingResponse>> portfolioData = new HashMap<>();

        portfolioList.forEach(portfolio -> {
            UUID id = portfolio.getId();

            boolean validPortfolio = stockTrackerService.isValidPortfolio(id);

            if(validPortfolio){
                List<Holding> holdingList = holdingRepository.findByPortfolioId(id);
                List<HoldingResponse> parsedList = holdingList.stream().map(holding -> stockTrackerService.parseToHoldingResponse(holding)).collect(Collectors.toList());
                portfolioData.put(id.toString(), parsedList);
            }

        });

        StompPayload payload = new StompPayload(priceData, portfolioData);

        template.convertAndSend("/topic/prices", payload);
    }
}
