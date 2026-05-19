package com.clarencecesante.live_stock_tracker.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="holdings")
public class Holding {

    @Column(name="holding_id")
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID holdingId;

    @Column(name="ticker")
    private String ticker;

    @Column(name="amount_of_shares")
    private BigDecimal amountOfShares;

    @Column(name="acq_price")
    private BigDecimal acquisitionPrice;

    @JoinColumn(name="portfolio_id")
    @ManyToOne
    private Portfolio portfolio;

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(Portfolio portfolio) {
        this.portfolio = portfolio;
    }

    public BigDecimal getAmountOfShares() {
        return amountOfShares;
    }

    public void setAmountOfShares(BigDecimal amountOfShares) {
        this.amountOfShares = amountOfShares;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public UUID getHoldingId() {
        return holdingId;
    }

    public void setHoldingId(UUID holdingId) {
        this.holdingId = holdingId;
    }

    public BigDecimal getAcquisitionPrice() {
        return acquisitionPrice;
    }

    public void setAcquisitionPrice(BigDecimal acquisitionPrice) {
        this.acquisitionPrice = acquisitionPrice;
    }
}
