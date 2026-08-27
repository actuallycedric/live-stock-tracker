package com.clarencecesante.live_stock_tracker.dto;

public class FinnhubHoliday {

    String eventName;

    String atDate;

    String tradingHour;

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getAtDate() {
        return atDate;
    }

    public void setAtDate(String atDate) {
        this.atDate = atDate;
    }

    public String getTradingHour() {
        return tradingHour;
    }

    public void setTradingHour(String tradingHour) {
        this.tradingHour = tradingHour;
    }
}
