package com.dvtsoftware.stocktrade.candidate;

import com.dvtsoftware.stocktrade.model.PortfolioResponse;
import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import com.dvtsoftware.stocktrade.service.PortfolioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PortfolioServiceTest {

    private static final Integer USER_ID = 24;

    private TradeRepository repository;
    private PortfolioService service;

    @BeforeEach
    void setUp() {
        repository = mock(TradeRepository.class);
        service = new PortfolioService(repository);
    }

    @Test
    void fifoSellConsumesOldestLotsAndPricesRemainingSharesFromTheNewerLot() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of(
                trade(1, "buy", "ACME", 10, "10.00", "2024-01-01T10:00:00"),
                trade(2, "buy", "ACME", 10, "20.00", "2024-01-02T10:00:00"),
                trade(3, "sell", "ACME", 12, "25.00", "2024-01-03T10:00:00")));

        PortfolioResponse portfolio = service.getPortfolio(USER_ID);

        assertEquals(1, portfolio.totalSymbolsHeld());
        assertEquals(3, portfolio.totalTradesCount());
        assertEquals(8, portfolio.holdings().getFirst().netShares());
        assertEquals(new BigDecimal("20.0000"), portfolio.holdings().getFirst().averageCost());
    }

    @Test
    void roundsAverageCostHalfUpToFourDecimalPlaces() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of(
                trade(1, "buy", "ACME", 199, "10.00", "2024-01-01T10:00:00"),
                trade(2, "buy", "ACME", 1, "10.01", "2024-01-02T10:00:00")));

        PortfolioResponse portfolio = service.getPortfolio(USER_ID);

        assertEquals(new BigDecimal("10.0001"), portfolio.holdings().getFirst().averageCost());
    }

    @Test
    void omitsFullySoldSymbolsButCountsTheirTrades() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of(
                trade(1, "buy", "CLOSED", 5, "12.00", "2024-01-01T10:00:00"),
                trade(2, "sell", "CLOSED", 5, "13.00", "2024-01-02T10:00:00"),
                trade(3, "buy", "HELD", 3, "22.50", "2024-01-03T10:00:00")));

        PortfolioResponse portfolio = service.getPortfolio(USER_ID);

        assertEquals(1, portfolio.totalSymbolsHeld());
        assertEquals(3, portfolio.totalTradesCount());
        assertEquals("HELD", portfolio.holdings().getFirst().symbol());
    }

    @Test
    void returnsAnEmptyPortfolioWhenTheUserHasNoTrades() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of());

        PortfolioResponse portfolio = service.getPortfolio(USER_ID);

        assertEquals(USER_ID, portfolio.userId());
        assertEquals(0, portfolio.totalSymbolsHeld());
        assertEquals(0, portfolio.totalTradesCount());
        assertEquals(List.of(), portfolio.holdings());
    }

    @Test
    void rejectsSellsThatExceedAvailableFifoLots() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of(
                trade(1, "buy", "ACME", 2, "10.00", "2024-01-01T10:00:00"),
                trade(2, "sell", "ACME", 3, "11.00", "2024-01-02T10:00:00")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> service.getPortfolio(USER_ID));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, exception.getStatusCode());
    }

    @Test
    void returnsSymbolsInAlphabeticalOrder() {
        when(repository.findByUser_IdOrderByTimestampAscIdAsc(USER_ID)).thenReturn(List.of(
                trade(1, "buy", "ZETA", 1, "10.00", "2024-01-01T10:00:00"),
                trade(2, "buy", "ALPHA", 1, "20.00", "2024-01-02T10:00:00")));

        PortfolioResponse portfolio = service.getPortfolio(USER_ID);

        assertEquals("ALPHA", portfolio.holdings().get(0).symbol());
        assertEquals("ZETA", portfolio.holdings().get(1).symbol());
    }

    private Trade trade(
            Integer id,
            String type,
            String symbol,
            Integer shares,
            String price,
            String timestamp) {
        Trade trade = new Trade();
        trade.setId(id);
        trade.setType(type);
        trade.setSymbol(symbol);
        trade.setShares(shares);
        trade.setPrice(new BigDecimal(price));
        trade.setTimestamp(LocalDateTime.parse(timestamp));
        return trade;
    }
}
