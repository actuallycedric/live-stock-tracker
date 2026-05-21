package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import com.clarencecesante.live_stock_tracker.dto.HoldingAddRequest;
import com.clarencecesante.live_stock_tracker.dto.HoldingResponse;
import com.clarencecesante.live_stock_tracker.dto.PortfolioResponse;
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
import java.util.stream.Collectors;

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

    public HoldingResponse parseToHoldingResponse(Holding h){
        HoldingResponse holdingResponse = new HoldingResponse();
        holdingResponse.setAcquisitionPrice(h.getAcquisitionPrice());
        holdingResponse.setTicker(h.getTicker());
        holdingResponse.setHoldingId(h.getHoldingId());
        holdingResponse.setSharesAmount(h.getAmountOfShares());

        return holdingResponse;
    }

    public void savePortfolio(Portfolio p){
        portfolioRepository.save(p);
    }

    public PortfolioResponse findPortfolioById(UUID u){
        Optional<Portfolio> opt = portfolioRepository.findById(u);

        Portfolio pfolio;

        if(opt.isEmpty()){
             return null; // throw error
        }

        pfolio = opt.get();

        PortfolioResponse p = new PortfolioResponse();
        p.setCreatedAt(pfolio.getCreatedAt());
        p.setName(pfolio.getName());
        p.setUuid(pfolio.getId());

        List<Holding> holdings = holdingRepository.findByPortfolioId(pfolio.getId());

        List<HoldingResponse> parsedList = holdings.stream().map(this::parseToHoldingResponse).toList();

        p.setHoldings(parsedList);
        return p;

    }

    public HoldingResponse addHolding(String uuid, HoldingAddRequest req){
        HoldingResponse h = new HoldingResponse();

        Optional<Portfolio> p = portfolioRepository.findById(UUID.fromString(uuid));

        if(p.isEmpty()){
            return null; // throw error Not Found
        }

        Holding holding = new Holding();

        holding.setAmountOfShares(req.getSharesAmount());
        h.setSharesAmount(req.getSharesAmount());

        holding.setTicker(req.getTicker());
        h.setTicker(req.getTicker());

        holding.setPortfolio(p.get());


        FinnhubResponse price = finnhubClient.getCurrentStockPrice(req.getTicker());
        BigDecimal parsedPrice = new BigDecimal(price.getC());

        holding.setAcquisitionPrice(parsedPrice);
        h.setAcquisitionPrice(parsedPrice);

        holding = holdingRepository.save(holding);

        h.setHoldingId(holding.getHoldingId());

        return h;
    }

    public List<HoldingResponse> getAllHoldingsByPortfolio(String uuid){
        List<Holding> holdingList = holdingRepository.findByPortfolioId(UUID.fromString(uuid));

        return holdingList.stream().map(this::parseToHoldingResponse).toList();

    }
}
