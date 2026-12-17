package com.dvtsoftware.stocktrade.controller;

import com.dvtsoftware.stocktrade.model.PortfolioResponse;
import com.dvtsoftware.stocktrade.model.StockPriceResponse;
import com.dvtsoftware.stocktrade.model.Trade;
import com.dvtsoftware.stocktrade.service.PortfolioService;
import com.dvtsoftware.stocktrade.service.StockPriceService;
import com.dvtsoftware.stocktrade.service.TradeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
public class TradeController {

    private final TradeService tradeService;
    private final StockPriceService stockPriceService;
    private final PortfolioService portfolioService;
    
    public TradeController(
            TradeService tradeService,
            StockPriceService stockPriceService,
            PortfolioService portfolioService) {
        this.tradeService = tradeService;
        this.stockPriceService = stockPriceService;
        this.portfolioService = portfolioService;
    }

    @GetMapping("/")
    public String getApiInfo() {
        return "StockTrade API";
    }

    @DeleteMapping("/erase")
    public ResponseEntity<Void> erase() {
        tradeService.erase();
        
        return ResponseEntity.ok().build();

    }

    @PostMapping("/trades")
    public ResponseEntity<Void> createTrade(@RequestBody Trade trade) {
        tradeService.createTrade(trade);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/trades/{id}")
    public Trade getTrade(@PathVariable("id") Integer id) {
        return tradeService.getTrade(id);
    }

    @GetMapping("/trades")
    public List<Trade> getAllTrades() {
        return tradeService.getAllTrades();
    }

    @GetMapping("/trades/users/{userId}")
    public List<Trade> getTradesByUser(@PathVariable("userId") Integer userId) {
        return tradeService.getTradesByUser(userId);
    }

    @GetMapping("/trades/users/{userId}/portfolio")
    public PortfolioResponse getPortfolio(@PathVariable("userId") Integer userId) {
        return portfolioService.getPortfolio(userId);
    }

    @GetMapping("/trades/stocks/{symbol}")
    public List<Trade> getTradesBySymbol(
            @PathVariable("symbol") String symbol,
            @RequestParam("type") String type,
            @RequestParam("start") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
            @RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        validateDateRange(start, end);
        return tradeService.getTradesBySymbolTypeAndDateRange(symbol, type, start, end);
    }


    @GetMapping("/stocks/{symbol}/price")
    public StockPriceResponse getPriceRange(
            @PathVariable("symbol") String symbol,
            @RequestParam("start") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
            @RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        validateDateRange(start, end);
        return stockPriceService.getPriceRange(symbol, start, end);
    }

    private void validateDateRange(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start must be on or before end");
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleIllegalArgument() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Void> handleTypeMismatch() {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Void> handleResponseStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).build();
    }
}
