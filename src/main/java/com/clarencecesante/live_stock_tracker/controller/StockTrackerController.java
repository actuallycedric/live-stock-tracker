package com.clarencecesante.live_stock_tracker.controller;

import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import com.clarencecesante.live_stock_tracker.dto.HoldingAddRequest;
import com.clarencecesante.live_stock_tracker.dto.PortfolioCreateRequest;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.service.StockTrackerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
public class StockTrackerController {

    StockTrackerService stockTrackerService;
    FinnhubClient finnhubClient;

    @Autowired
    StockTrackerController(StockTrackerService stockTrackerService, FinnhubClient finnhubClient){
        this.stockTrackerService = stockTrackerService;
        this.finnhubClient = finnhubClient;
    }

    @GetMapping("/portfolios/{uuid}")
    Portfolio getById(@PathVariable String uuid){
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
    Holding addHolding(@PathVariable String uuid, @RequestBody HoldingAddRequest req){
        return stockTrackerService.addHolding(uuid, req);
    }

    @GetMapping("/portfolios/{uuid}/holdings")
    List<Holding> getAllByPortfolio(@PathVariable String uuid){
        return stockTrackerService.getAllHoldingsByPortfolio(uuid);
    }

}
