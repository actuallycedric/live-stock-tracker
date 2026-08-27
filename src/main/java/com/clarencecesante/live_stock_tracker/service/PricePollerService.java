package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.model.Alert;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.repository.AlertRepository;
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
import java.time.*;
import java.util.*;

@Service
public class PricePollerService {

    HoldingRepository holdingRepository;
    PortfolioRepository portfolioRepository;
    SnapshotRepository snapshotRepository;
    AlertRepository alertRepository;
    FinnhubClient finnhubClient;
    SimpMessagingTemplate template;
    Logger logger = LoggerFactory.getLogger(LoggerFactory.class);
    StockTrackerService stockTrackerService;



    @Autowired
    public PricePollerService(SimpMessagingTemplate template, SnapshotRepository snapshotRepository, FinnhubClient finnhubClient, PortfolioRepository portfolioRepository, HoldingRepository holdingRepository, StockTrackerService stockTrackerService, AlertRepository alertRepository){
        this.finnhubClient = finnhubClient;
        this.snapshotRepository = snapshotRepository;
        this.holdingRepository = holdingRepository;
        this.portfolioRepository = portfolioRepository;
        this.template = template;
        this.stockTrackerService = stockTrackerService;
        this.alertRepository = alertRepository;
    }

    public List<String> findAllUniqueHoldings(){
        return holdingRepository.findDistinctByTicker();
    }

    @Transactional
    @Scheduled(fixedRate = 15000)
    void logPrices(){

        boolean isWeekend = (LocalDateTime.now().getDayOfWeek() == DayOfWeek.SATURDAY || LocalDateTime.now().getDayOfWeek() == DayOfWeek.SUNDAY);
        List<String> tickers = findAllUniqueHoldings();

        ZonedDateTime marketOpen = ZonedDateTime.of(
                LocalDate.now(),
                LocalTime.of(9, 30),
                ZoneId.of("America/New_York")
        );

        ZonedDateTime marketClose = ZonedDateTime.of(
                LocalDate.now(),
                LocalTime.of(16, 0),
                ZoneId.of("America/New_York")
        );

        Map<String, String> priceData = new HashMap<>();

        tickers.forEach(t -> {
            try{
                ZonedDateTime now = ZonedDateTime.now();

                if(!isWeekend && !now.isBefore(marketOpen) && !now.isAfter(marketClose)){
                    String price = finnhubClient.getStockPrice(t).getC();

                    if(price != null){
                        BigDecimal parsedPrice = new BigDecimal(price);

                        PriceSnapshot snapshot = new PriceSnapshot();
                        snapshot.setPrice(parsedPrice);
                        snapshot.setTicker(t);
                        snapshot.setTime(LocalDateTime.now());

                        priceData.put(t, price);

                        snapshotRepository.save(snapshot);

                        List<Alert> associatedAlerts = alertRepository.findByTicker(t);

                        associatedAlerts.forEach(alert -> {
                            boolean triggered = switch(alert.getAlertType()){

                                case PRICE_ABOVE, CHANGE_ABOVE -> alert.getThreshold().compareTo(parsedPrice) < 0;

                                case PRICE_BELOW, CHANGE_BELOW -> alert.getThreshold().compareTo(parsedPrice) > 0;
                            };

                            alert.setTriggered(triggered);

                            alertRepository.save(alert);
                        });
                    }

                    snapshotRepository.deleteByTimeBefore(LocalDateTime.now().minusHours(24));


                }


            }
            catch(RestClientException e){
                logger.warn("Something occurred when fetching the price for ticker " + t, e);
            }
        });


        List<Portfolio> portfolioList = portfolioRepository.findAll();

        Map<String, List<HoldingResponse>> portfolioData = new HashMap<>();
        Map<String, String> userData = new HashMap<>();
        Map<String, List<AlertResponse>> alertData = new HashMap<>();

        portfolioList.forEach(portfolio -> {
            UUID id = portfolio.getId();

            List<Holding> holdingList = holdingRepository.findByPortfolioId(id);
            List<HoldingResponse> parsedList = holdingList.stream().map(holding -> stockTrackerService.parseToHoldingResponse(holding)).toList();
            portfolioData.put(id.toString(), parsedList);
            userData.put(id.toString(), portfolioRepository.findById(id).get().getName());

            List<Alert> alertList = alertRepository.findByPortfolio(portfolio);
            List<AlertResponse> parsedAlertList = alertList.stream().map(alert -> stockTrackerService.parseToAlertResponse(alert)).toList();
            alertData.put(id.toString(), parsedAlertList);
        });


        StompPayload payload = new StompPayload(priceData, portfolioData, userData, alertData);

        template.convertAndSend("/topic/prices", payload);
    }



    @Scheduled(cron = "0 0 13,16 * * *")
    void sendClosingData(){

        Map<String, String> closingPriceData = new HashMap<>();

        Set<LocalDate> earlyCloseDays = finnhubClient.getEarlyCloseDays();

        LocalDate today = LocalDate.now();

        boolean earlyClose = (earlyCloseDays.contains(today) && LocalTime.now().getHour() == 13);

        boolean regularClose = (!earlyCloseDays.contains(today) && LocalTime.now().getHour() == 16);

        List<String> tickers = findAllUniqueHoldings();


        if(earlyClose || regularClose){
            tickers.forEach(ticker -> {
                closingPriceData.put(ticker, finnhubClient.getStockPrice(ticker).getC());
            });

            template.convertAndSend("/topic/close", new ClosingPricesPayload(closingPriceData));
        }


    }

}
