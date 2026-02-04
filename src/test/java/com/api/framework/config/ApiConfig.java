package com.api.framework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration class for API test framework.
 * Loads configuration from properties file, with system property overrides.
 */
public final class ApiConfig {

    private static final Logger log = LoggerFactory.getLogger(ApiConfig.class);
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private ApiConfig() {
        // Prevent instantiation
    }

    private static void loadProperties() {
        try (InputStream input = ApiConfig.class.getClassLoader()
                .getResourceAsStream("api-config.properties")) {
            if (input != null) {
                properties.load(input);
                log.info("Loaded configuration from api-config.properties");
            } else {
                log.warn("api-config.properties not found, using defaults");
            }
        } catch (IOException e) {
            log.error("Failed to load configuration", e);
        }
    }

    /**
     * Get property value with system property override support.
     */
    private static String getProperty(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue));
    }

    // ==================== Base Configuration ====================

    public static final String BASE_URL = getProperty("api.base.url", "https://restful-booker.herokuapp.com");

    // ==================== Endpoints ====================

    public static final String AUTH_ENDPOINT = getProperty("api.endpoint.auth", "/auth");
    public static final String BOOKING_ENDPOINT = getProperty("api.endpoint.booking", "/booking");

    // ==================== Credentials ====================

    public static final String DEFAULT_USERNAME = getProperty("api.username", "admin");
    public static final String DEFAULT_PASSWORD = getProperty("api.password", "password123");

    // ==================== HTTP Status Codes ====================

    public static final int HTTP_OK = 200;
    public static final int HTTP_CREATED = 201;
    public static final int HTTP_NOT_FOUND = 404;

    // ==================== Helper Methods ====================

    public static String bookingEndpoint(int bookingId) {
        return BOOKING_ENDPOINT + "/" + bookingId;
    }
}
