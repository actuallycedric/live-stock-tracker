package com.clarencecesante.live_stock_tracker.dto;

import java.util.Map;

public record ClosingPricesPayload(Map<String, String> closingPriceData) {
}
