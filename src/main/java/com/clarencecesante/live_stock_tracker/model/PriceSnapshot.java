package com.clarencecesante.live_stock_tracker.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Table(name="snapshots")
@Entity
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

    public UUID getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(UUID snapshotId) {
        this.snapshotId = snapshotId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }
}
