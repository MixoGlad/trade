package com.dvtsoftware.stocktrade.candidate;

import com.dvtsoftware.stocktrade.contract.AbstractContractTest;
import com.dvtsoftware.stocktrade.repository.TradeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortfolioControllerTest extends AbstractContractTest {

    @Autowired
    private TradeRepository tradeRepository;

    @AfterEach
    void removeTradesCreatedByPortfolioApiTest() {
        tradeRepository.deleteAllById(List.of(2_000_000_001, 2_000_000_002, 2_000_000_003));
    }

    @Test
    void returnsFifoPortfolioWithFourDecimalJsonCost() throws Exception {
        int userId = 2_000_000_000;
        mockMvc.perform(post(path("/trades"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": 2000000001, "type": "buy", "user": {"id": 2000000000, "name": "Portfolio API Test"}, "symbol": "ACME", "shares": 2, "price": 10.00, "timestamp": "2024-01-01 10:00:00"}
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post(path("/trades"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": 2000000002, "type": "buy", "user": {"id": 2000000000, "name": "Portfolio API Test"}, "symbol": "ACME", "shares": 2, "price": 20.00, "timestamp": "2024-01-02 10:00:00"}
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post(path("/trades"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": 2000000003, "type": "sell", "user": {"id": 2000000000, "name": "Portfolio API Test"}, "symbol": "ACME", "shares": 1, "price": 30.00, "timestamp": "2024-01-03 10:00:00"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get(path("/trades/users/" + userId + "/portfolio")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.totalSymbolsHeld").value(1))
                .andExpect(jsonPath("$.totalTradesCount").value(3))
                .andExpect(jsonPath("$.holdings[0].symbol").value("ACME"))
                .andExpect(jsonPath("$.holdings[0].netShares").value(3))
                .andExpect(content().string(containsString("\"averageCost\":16.6667")));
    }

    @Test
    void returnsAnEmptyPortfolioForAnIdWithoutTrades() throws Exception {
        int userIdWithoutTrades = Integer.MAX_VALUE;

        mockMvc.perform(get(path("/trades/users/" + userIdWithoutTrades + "/portfolio")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userIdWithoutTrades))
                .andExpect(jsonPath("$.totalSymbolsHeld").value(0))
                .andExpect(jsonPath("$.totalTradesCount").value(0))
                .andExpect(jsonPath("$.holdings").isEmpty());
    }

    @Test
    void rejectsMalformedUserIds() throws Exception {
        mockMvc.perform(get(path("/trades/users/not-an-int/portfolio")))
                .andExpect(status().isBadRequest());
    }
}
