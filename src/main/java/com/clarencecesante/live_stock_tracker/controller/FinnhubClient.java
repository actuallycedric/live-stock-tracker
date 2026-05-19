package com.clarencecesante.live_stock_tracker.controller;


import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;


@Component
public class FinnhubClient {

    private RestClient finnhubClient;

    @Autowired
    FinnhubClient(){
        finnhubClient = RestClient.builder().baseUrl("https://finnhub.io/api/v1").build();
    }


    public FinnhubResponse getCurrentStockPrice(String ticker){
        return finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/quote")
                        .queryParam("symbol", ticker)
                        .queryParam("token", "api_key_here")
                        .build()
        ).retrieve().body(FinnhubResponse.class);
    }
}
