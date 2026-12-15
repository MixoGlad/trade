package com.dvtsoftware.stocktrade.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockPriceResponse {

    private final String symbol;
    private final BigDecimal highest;
    private final BigDecimal lowest;
    private final String message;

    private StockPriceResponse(String symbol, BigDecimal highest, BigDecimal lowest, String message) {
        this.symbol = symbol;
        this.highest = highest;
        this.lowest = lowest;
        this.message = message;
    }

    public static StockPriceResponse range(String symbol, BigDecimal highest, BigDecimal lowest) {
        return new StockPriceResponse(symbol, highest, lowest, null);
    }

    public static StockPriceResponse noTradesInRange() {
        return new StockPriceResponse(null, null, null, "There are no trades in the given date range");
    }

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getHighest() {
        return highest;
    }

    public BigDecimal getLowest() {
        return lowest;
    }

    public String getMessage() {
        return message;
    }
}
