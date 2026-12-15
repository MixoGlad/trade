package com.dvtsoftware.stocktrade.model;

import java.math.BigDecimal;

public record PortfolioHolding(String symbol, long netShares, BigDecimal averageCost) {
}
