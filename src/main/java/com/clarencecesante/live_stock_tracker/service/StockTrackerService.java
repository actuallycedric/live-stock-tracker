package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.exceptions.HoldingNotFoundException;
import com.clarencecesante.live_stock_tracker.exceptions.IllegalOperationException;
import com.clarencecesante.live_stock_tracker.exceptions.InvalidParameterException;
import com.clarencecesante.live_stock_tracker.exceptions.PortfolioNotFoundException;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.util.EnumUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StockTrackerService {

    PortfolioRepository portfolioRepository;
    HoldingRepository holdingRepository;
    FinnhubClient finnhubClient;


    @Autowired
    StockTrackerService(PortfolioRepository portfolioRepository, HoldingRepository holdingRepository, FinnhubClient finnhubClient){
        this.portfolioRepository = portfolioRepository;
        this.holdingRepository = holdingRepository;
        this.finnhubClient = finnhubClient;
    }

    public HoldingResponse parseToHoldingResponse(Holding holdingToParse){
        HoldingResponse holdingResponse = new HoldingResponse();
        holdingResponse.setAcquisitionPrice(holdingToParse.getAcquisitionPrice());
        holdingResponse.setTicker(holdingToParse.getTicker());
        holdingResponse.setHoldingId(holdingToParse.getHoldingId());
        holdingResponse.setSharesAmount(holdingToParse.getAmountOfShares());

        return holdingResponse;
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
    public HoldingResponse updateSharesAmount(Holding originalHolding, BigDecimal delta){

        originalHolding.setAmountOfShares(delta);

        holdingRepository.save(originalHolding);

        return parseToHoldingResponse(originalHolding);
    }

    @Transactional
    public ResponseEntity<HoldingResponse> updateHolding(String uuid, HoldingAddRequest req){

        HttpHeaders headers = new HttpHeaders();
        headers.add("Access-Control-Allow-Origin", "*");


        Optional<Portfolio> p = portfolioRepository.findById(UUID.fromString(uuid));

        if(p.isEmpty()){
            throw new PortfolioNotFoundException("Error finding portfolio with ID: " + uuid);
        }

        Optional<Holding> match = holdingRepository.findByPortfolioIdAndTicker(UUID.fromString(uuid), req.getTicker());

        boolean holdingExists = match.isPresent();

        String action = req.getAction().toString();

        Set<String> actions = new HashSet<>();
        actions.add("CREATE");
        actions.add("UPDATE");
        actions.add("DELETE");


        if(!actions.contains(action)){
            throw new InvalidParameterException("No action found associated with action: " + req.getAction());
        }

        if(req.getAction() == HoldingAction.CREATE){

            if(holdingExists){
                throw new IllegalOperationException("Cannot run operation of type: " + req.getAction().toString() + " on existing holding!");
            }
            else{
                HoldingResponse holdingResponse = new HoldingResponse();

                Holding holding = new Holding();

                holding.setAmountOfShares(req.getSharesAmount());
                holdingResponse.setSharesAmount(req.getSharesAmount());

                holding.setTicker(req.getTicker());
                holdingResponse.setTicker(req.getTicker());

                holding.setPortfolio(p.get());


                FinnhubResponse price = finnhubClient.getCurrentStockPrice(req.getTicker());
                BigDecimal parsedPrice = new BigDecimal(price.getC());

                holding.setAcquisitionPrice(parsedPrice);
                holdingResponse.setAcquisitionPrice(parsedPrice);

                holding = holdingRepository.save(holding);

                holdingResponse.setHoldingId(holding.getHoldingId());

                return new ResponseEntity<>(holdingResponse, headers, HttpStatus.CREATED); // return 201
            }

        }

        else if(req.getAction() == HoldingAction.UPDATE && holdingExists){
            Holding originalHolding = match.get();

            BigDecimal delta = req.getSharesAmount();

            return new ResponseEntity<>(updateSharesAmount(originalHolding, delta), headers, HttpStatus.OK);
        }

        else if(req.getAction() == HoldingAction.DELETE && holdingExists){

            holdingRepository.deleteByTickerAndPortfolioId(req.getTicker(), UUID.fromString(uuid));

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        }
        else{
            throw new HoldingNotFoundException("Cannot find holding with ticker: " + req.getTicker() + " in portfolio!");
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



}




