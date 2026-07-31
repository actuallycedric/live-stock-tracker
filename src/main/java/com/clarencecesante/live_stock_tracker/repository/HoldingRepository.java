package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

    List<Holding> findByPortfolioId(UUID id);

    void deleteByTickerAndPortfolioId(String ticker, UUID uuid);

    @Query("SELECT DISTINCT h.ticker FROM Holding h")
    List<String> findDistinctByTicker();
}
