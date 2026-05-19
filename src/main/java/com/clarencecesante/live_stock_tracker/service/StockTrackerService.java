package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import com.clarencecesante.live_stock_tracker.dto.HoldingAddRequest;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StockTrackerService {

    PortfolioRepository portfolioRepository;
    HoldingRepository holdingRepository;
    FinnhubClient finnhubClient;

    @Autowired
    StockTrackerService(PortfolioRepository portfolioRepository, FinnhubClient finnhubClient, HoldingRepository holdingRepository){
        this.portfolioRepository = portfolioRepository;
        this.finnhubClient = finnhubClient;
        this.holdingRepository = holdingRepository;
    }

    public void savePortfolio(Portfolio p){
        portfolioRepository.save(p);
    }

    public Portfolio findPortfolioById(UUID u){
        Optional<Portfolio> opt = portfolioRepository.findById(u);

        return opt.orElse(null);

    }

    public Holding addHolding(String uuid, HoldingAddRequest req){
        Holding holding = new Holding();

        holding.setPortfolio(findPortfolioById(UUID.fromString(uuid)));
        holding.setTicker(req.getTicker());
        holding.setAmountOfShares(req.getSharesAmount());

        FinnhubResponse price = finnhubClient.getCurrentStockPrice(req.getTicker());
        BigDecimal parsedPrice = new BigDecimal(price.getC());

        holding.setAcquisitionPrice(parsedPrice);

        holdingRepository.save(holding);

        return holding;
    }

    public List<Holding> getAllHoldingsByPortfolio(String uuid){
        return holdingRepository.findByPortfolioId(UUID.fromString(uuid));
    }
}
