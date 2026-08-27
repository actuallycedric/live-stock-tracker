package com.clarencecesante.live_stock_tracker.dto;

import com.clarencecesante.live_stock_tracker.model.Holding;

import java.util.List;
import java.util.Map;

public record StompPayload(Map<String, String> priceData, Map<String, List<HoldingResponse>> portfolioData, Map<String, String> userData, Map<String, List<AlertResponse>> alertData) {
}
