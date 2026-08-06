package com.clarencecesante.live_stock_tracker.exceptions;

public class PortfolioNotFoundException extends ResourceNotFoundException {
    public PortfolioNotFoundException(String message) {
        super(message);
    }
}
