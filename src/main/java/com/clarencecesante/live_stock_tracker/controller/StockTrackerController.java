package com.clarencecesante.live_stock_tracker.controller;

import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.service.PricePollerService;
import com.clarencecesante.live_stock_tracker.service.StockTrackerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
public class StockTrackerController {

    StockTrackerService stockTrackerService;
    PricePollerService pricePollerService;
    FinnhubClient finnhubClient;

    @Autowired
    StockTrackerController(StockTrackerService stockTrackerService, FinnhubClient finnhubClient, PricePollerService pricePollerService){
        this.stockTrackerService = stockTrackerService;
        this.finnhubClient = finnhubClient;
        this.pricePollerService = pricePollerService;
    }

    @GetMapping("/portfolios/{uuid}")
    PortfolioResponse getById(@PathVariable String uuid){
       return stockTrackerService.findPortfolioById(UUID.fromString(uuid));
    }

    @PostMapping("/portfolios")
    Portfolio savePortfolio(@RequestBody PortfolioCreateRequest p){
        Portfolio portfolio = new Portfolio();

        portfolio.setName(p.getName());
        portfolio.setCreatedAt(LocalDateTime.now());

        stockTrackerService.savePortfolio(portfolio);

        return portfolio;
    }

    @PostMapping("/portfolios/{uuid}/holdings")
    HoldingResponse addHolding(@PathVariable String uuid, @RequestBody HoldingAddRequest req){
        return stockTrackerService.addHolding(uuid, req);
    }

    @GetMapping("/portfolios/{uuid}/holdings")
    List<HoldingResponse> getAllByPortfolio(@PathVariable String uuid){
        return stockTrackerService.getAllHoldingsByPortfolio(uuid);
    }

    @DeleteMapping("/portfolios/{uuid}/holdings/{ticker}")
    void deleteHoldingByTicker(@PathVariable String uuid, @PathVariable String ticker){
        stockTrackerService.deleteHoldingByTicker(ticker, uuid);
    }

    @GetMapping("/portfolios")
    List<PortfolioResponse> findAll(){
        return stockTrackerService.findAll();
    }

    @GetMapping("/tickers")
    List<String> uniqueTickers(){
        return stockTrackerService.findAllUniqueHoldings();
    }

    @GetMapping("/tickers/{ticker}/price")
    String getTickerPrice(@PathVariable String ticker){
        return finnhubClient.getCurrentStockPrice(ticker).getC();
    }

}
