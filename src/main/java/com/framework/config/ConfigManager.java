package com.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Resolution order (first match wins):
 *   1. JVM system property   -Dbrowser=firefox
 *   2. Environment variable  BROWSER=firefox   (dots become underscores, upper case)
 *   3. config/config.properties
 */
public final class ConfigManager {

    private static final Properties FILE_PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config/config.properties not found on classpath");
            }
            FILE_PROPERTIES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config/config.properties", e);
        }
    }

    private ConfigManager() { }

    /** Returns the value for a key, or null if no source defines it. */
    public static String get(String key) {
        String value = System.getProperty(key);
        if (value != null) return value;

        value = System.getenv(toEnvName(key));
        if (value != null) return value;

        return FILE_PROPERTIES.getProperty(key);
    }

    /** Returns the value, or the default if the key is missing or blank. */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    public static int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    private static String toEnvName(String key) {
        return key.replace('.', '_').toUpperCase();
    }
}
