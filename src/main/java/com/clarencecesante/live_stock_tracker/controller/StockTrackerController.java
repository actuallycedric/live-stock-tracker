package com.clarencecesante.live_stock_tracker.controller;

import com.clarencecesante.live_stock_tracker.dto.*;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.service.PricePollerService;
import com.clarencecesante.live_stock_tracker.service.StockTrackerService;
import com.clarencecesante.live_stock_tracker.service.UserAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class StockTrackerController {

    StockTrackerService stockTrackerService;
    PricePollerService pricePollerService;
    UserAuthService userAuthService;
    FinnhubClient finnhubClient;

    @Autowired
    StockTrackerController(StockTrackerService stockTrackerService, FinnhubClient finnhubClient, PricePollerService pricePollerService, UserAuthService userAuthService){
        this.stockTrackerService = stockTrackerService;
        this.finnhubClient = finnhubClient;
        this.pricePollerService = pricePollerService;
        this.userAuthService = userAuthService;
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

    @GetMapping("/test")
    List<String> uniqueTickers(){
        return stockTrackerService.findAllUniqueHoldings();
    }

    @DeleteMapping("/{uuid}")
    void closePortfolio(@PathVariable String uuid){
        stockTrackerService.closePortfolio(uuid);
    }

    @GetMapping("/{ticker}/history")
    List<SnapshotResponse> getTickerPriceHistory(@PathVariable String ticker, @RequestParam String qty){
        return stockTrackerService.getHistory(ticker, qty);
    }

    @PatchMapping("/{uuid}/holdings")
    HoldingResponse updateQuantity(@PathVariable String uuid, @RequestBody HoldingAddRequest req){
        return stockTrackerService.updateQuantity(uuid, req);
    }

    @DeleteMapping("/{uuid}/holdings")
    HoldingResponse deleteHolding(@PathVariable String uuid, @RequestBody HoldingAddRequest req){
        return stockTrackerService.deleteHolding(uuid, req);
    }

    @PostMapping("/signup")
    UserResponse saveUserCredentials(@RequestBody UserCreationRequest req){
        return userAuthService.saveUserCredentials(req);
    }

    @PostMapping("/{uuid}/alerts")
    AlertResponse addAlert(@PathVariable String uuid, @RequestBody AlertCreateRequest req){
        return stockTrackerService.createAlert(uuid, req);
    }

    @DeleteMapping("/{uuid}/alerts/{id}")
    void deleteAlert(@PathVariable String uuid, @PathVariable String id){
         stockTrackerService.deleteAlert(uuid, id);
    }

    @GetMapping("/{uuid}/alerts")
    List<AlertResponse> getAlertsByPortfolio(@PathVariable String uuid){
        return stockTrackerService.getAlertsByPortfolio(uuid);
    }

    @GetMapping("/{uuid}/opening")
    Map<String, String> getOpeningPrices(@PathVariable String uuid){
        return stockTrackerService.getOpeningPricesByPortfolio(uuid);
    }
}
