package com.framework.browser;

import com.microsoft.playwright.Page;

import java.util.Objects;

/** One browser session per thread, so TestNG parallel runs stay isolated. */
public final class PlaywrightManager {

    private static final ThreadLocal<PlaywrightSession> SESSION = new ThreadLocal<>();

    private PlaywrightManager() { }

    public static void start(String browserName) {
        SESSION.set(BrowserFactory.create(browserName));
    }

    public static PlaywrightSession session() {
        return Objects.requireNonNull(SESSION.get(), "No browser session on this thread");
    }

    public static Page page() {
        return session().page();
    }

    public static boolean isActive() {
        return SESSION.get() != null;
    }

    public static void stop() {
        PlaywrightSession session = SESSION.get();
        if (session != null) {
            try {
                session.close();
            } finally {
                SESSION.remove();
            }
        }
    }
}
