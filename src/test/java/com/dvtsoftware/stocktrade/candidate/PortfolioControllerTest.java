package com.dvtsoftware.stocktrade.candidate;

import com.dvtsoftware.stocktrade.contract.AbstractContractTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortfolioControllerTest extends AbstractContractTest {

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
