package com.clarencecesante.live_stock_tracker.controller;

import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.service.PricePollerService;
import com.clarencecesante.live_stock_tracker.service.StockTrackerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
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

    @GetMapping("/{uuid}")
    ResponseEntity<PortfolioResponse> getById(@PathVariable String uuid){
       return stockTrackerService.findPortfolioById(UUID.fromString(uuid));
    }

    @PostMapping("/portfolios")
    ResponseEntity<PortfolioResponse> savePortfolio(@RequestBody PortfolioCreateRequest p){
        Portfolio portfolio = new Portfolio();

        portfolio.setName(p.getName());
        portfolio.setCreatedAt(LocalDateTime.now());

        return stockTrackerService.savePortfolio(portfolio);
    }

    @PostMapping("/{uuid}/holdings")
    ResponseEntity<HoldingResponse> updateHolding(@PathVariable String uuid, @RequestBody HoldingAddRequest req){
        return stockTrackerService.updateHolding(uuid, req);
    }

    @GetMapping("/{uuid}/holdings")
    ResponseEntity<List<HoldingResponse>> getAllByPortfolio(@PathVariable String uuid){
        return stockTrackerService.getAllHoldingsByPortfolio(uuid);
    }


    @GetMapping("/{uuid}/holdings/{ticker}")
    ResponseEntity<HoldingResponse> getByTicker(@PathVariable String uuid, @PathVariable String ticker){
        return stockTrackerService.findByTicker(UUID.fromString(uuid), ticker);
    }

    @GetMapping("/portfolios")
    ResponseEntity<List<PortfolioResponse>> findAll(){
        return stockTrackerService.findAllParsed();
    }

}
