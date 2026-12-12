package com.framework.base;

import com.framework.api.ApiManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Base class for API tests. Starts one API client per test, with no browser. */
public abstract class BaseApiTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("START API test on [{}]", Thread.currentThread().getName());
        ApiManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                log.error("FAILED: {}", result.getName(), result.getThrowable());
            }
        } finally {
            ApiManager.stop();
            log.info("END API test {}", result.getName());
        }
    }
}
