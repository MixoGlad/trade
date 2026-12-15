package com.dvtsoftware.stocktrade.service;

import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Legacy service layer 
 * Several query paths still have known defects.
 */
@Service
public class TradeService {

    private final TradeRepository repository;

    public TradeService(TradeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void erase() {
        repository.deleteAll();
    }

    @Transactional
    public void createTrade(Trade trade) {
        if (trade == null || trade.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trade id is required");
        }
        if (repository.existsById(trade.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trade id already exists");
        }
        repository.save(trade);
    }

    public Trade getTrade(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trade not found"));
    }
    
    public List<Trade> getAllTrades() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public List<Trade> getTradesByUser(Integer userId) {
        List<Trade> trades = repository.findByUser_IdOrderByIdAsc(userId);
        if (trades.isEmpty()) {
            throw new IllegalArgumentException("No trades for user");
        }
        return trades;
    }

    public List<Trade> getTradesBySymbolTypeAndDateRange(
            String symbol, String type, LocalDate start, LocalDate end) {
        if (!repository.existsBySymbol(symbol)) {
            throw new IllegalArgumentException("Symbol not found");
        }

        LocalDateTime rangeStart = start.atStartOfDay();
        LocalDateTime rangeEndExclusive = end.plusDays(1).atStartOfDay();

        return repository.findBySymbolAndTypeAndTimestampGreaterThanEqualAndTimestampLessThanOrderByIdAsc(
                symbol, type, rangeStart, rangeEndExclusive);
    }
}
