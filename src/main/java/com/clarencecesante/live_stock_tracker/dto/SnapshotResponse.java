package com.clarencecesante.live_stock_tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SnapshotResponse {

    private BigDecimal price;

    private LocalDateTime time;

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
}
