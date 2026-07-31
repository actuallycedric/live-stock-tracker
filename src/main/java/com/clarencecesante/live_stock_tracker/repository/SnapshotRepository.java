package com.clarencecesante.live_stock_tracker.repository;

import com.clarencecesante.live_stock_tracker.model.PriceSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.UUID;

public interface SnapshotRepository extends JpaRepository<PriceSnapshot, UUID> {

    @Modifying
    void deleteByTimeBefore(LocalDateTime cutoff);

    PriceSnapshot findFirstByTickerOrderByTimeDesc(String ticker);

}
