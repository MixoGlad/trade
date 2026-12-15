package com.dvtsoftware.stocktrade.contract;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractContractTest {

    @Autowired
    protected MockMvc mockMvc;

    @Value("${assessment.api.base-path:}")
    private String basePath;

    protected final String path(String suffix) {
        return AssessmentPaths.path(basePath, suffix);
    }
}
