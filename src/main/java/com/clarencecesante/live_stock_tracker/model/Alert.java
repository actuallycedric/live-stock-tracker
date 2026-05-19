package com.clarencecesante.live_stock_tracker.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Table(name="alerts")
public class Alert {

    @Column(name="alert_id")
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID alertId;

    @JoinColumn(name="portfolio_id")
    @ManyToOne
    private Portfolio portfolio;

    @Column(name="ticker")
    private String ticker;

    @Column(name="threshold")
    private BigDecimal threshold;

    @Column(name="triggered")
    private boolean triggered;

    public UUID getAlertId() {
        return alertId;
    }

    public void setAlertId(UUID alertId) {
        this.alertId = alertId;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(Portfolio portfolio) {
        this.portfolio = portfolio;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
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
