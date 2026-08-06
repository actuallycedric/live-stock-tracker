package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

    List<Holding> findByPortfolioId(UUID id);

    void deleteByTickerAndPortfolioId(String ticker, UUID uuid);

    @Query("SELECT DISTINCT h.ticker FROM Holding h")
    List<String> findDistinctByTicker();

    Optional<Holding> findByPortfolioIdAndTicker(UUID uuid, String ticker);

    @Modifying
    @Query("UPDATE Holding h SET h.amountOfShares = :amount_of_shares WHERE h.portfolio = :portfolio_id")
    int updateSharesAmount(@Param("amount_of_shares") BigDecimal sharesAmount, @Param("portfolio_id") UUID uuid);
}
