package com.clarencecesante.live_stock_tracker.controller;


import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;


@Component
public class FinnhubClient {

    private RestClient finnhubClient;

    @Value("${finnhub.api.key}")
    private String apiKey;

    @Autowired
    FinnhubClient(){
        finnhubClient = RestClient.builder().baseUrl("https://finnhub.io/api/v1").build();
    }


    public FinnhubResponse getCurrentStockPrice(String ticker){
        return finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/quote")
                        .queryParam("symbol", ticker)
                        .queryParam("token", apiKey)
                        .build()
        ).retrieve().body(FinnhubResponse.class);
    }
}
