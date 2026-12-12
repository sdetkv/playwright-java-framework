package com.framework.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.framework.config.ConfigManager;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/** Thin wrapper around Playwright's APIRequestContext. Every call is logged and attached to Allure. */
public final class ApiClient implements AutoCloseable {

    private static final Logger log = LogManager.getLogger(ApiClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int MAX_ATTACHMENT_CHARS = 4000;

    private final Playwright playwright;
    private final APIRequestContext request;

    private ApiClient(Playwright playwright, APIRequestContext request) {
        this.playwright = playwright;
        this.request = request;
    }

    public static ApiClient create(String baseUrl) {
        Playwright playwright = Playwright.create();
        try {
            APIRequestContext request = playwright.request().newContext(
                    new APIRequest.NewContextOptions()
                            .setBaseURL(baseUrl)
                            .setTimeout(ConfigManager.getInt("api.timeout.ms", 10000))
                            .setExtraHTTPHeaders(Map.of("Accept", "application/json")));
            return new ApiClient(playwright, request);
        } catch (RuntimeException e) {
            playwright.close();
            throw e;
        }
    }

    public ApiResponse get(String path) {
        return execute("GET", path, RequestOptions.create(), null);
    }

    public ApiResponse get(String path, Map<String, Object> query) {
        return execute("GET", withQuery(path, query), RequestOptions.create(), null);
    }

    public ApiResponse post(String path, Object body) {
        return withBody("POST", path, body);
    }

    public ApiResponse put(String path, Object body) {
        return withBody("PUT", path, body);
    }

    public ApiResponse patch(String path, Object body) {
        return withBody("PATCH", path, body);
    }

    public ApiResponse delete(String path) {
        return execute("DELETE", path, RequestOptions.create(), null);
    }

    private ApiResponse withBody(String method, String path, Object body) {
        String json = toJson(body);
        RequestOptions options = RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(json);
        return execute(method, path, options, json);
    }

    private ApiResponse execute(String method, String path, RequestOptions options, String requestBody) {
        log.info("API {} {}", method, path);
        if (requestBody != null) {
            log.debug("Request body: {}", requestBody);
        }

        APIResponse raw = switch (method) {
            case "GET" -> request.get(path, options);
            case "POST" -> request.post(path, options);
            case "PUT" -> request.put(path, options);
            case "PATCH" -> request.patch(path, options);
            case "DELETE" -> request.delete(path, options);
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        };

        ApiResponse response = new ApiResponse(raw);
        log.info("API {} {} -> {}", method, path, response.status());
        attach(method, path, requestBody, response);
        return response;
    }

    private static void attach(String method, String path, String requestBody, ApiResponse response) {
        String text = method + " " + path + "\n\n"
                + "Request body:\n" + (requestBody == null ? "(none)" : requestBody) + "\n\n"
                + "Status: " + response.status() + "\n\n"
                + "Response body:\n" + truncate(response.body());
        Allure.addAttachment("API " + method + " " + path, "text/plain", text, "txt");
    }

    private static String truncate(String text) {
        return text.length() <= MAX_ATTACHMENT_CHARS
                ? text
                : text.substring(0, MAX_ATTACHMENT_CHARS) + "\n...(truncated)";
    }

    private static String withQuery(String path, Map<String, Object> query) {
        if (query == null || query.isEmpty()) {
            return path;
        }
        String qs = query.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(String.valueOf(e.getValue()), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return path + (path.contains("?") ? "&" : "?") + qs;
    }

    private static String toJson(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot serialise request body", e);
        }
    }

    @Override
    public void close() {
        try {
            request.dispose();
        } finally {
            playwright.close();
        }
    }
}
