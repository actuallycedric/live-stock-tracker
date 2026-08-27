package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.Alert;
import com.clarencecesante.live_stock_tracker.model.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {
    List<Alert> findByPortfolio(Portfolio portfolio);

    List<Alert> findByTicker(String ticker);
}
