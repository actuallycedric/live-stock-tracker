package com.clarencecesante.live_stock_tracker.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class AlertResponse {

    private UUID alertId;

    private BigDecimal threshold;

    private boolean triggered;

    private String ticker;

    private AlertType alertType;

    private String change;

    public String getChange() {
        return change;
    }

    public void setChange(String change) {
        this.change = change;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public UUID getAlertId() {
        return alertId;
    }

    public void setAlertId(UUID alertId) {
        this.alertId = alertId;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public void setThreshold(BigDecimal threshold) {
        this.threshold = threshold;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}
