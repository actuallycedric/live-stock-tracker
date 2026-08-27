package com.clarencecesante.live_stock_tracker.controller;


import com.clarencecesante.live_stock_tracker.dto.FinnhubHoliday;
import com.clarencecesante.live_stock_tracker.dto.FinnhubHolidayResponse;
import com.clarencecesante.live_stock_tracker.dto.FinnhubResponse;
import com.clarencecesante.live_stock_tracker.dto.FinnhubSearchResponse;
import com.clarencecesante.live_stock_tracker.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Component
public class FinnhubClient {

    private RestClient finnhubClient;

    @Value("${finnhub.api.key}")
    private String apiKey;

    @Autowired
    FinnhubClient(){
        finnhubClient = RestClient.builder().baseUrl("https://finnhub.io/api/v1").build();
    }


    public FinnhubResponse getStockPrice(String ticker){
        return finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/quote")
                        .queryParam("symbol", ticker)
                        .queryParam("token", apiKey)
                        .build()
        ).retrieve().body(FinnhubResponse.class);
    }


    public FinnhubSearchResponse holdingExists(String ticker){
        return finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("q", ticker)
                        .queryParam("token", apiKey)
                        .build()
        ).retrieve().body(FinnhubSearchResponse.class);
    }

    public Set<LocalDate> getClosedDays(){
        FinnhubHolidayResponse response = finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/stock/market-status")
                        .queryParam("exchange", "US")
                        .queryParam("token", apiKey)
                        .build()
        ).retrieve().body(FinnhubHolidayResponse.class);

        if(response != null){
            List<String> holidayDates = response.getData().stream().filter(holiday -> holiday.getTradingHour().isEmpty()).map(FinnhubHoliday::getAtDate).toList();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            return holidayDates.stream().map(date -> LocalDate.parse(date, formatter)).collect(Collectors.toSet());
        }
        else{
            throw new ResourceNotFoundException("Error accessing holidays!");
        }

    }

    public Set<LocalDate> getEarlyCloseDays(){
        FinnhubHolidayResponse response = finnhubClient.get().uri(
                uriBuilder -> uriBuilder
                        .path("/stock/market-holiday")
                        .queryParam("exchange", "US")
                        .queryParam("token", apiKey)
                        .build()
        ).retrieve().body(FinnhubHolidayResponse.class);

        if(response != null){
            List<String> holidayDates = response.getData().stream().filter(holiday -> !holiday.getTradingHour().isEmpty()).map(FinnhubHoliday::getAtDate).toList();

            return holidayDates.stream().map(LocalDate::parse).collect(Collectors.toSet());
        }
        else{
            throw new ResourceNotFoundException("Error accessing holidays!");
        }

    }


}
