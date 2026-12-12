package com.framework.pages;

import com.framework.browser.PlaywrightManager;
import com.framework.config.ConfigManager;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Shared behaviour for all pages. Subclasses keep their locators private. */
public abstract class BasePage {

    protected final Page page;
    protected final Logger log = LogManager.getLogger(getClass());
    private final int timeoutMs = ConfigManager.getInt("default.timeout.ms", 10000);

    protected BasePage() {
        this.page = PlaywrightManager.page();
    }

    protected void navigate(String path) {
        log.info("Navigating to {}", path);
        page.navigate(path);   // relative to base.url set on the context
    }

    protected Locator locator(String selector) {
        return page.locator(selector);
    }

    protected void click(String selector) {
        log.debug("Click {}", selector);
        locator(selector).click();
    }

    protected void fill(String selector, String value) {
        log.debug("Fill {}", selector);
        locator(selector).fill(value);
    }

    protected String text(String selector) {
        return locator(selector).textContent().trim();
    }

    protected boolean isVisible(String selector) {
        return locator(selector).isVisible();
    }

    protected void waitForVisible(String selector) {
        locator(selector).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeoutMs));
    }
}
