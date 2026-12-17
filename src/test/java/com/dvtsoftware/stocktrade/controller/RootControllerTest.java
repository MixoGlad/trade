package com.dvtsoftware.stocktrade.controller;

import com.dvtsoftware.stocktrade.contract.AbstractContractTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RootControllerTest extends AbstractContractTest {

    @Test
    void returnsApiInfoAtRootPath() throws Exception {
        mockMvc.perform(get(path("/")))
                .andExpect(status().isOk())
                .andExpect(content().string("StockTrade API"));
    }
}
