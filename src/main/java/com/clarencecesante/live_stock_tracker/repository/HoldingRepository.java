package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

    List<Holding> findByPortfolioId(UUID id);
}
