package com.clarencecesante.live_stock_tracker.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Table(name="snapshots")
public class PriceSnapshot {

    @Column(name="snapshot_id")
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID snapshotId;

    @Column(name="price")
    private BigDecimal price;

    @Column(name="snapshot_time")
    private LocalDateTime time;

    @Column(name="ticker")
    private String ticker;
}
