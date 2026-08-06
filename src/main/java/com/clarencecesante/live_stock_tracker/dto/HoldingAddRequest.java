package com.clarencecesante.live_stock_tracker.dto;

import java.math.BigDecimal;

public class HoldingAddRequest {

    private String ticker;

    private BigDecimal sharesAmount;

    private HoldingAction action;

    public HoldingAction getAction() {
        return action;
    }

    public void setAction(HoldingAction action) {
        this.action = action;
    }

    public BigDecimal getSharesAmount() {
        return sharesAmount;
    }

    public void setSharesAmount(BigDecimal sharesAmount) {
        this.sharesAmount = sharesAmount;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }
}
