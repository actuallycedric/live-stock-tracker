package com.clarencecesante.live_stock_tracker.service;

import com.clarencecesante.live_stock_tracker.controller.FinnhubClient;
import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import com.clarencecesante.live_stock_tracker.dto.HoldingAddRequest;
import com.clarencecesante.live_stock_tracker.dto.HoldingResponse;
import com.clarencecesante.live_stock_tracker.dto.PortfolioResponse;
import com.clarencecesante.live_stock_tracker.model.Holding;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import com.clarencecesante.live_stock_tracker.repository.HoldingRepository;
import com.clarencecesante.live_stock_tracker.repository.PortfolioRepository;
import com.clarencecesante.live_stock_tracker.repository.SnapshotRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    public HoldingResponse parseToHoldingResponse(Holding h){
        HoldingResponse holdingResponse = new HoldingResponse();
        holdingResponse.setAcquisitionPrice(h.getAcquisitionPrice());
        holdingResponse.setTicker(h.getTicker());
        holdingResponse.setHoldingId(h.getHoldingId());
        holdingResponse.setSharesAmount(h.getAmountOfShares());

        return holdingResponse;
    }

    public PortfolioResponse parseToPortfolioResponse(Portfolio p){
        PortfolioResponse response = new PortfolioResponse();
        response.setCreatedAt(p.getCreatedAt());
        response.setName(p.getName());
        response.setUuid(p.getId());
        List<Holding> list = holdingRepository.findByPortfolioId(p.getId());

        response.setHoldings(list.stream().map(this::parseToHoldingResponse).toList());

        return response;
    }

    @Transactional
    public void savePortfolio(Portfolio p){
        portfolioRepository.save(p);
    }

    public PortfolioResponse findPortfolioById(UUID u) {
        Optional<Portfolio> opt = portfolioRepository.findById(u);

        Portfolio pfolio;

        if (opt.isEmpty()) {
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


    public List<PortfolioResponse> findAll(){
        List<Portfolio> list = portfolioRepository.findAll();
        return list.stream().map(this::parseToPortfolioResponse).toList();
    }

    @Transactional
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

    @Transactional
    public void deleteHoldingByTicker(String ticker, String uuid){
        holdingRepository.deleteByTickerAndPortfolioId(ticker, UUID.fromString(uuid));
    }


    public Set<String> findAllUniqueHoldings(){
        List<Portfolio> allPortfolios = portfolioRepository.findAll();
        Set<String> uniqueHoldings = new HashSet<>();

        allPortfolios.forEach(p -> {
                    List<Holding> holdings = holdingRepository.findByPortfolioId(p.getId());

                    List<String> tickers = holdings.stream().map(Holding::getTicker).toList();

                    uniqueHoldings.addAll(tickers);
                }
        );

        return uniqueHoldings;
    }


}




