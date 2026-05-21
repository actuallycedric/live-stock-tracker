package com.clarencecesante.live_stock_tracker.dto;

import com.clarencecesante.live_stock_tracker.model.Holding;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PortfolioResponse {

    private List<HoldingResponse> holdings;

    private UUID uuid;

    private String name;

    private LocalDateTime createdAt;

    public List<HoldingResponse> getHoldings() {
        return holdings;
    }

    public void setHoldings(List<HoldingResponse> holdings) {
        this.holdings = holdings;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }
}
