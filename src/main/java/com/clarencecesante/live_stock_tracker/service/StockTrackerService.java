package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.exceptions.HoldingNotFoundException;
import com.clarencecesante.live_stock_tracker.exceptions.IllegalOperationException;
import com.clarencecesante.live_stock_tracker.exceptions.PortfolioNotFoundException;
import com.clarencecesante.live_stock_tracker.model.Alert;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.repository.AlertRepository;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import com.clarencecesante.live_stock_tracker.repository.SnapshotRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseStatus;


import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StockTrackerService {

    PortfolioRepository portfolioRepository;
    HoldingRepository holdingRepository;
    SnapshotRepository snapshotRepository;
    AlertRepository alertRepository;
    FinnhubClient finnhubClient;


    @Autowired
    StockTrackerService(PortfolioRepository portfolioRepository, HoldingRepository holdingRepository, FinnhubClient finnhubClient, SnapshotRepository snapshotRepository, AlertRepository alertRepository){
        this.portfolioRepository = portfolioRepository;
        this.holdingRepository = holdingRepository;
        this.finnhubClient = finnhubClient;
        this.snapshotRepository = snapshotRepository;
        this.alertRepository = alertRepository;
    }

    public HoldingResponse parseToHoldingResponse(Holding holdingToParse){
        HoldingResponse holdingResponse = new HoldingResponse();
        holdingResponse.setAcquisitionPrice(holdingToParse.getAcquisitionPrice());
        holdingResponse.setTicker(holdingToParse.getTicker());
        holdingResponse.setHoldingId(holdingToParse.getHoldingId());
        holdingResponse.setSharesAmount(holdingToParse.getAmountOfShares());

        return holdingResponse;
    }

    public AlertResponse parseToAlertResponse(Alert alertToParse){
        AlertResponse alertResponse = new AlertResponse();
        alertResponse.setAlertId(alertToParse.getAlertId());
        alertResponse.setThreshold(alertToParse.getThreshold());
        alertResponse.setTriggered(alertToParse.isTriggered());
        alertResponse.setTicker(alertToParse.getTicker());
        alertResponse.setAlertType(alertToParse.getAlertType());
        alertResponse.setChange(alertToParse.getChange());

        return alertResponse;
    }

    public SnapshotResponse parseToSnapshotResponse(PriceSnapshot snapshotToParse){
        SnapshotResponse snapshotResponse = new SnapshotResponse();

        snapshotResponse.setPrice(snapshotToParse.getPrice());

        snapshotResponse.setTime(snapshotToParse.getTime());

        return snapshotResponse;
    }

    public PortfolioResponse parseToPortfolioResponse(Portfolio portfolioToParse){
        PortfolioResponse response = new PortfolioResponse();
        response.setCreatedAt(portfolioToParse.getCreatedAt());
        response.setName(portfolioToParse.getName());
        response.setUuid(portfolioToParse.getId());
        List<Holding> list = holdingRepository.findByPortfolioId(portfolioToParse.getId());

        response.setHoldings(list.stream().map(this::parseToHoldingResponse).toList());

        return response;
    }

    @Transactional
    public ResponseEntity<PortfolioResponse> savePortfolio(Portfolio portfolioToSave){
        Portfolio savedPortfolio = portfolioRepository.save(portfolioToSave);

        return new ResponseEntity<>(parseToPortfolioResponse(savedPortfolio), HttpStatus.CREATED);

    }

    public boolean isValidPortfolio(UUID uuid){
        return portfolioRepository.findById(uuid).isPresent();
    }

    public ResponseEntity<PortfolioResponse> findPortfolioById(UUID id) {
        Optional<Portfolio> portfolioWrapper = portfolioRepository.findById(id);

        Portfolio portfolio;

        if (portfolioWrapper.isEmpty()) {
            throw new PortfolioNotFoundException("Error finding a portfolio with ID: " + id.toString());
        }

        portfolio = portfolioWrapper.get();

        PortfolioResponse portfolioResponse = new PortfolioResponse();
        portfolioResponse.setCreatedAt(portfolio.getCreatedAt());
        portfolioResponse.setName(portfolio.getName());
        portfolioResponse.setUuid(portfolio.getId());

        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolio.getId());

        List<HoldingResponse> parsedList = holdings.stream().map(this::parseToHoldingResponse).toList();

        portfolioResponse.setHoldings(parsedList);
        return ResponseEntity.ok(portfolioResponse);
    }



    public ResponseEntity<List<PortfolioResponse>> findAllParsed(){
        List<Portfolio> portfolioList = portfolioRepository.findAll();
        List<PortfolioResponse> parsedPortfolioList = portfolioList.stream().map(this::parseToPortfolioResponse).toList();

        return new ResponseEntity<>(parsedPortfolioList, HttpStatus.OK);
    }

    public ResponseEntity<HoldingResponse> findByTicker(UUID uuid, String ticker){

        if(!isValidPortfolio(uuid)){
            throw new PortfolioNotFoundException("Error finding portfolio with ID: " + uuid.toString());
        }

        Optional<Holding> match = holdingRepository.findByPortfolioIdAndTicker(uuid, ticker);

        if(match.isEmpty()){
            throw new HoldingNotFoundException("Error finding holding with ticker: " + ticker + " in portfolio");
        }

        HoldingResponse holding = parseToHoldingResponse(match.get());

        return new ResponseEntity<>(holding, HttpStatus.OK);
    }


    @Transactional
    public ResponseEntity<HoldingResponse> updateHolding(String uuid, HoldingAddRequest req){


        Optional<Portfolio> p = portfolioRepository.findById(UUID.fromString(uuid));

        if(p.isEmpty()){
            throw new PortfolioNotFoundException("Error finding portfolio with ID: " + uuid);
        }

        Optional<Holding> match = holdingRepository.findByPortfolioIdAndTicker(UUID.fromString(uuid), req.getTicker());

        boolean holdingExists = match.isPresent();


        if(holdingExists){
            throw new IllegalOperationException("Cannot create on existing holding!");
        }
        else{
            HoldingResponse holdingResponse = new HoldingResponse();

            Holding holding = new Holding();

            holding.setAmountOfShares(req.getSharesAmount());
            holdingResponse.setSharesAmount(req.getSharesAmount());

            holding.setTicker(req.getTicker());
            holdingResponse.setTicker(req.getTicker());

            holding.setPortfolio(p.get());


            FinnhubResponse price = finnhubClient.getStockPrice(req.getTicker());

            if(finnhubClient.holdingExists(req.getTicker()).getCount().equals("0")){
                throw new HoldingNotFoundException("No holding associated with ticker: " + req.getTicker());
            }

            BigDecimal parsedPrice = new BigDecimal(price.getC());

            holding.setAcquisitionPrice(parsedPrice);
            holdingResponse.setAcquisitionPrice(parsedPrice);

            holding = holdingRepository.save(holding);

            holdingResponse.setHoldingId(holding.getHoldingId());

            return new ResponseEntity<>(holdingResponse, HttpStatus.CREATED); // return 201
        }

    }

    public ResponseEntity<List<HoldingResponse>> getAllHoldingsByPortfolio(String uuid){

        if(!isValidPortfolio(UUID.fromString(uuid))){
            throw new PortfolioNotFoundException("Error finding portfolio with ID: " + uuid);
        }

        List<Holding> holdingList = holdingRepository.findByPortfolioId(UUID.fromString(uuid));

        List<HoldingResponse> parsedList = holdingList.stream().map(this::parseToHoldingResponse).toList();

        return new ResponseEntity<>(parsedList, HttpStatus.OK);
    }

    public List<String> findAllUniqueHoldings(){
        return holdingRepository.findDistinctByTicker();
    }


    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void closePortfolio(String uuid){

        UUID parsedId = UUID.fromString(uuid);

        if(isValidPortfolio(parsedId) && holdingRepository.findByPortfolioId(parsedId).isEmpty()){
            portfolioRepository.deleteById(UUID.fromString(uuid));
        }
        else{
            throw new IllegalOperationException("You can't close an account with existing holdings!");
        }

    }

    public List<SnapshotResponse> getHistory(String ticker, String qty){
        List<PriceSnapshot> snapshotHistory = snapshotRepository.findByTickerOrderByTimeDesc(ticker, Limit.of(Integer.parseInt(qty)));

        return snapshotHistory.stream().map(this::parseToSnapshotResponse).collect(Collectors.toList()).reversed();
    }

    public HoldingResponse updateQuantity(String uuid, HoldingAddRequest req){

        Holding holding = holdingRepository.findByPortfolioIdAndTicker(UUID.fromString(uuid), req.getTicker()).get();

        holding.setAmountOfShares(req.getSharesAmount());

        holdingRepository.save(holding);

        return parseToHoldingResponse(holding);

    }

    @Transactional
    public HoldingResponse deleteHolding(String uuid, HoldingAddRequest req){

        Optional<Holding> holding = holdingRepository.findByPortfolioIdAndTicker(UUID.fromString(uuid), req.getTicker());

        if(holding.isEmpty()){
            throw new HoldingNotFoundException("Cannot find holding " + req.getTicker() + " in portfolio with ID: " + uuid);
        }
        else{
            holdingRepository.deleteByTickerAndPortfolioId(req.getTicker(), UUID.fromString(uuid));
            return parseToHoldingResponse(holding.get());
        }
    }

    public BigDecimal calculateThreshold(AlertType alertType, String value, String currentPrice){
        BigDecimal threshold;

        BigDecimal parsedValue = new BigDecimal(currentPrice);

        BigDecimal changeRate = new BigDecimal("1").add(new BigDecimal(value).divide(new BigDecimal("100")));

        if(alertType == AlertType.CHANGE_ABOVE || alertType == AlertType.CHANGE_BELOW){
            threshold = parsedValue.multiply(changeRate);
            return threshold;
        }

        return new BigDecimal(value);
    }

    @Transactional
    public AlertResponse createAlert(String uuid, AlertCreateRequest req){
       Alert alert = new Alert();

       alert.setPortfolio(portfolioRepository.findById(UUID.fromString(uuid)).get());

       alert.setTicker(req.getTicker());

       String currentPrice = finnhubClient.getStockPrice(req.getTicker()).getC();

       String value = req.getValue();

       if(req.getAlertType() == AlertType.CHANGE_BELOW){
           value = STR."-\{value}";
       }

       if(Double.parseDouble(currentPrice) > Double.parseDouble(value) && req.getAlertType() == AlertType.PRICE_ABOVE){
           throw new IllegalOperationException("Error: target value cannot be less than current price if creating a PRICE_ABOVE alert!");
       }

       alert.setThreshold(calculateThreshold(req.getAlertType(), value, currentPrice));

       alert.setTriggered(false);
       alert.setAlertType(req.getAlertType());
       alert.setChange(req.getValue());

       return parseToAlertResponse(alertRepository.save(alert));
    }

    public void deleteAlert(String uuid, String alertId){

        Portfolio p = portfolioRepository.findById(UUID.fromString(uuid)).get();

        if(alertRepository.findById(UUID.fromString(alertId)).get().getPortfolio() == p){
            alertRepository.deleteById(UUID.fromString(alertId));
        }
    }

    public List<AlertResponse> getAlertsByPortfolio(String uuid){
        Optional<Portfolio> portfolio = portfolioRepository.findById(UUID.fromString(uuid));

        List<Alert> alerts = alertRepository.findByPortfolio(portfolio.get());

        return alerts.stream().map(this::parseToAlertResponse).toList();
    }

    public Map<String, String> getOpeningPricesByPortfolio(String uuid){

        List<Holding> holdingsByPortfolio = holdingRepository.findByPortfolioId(UUID.fromString(uuid));

        Map<String, String> openingPrices = new HashMap<>();

        holdingsByPortfolio.stream().forEach(holding -> {
            String ticker = holding.getTicker();

            openingPrices.put(ticker, finnhubClient.getStockPrice(ticker).getO()); // gets open prices
        });

        return openingPrices;
    }
}




