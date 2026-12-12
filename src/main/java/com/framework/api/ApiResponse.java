package com.framework.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIResponse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** Immutable snapshot of a response. The body is read once, so it stays usable after the call. */
public final class ApiResponse {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final int status;
    private final String body;
    private final Map<String, String> headers;

    ApiResponse(APIResponse raw) {
        this.status = raw.status();
        this.body = raw.text();
        this.headers = raw.headers();
    }

    public int status() {
        return status;
    }

    public boolean ok() {
        return status >= 200 && status < 300;
    }

    public String body() {
        return body;
    }

    /** Header names are lower-case, as Playwright returns them. */
    public String header(String name) {
        return headers.get(name.toLowerCase());
    }

    public JsonNode json() {
        try {
            return MAPPER.readTree(body);
        } catch (IOException e) {
            throw new UncheckedIOException("Response is not valid JSON: " + body, e);
        }
    }

    public <T> T as(Class<T> type) {
        try {
            return MAPPER.readValue(body, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot map response to " + type.getSimpleName(), e);
        }
    }
}
