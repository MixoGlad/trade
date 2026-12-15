package com.dvtsoftware.stocktrade.repository;

import com.dvtsoftware.stocktrade.model.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Integer> {

    List<Trade> findByUser_IdOrderByIdAsc(Integer userId);

    List<Trade> findByUser_IdOrderByTimestampAscIdAsc(Integer userId);

    boolean existsBySymbol(String symbol);

    List<Trade> findBySymbolAndTypeAndTimestampGreaterThanEqualAndTimestampLessThanOrderByIdAsc(
            String symbol,
            String type,
            LocalDateTime start,
            LocalDateTime endExclusive);

    List<Trade> findBySymbolAndTimestampGreaterThanEqualAndTimestampLessThan(
            String symbol,
            LocalDateTime start,
            LocalDateTime endExclusive);
}
