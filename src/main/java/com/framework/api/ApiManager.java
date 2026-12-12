package com.framework.api;

import com.framework.config.ConfigManager;

import java.util.Objects;

/** One ApiClient per thread, mirroring PlaywrightManager, so parallel tests stay isolated. */
public final class ApiManager {

    private static final ThreadLocal<ApiClient> CLIENT = new ThreadLocal<>();

    private ApiManager() { }

    public static void start() {
        CLIENT.set(ApiClient.create(ConfigManager.get("api.base.url")));
    }

    public static ApiClient client() {
        return Objects.requireNonNull(CLIENT.get(), "No API client on this thread");
    }

    public static void stop() {
        ApiClient client = CLIENT.get();
        if (client != null) {
            try {
                client.close();
            } finally {
                CLIENT.remove();
            }
        }
    }
}
