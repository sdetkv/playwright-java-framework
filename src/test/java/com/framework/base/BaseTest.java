package com.framework.base;

import com.framework.browser.PlaywrightManager;
import com.framework.browser.PlaywrightSession;
import com.framework.config.ConfigManager;
import com.microsoft.playwright.Tracing;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Browser precedence: -Dbrowser on the command line, then the testng.xml parameter,
 * then config.properties (or the BROWSER environment variable).
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    private static final Path TRACES = Path.of("target", "traces");

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("") String browserFromSuite, Method method) {
        String browser = resolveBrowser(browserFromSuite);
        log.info("START {} on {} [{}]", method.getName(), browser, Thread.currentThread().getName());

        PlaywrightManager.start(browser);
        if (ConfigManager.getBoolean("trace.on.failure", true)) {
            PlaywrightManager.session().context().tracing().start(
                    new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (!PlaywrightManager.isActive()) return;
            PlaywrightSession session = PlaywrightManager.session();
            boolean failed = result.getStatus() == ITestResult.FAILURE;

            if (failed) {
                log.error("FAILED: {}", result.getName(), result.getThrowable());
                if (ConfigManager.getBoolean("screenshot.on.failure", true)) {
                    Allure.addAttachment("Failure screenshot", "image/png",
                            new ByteArrayInputStream(session.screenshot()), "png");
                }
            }
            saveTrace(session, failed, result.getName());
        } catch (IOException e) {
            log.warn("Could not attach trace", e);
        } finally {
            PlaywrightManager.stop();
            log.info("END {} ({})", result.getName(), statusName(result.getStatus()));
        }
    }

    private void saveTrace(PlaywrightSession session, boolean failed, String testName) throws IOException {
        if (!ConfigManager.getBoolean("trace.on.failure", true)) return;
        if (!failed) {
            session.context().tracing().stop();
            return;
        }
        Files.createDirectories(TRACES);
        Path file = TRACES.resolve(sanitize(testName) + "-" + UUID.randomUUID() + ".zip");
        session.context().tracing().stop(new Tracing.StopOptions().setPath(file));
        try (InputStream in = Files.newInputStream(file)) {
            Allure.addAttachment("Playwright trace", "application/zip", in, "zip");
        }
        log.error("Trace saved: {}", file.toAbsolutePath());
    }

    private static String resolveBrowser(String fromSuite) {
        String fromCli = System.getProperty("browser");
        if (fromCli != null && !fromCli.isBlank()) return fromCli;
        if (fromSuite != null && !fromSuite.isBlank()) return fromSuite;
        return ConfigManager.get("browser", "chromium");
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static String statusName(int status) {
        return switch (status) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.FAILURE -> "FAIL";
            case ITestResult.SKIP -> "SKIP";
            default -> "UNKNOWN";
        };
    }
}
