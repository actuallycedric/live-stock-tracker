package com.clarencecesante.live_stock_tracker.dto;

import java.util.List;

public class FinnhubHolidayResponse {

    List<FinnhubHoliday> data;

    String exchange;

    String timezone;

    public List<FinnhubHoliday> getData() {
        return data;
    }

    public void setData(List<FinnhubHoliday> data) {
        this.data = data;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
}
