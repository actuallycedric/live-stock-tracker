package com.clarencecesante.live_stock_tracker.dto;

import java.util.List;

public class FinnhubSearchResponse {

    public String count;

    public List<FinnhubStockDescription> result;

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public List<FinnhubStockDescription> getResult() {
        return result;
    }

    public void setResult(List<FinnhubStockDescription> result) {
        this.result = result;
    }
}
