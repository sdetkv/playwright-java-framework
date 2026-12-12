package com.framework.browser;

import com.framework.config.ConfigManager;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/** Creates a fresh session for chromium, firefox, webkit, chrome or edge. */
public final class BrowserFactory {

    private BrowserFactory() { }

    public static PlaywrightSession create(String browserName) {
        Playwright playwright = Playwright.create();
        try {
            String name = browserName.trim().toLowerCase();
            BrowserType type;
            String channel;
            switch (name) {
                case "chromium" -> { type = playwright.chromium(); channel = ""; }
                case "chrome"   -> { type = playwright.chromium(); channel = "chrome"; }
                case "edge", "msedge" -> { type = playwright.chromium(); channel = "msedge"; }
                case "firefox"  -> { type = playwright.firefox(); channel = ""; }
                case "webkit", "safari" -> { type = playwright.webkit(); channel = ""; }
                default -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
            }

            BrowserType.LaunchOptions launch = new BrowserType.LaunchOptions()
                    .setHeadless(ConfigManager.getBoolean("headless", true))
                    .setSlowMo(ConfigManager.getInt("slow.mo.ms", 0));
            if (!channel.isBlank()) {
                launch.setChannel(channel);
            }
            Browser browser = type.launch(launch);

            BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                    .setBaseURL(ConfigManager.get("base.url"))
                    .setViewportSize(ConfigManager.getInt("viewport.width", 1920),
                                     ConfigManager.getInt("viewport.height", 1080)));
            context.setDefaultTimeout(ConfigManager.getInt("default.timeout.ms", 10000));

            Page page = context.newPage();
            return new PlaywrightSession(playwright, browser, context, page);
        } catch (RuntimeException e) {
            playwright.close();
            throw e;
        }
    }
}
