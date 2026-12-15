package com.dvtsoftware.stocktrade.service;

import com.dvtsoftware.stocktrade.model.StockPriceResponse;
import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockPriceServiceTest {

    private TradeRepository repository;
    private StockPriceService service;

    @BeforeEach
    void setUp() {
        repository = mock(TradeRepository.class);
        service = new StockPriceService(repository);
    }

    @Test
    void returnsHighestAndLowestForTradesOnInclusiveDateBoundaries() {
        when(repository.existsBySymbol("AC")).thenReturn(true);
        when(repository.findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
                "AC", LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 3, 0, 0)))
                .thenReturn(List.of(trade("2024-01-02T09:00:00", "12.50"),
                        trade("2024-01-02T16:30:00", "15.25")));

        StockPriceResponse response = service.getPriceRange(
                "AC", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2));

        assertEquals("AC", response.getSymbol());
        assertEquals(new BigDecimal("15.25"), response.getHighest());
        assertEquals(new BigDecimal("12.50"), response.getLowest());
        verify(repository).findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
                "AC", LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 3, 0, 0));
    }

    @Test
    void returnsContractMessageWhenSymbolHasNoTradesInRange() {
        when(repository.existsBySymbol("AC")).thenReturn(true);
        when(repository.findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
                "AC", LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 2, 0, 0)))
                .thenReturn(List.of());

        StockPriceResponse response = service.getPriceRange(
                "AC", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1));

        assertEquals("There are no trades in the given date range", response.getMessage());
    }

    @Test
    void oneTradeIsBothTheHighestAndLowest() {
        when(repository.existsBySymbol("AC")).thenReturn(true);
        when(repository.findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
                "AC", LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 2, 0, 0)))
                .thenReturn(List.of(trade("2024-01-01T10:15:00", "12.50")));

        StockPriceResponse response = service.getPriceRange(
                "AC", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1));

        assertEquals(new BigDecimal("12.50"), response.getHighest());
        assertEquals(new BigDecimal("12.50"), response.getLowest());
    }

    @Test
    void rejectsSymbolsThatHaveNeverBeenTraded() {
        when(repository.existsBySymbol("UNKNOWN")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.getPriceRange(
                "UNKNOWN", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    private Trade trade(String timestamp, String price) {
        Trade trade = new Trade();
        trade.setTimestamp(LocalDateTime.parse(timestamp));
        trade.setPrice(new BigDecimal(price));
        return trade;
    }
}
