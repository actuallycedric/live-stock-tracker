package com.clarencecesante.live_stock_tracker.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class HoldingResponse {

    private BigDecimal acquisitionPrice;

    private BigDecimal sharesAmount;

    private UUID holdingId;

    private String ticker;

    public BigDecimal getAcquisitionPrice() {
        return acquisitionPrice;
    }

    public void setAcquisitionPrice(BigDecimal acquisitionPrice) {
        this.acquisitionPrice = acquisitionPrice;
    }

    public BigDecimal getSharesAmount() {
        return sharesAmount;
    }

    public void setSharesAmount(BigDecimal sharesAmount) {
        this.sharesAmount = sharesAmount;
    }

    public UUID getHoldingId() {
        return holdingId;
    }

    public void setHoldingId(UUID holdingId) {
        this.holdingId = holdingId;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }
}
