package com.dvtsoftware.stocktrade.controller;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        TradesControllerTest.class,
        StocksControllerTest.class,
        ResourcesControllerTest.class,
        RootControllerTest.class,
        NoResourcesStocksControllerTest.class,
        NoResourcesTradesControllerTest.class
})
public class TestSuite {
}
