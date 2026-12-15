package com.dvtsoftware.stocktrade.model;

import java.util.List;

public record PortfolioResponse(
        Integer userId,
        int totalSymbolsHeld,
        int totalTradesCount,
        List<PortfolioHolding> holdings) {
}
