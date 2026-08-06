package com.clarencecesante.live_stock_tracker.exceptions;

public class HoldingNotFoundException extends ResourceNotFoundException {
    public HoldingNotFoundException(String message) {
        super(message);
    }
}
