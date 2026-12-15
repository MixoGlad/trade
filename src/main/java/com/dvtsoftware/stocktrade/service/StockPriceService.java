package com.dvtsoftware.stocktrade.service;

import com.dvtsoftware.stocktrade.model.StockPriceResponse;
import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockPriceService {

    private final TradeRepository repository;

    public StockPriceService(TradeRepository repository) {
        this.repository = repository;
    }

    public StockPriceResponse getPriceRange(String symbol, LocalDate start, LocalDate end) {
        if (!repository.existsBySymbol(symbol)) {
            throw new IllegalArgumentException("Symbol not found");
        }

        LocalDateTime rangeStart = start.atStartOfDay();
        LocalDateTime rangeEndExclusive = end.plusDays(1).atStartOfDay();
        List<Trade> tradesInRange = repository.findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
                symbol, rangeStart, rangeEndExclusive);

        if (tradesInRange.isEmpty()) {
            return StockPriceResponse.noTradesInRange();
        }

        BigDecimal highest = tradesInRange.stream()
                .map(Trade::getPrice)
                .max(BigDecimal::compareTo)
                .orElseThrow();
        BigDecimal lowest = tradesInRange.stream()
                .map(Trade::getPrice)
                .min(BigDecimal::compareTo)
                .orElseThrow();

        return StockPriceResponse.range(symbol, highest, lowest);
    }
}
