package com.dvtsoftware.stocktrade.service;

import com.dvtsoftware.stocktrade.model.PortfolioHolding;
import com.dvtsoftware.stocktrade.model.PortfolioResponse;
import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class PortfolioService {

    private static final int AVERAGE_COST_SCALE = 4;

    private final TradeRepository repository;

    public PortfolioService(TradeRepository repository) {
        this.repository = repository;
    }

    public PortfolioResponse getPortfolio(Integer userId) {
        List<Trade> trades = repository.findByUser_IdOrderByTimestampAscIdAsc(userId);
        Map<String, Deque<Lot>> lotsBySymbol = new TreeMap<>();

        for (Trade trade : trades) {
            validateTradeForPortfolio(trade);
            Deque<Lot> lots = lotsBySymbol.computeIfAbsent(trade.getSymbol(), ignored -> new ArrayDeque<>());

            if ("buy".equalsIgnoreCase(trade.getType())) {
                lots.addLast(new Lot(trade.getShares(), trade.getPrice()));
            } else if ("sell".equalsIgnoreCase(trade.getType())) {
                consumeLots(trade, lots);
            } else {
                throw unprocessable("Unsupported trade type");
            }
        }

        List<PortfolioHolding> holdings = new ArrayList<>();
        for (Map.Entry<String, Deque<Lot>> entry : lotsBySymbol.entrySet()) {
            long netShares = entry.getValue().stream().mapToLong(lot -> lot.remainingShares).sum();
            if (netShares == 0) {
                continue;
            }

            BigDecimal remainingCost = entry.getValue().stream()
                    .map(lot -> lot.price.multiply(BigDecimal.valueOf(lot.remainingShares)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal averageCost = remainingCost.divide(
                    BigDecimal.valueOf(netShares), AVERAGE_COST_SCALE, RoundingMode.HALF_UP);

            holdings.add(new PortfolioHolding(entry.getKey(), netShares, averageCost));
        }

        return new PortfolioResponse(userId, holdings.size(), trades.size(), List.copyOf(holdings));
    }

    private void validateTradeForPortfolio(Trade trade) {
        if (trade.getSymbol() == null || trade.getSymbol().isBlank()
                || trade.getType() == null
                || trade.getShares() == null || trade.getShares() <= 0
                || trade.getPrice() == null || trade.getPrice().signum() < 0
                || trade.getTimestamp() == null) {
            throw unprocessable("Trade history contains invalid data");
        }
    }

    private void consumeLots(Trade trade, Deque<Lot> lots) {
        int sharesToSell = trade.getShares();
        while (sharesToSell > 0) {
            Lot oldestLot = lots.peekFirst();
            if (oldestLot == null) {
                throw unprocessable("Sell quantity exceeds available shares for symbol " + trade.getSymbol());
            }

            int sharesConsumed = Math.min(sharesToSell, oldestLot.remainingShares);
            oldestLot.remainingShares -= sharesConsumed;
            sharesToSell -= sharesConsumed;
            if (oldestLot.remainingShares == 0) {
                lots.removeFirst();
            }
        }
    }

    private ResponseStatusException unprocessable(String message) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }

    private static final class Lot {
        private int remainingShares;
        private final BigDecimal price;

        private Lot(int shares, BigDecimal price) {
            this.remainingShares = shares;
            this.price = price;
        }
    }
}
