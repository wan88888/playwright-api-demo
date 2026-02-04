package com.api.framework.utils;

import com.api.framework.config.ApiConfig;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Utility class for common API test assertions.
 */
public final class AssertionUtils {

    private AssertionUtils() {
        // Prevent instantiation
    }

    // ==================== Status Code Assertions ====================

    /**
     * Assert that the response has the expected status code.
     */
    public static void assertStatus(APIResponse response, int expectedStatus) {
        assertEquals(expectedStatus, response.status(),
                "Expected status " + expectedStatus + " but got " + response.status());
    }

    /**
     * Assert that the response is OK (200).
     */
    public static void assertOk(APIResponse response) {
        assertStatus(response, ApiConfig.HTTP_OK);
    }

    /**
     * Assert that the response is Not Found (404).
     */
    public static void assertNotFound(APIResponse response) {
        assertStatus(response, ApiConfig.HTTP_NOT_FOUND);
    }

    // ==================== JSON Body Assertions ====================

    /**
     * Assert that the response body contains a specific key.
     */
    public static void assertHasKey(String json, String key) {
        assertTrue(JsonUtils.hasKey(json, key),
                "Expected JSON to contain key: " + key);
    }

    /**
     * Assert that a JSON field equals the expected string value.
     */
    public static void assertJsonEquals(String json, String key, String expectedValue) {
        String actualValue = JsonUtils.getString(json, key);
        assertEquals(expectedValue, actualValue,
                "Expected " + key + " to be '" + expectedValue + "' but was '" + actualValue + "'");
    }

    /**
     * Assert that a JSON field equals the expected integer value.
     */
    public static void assertJsonEquals(String json, String key, int expectedValue) {
        int actualValue = JsonUtils.getInt(json, key);
        assertEquals(expectedValue, actualValue,
                "Expected " + key + " to be " + expectedValue + " but was " + actualValue);
    }

    /**
     * Assert that a nested JSON object field equals the expected value.
     */
    public static void assertNestedJsonEquals(String json, String objectKey, String fieldKey, String expectedValue) {
        JsonObject nested = JsonUtils.getObject(json, objectKey);
        assertNotNull(nested, "Expected nested object '" + objectKey + "' to exist");
        String actualValue = nested.get(fieldKey).getAsString();
        assertEquals(expectedValue, actualValue,
                "Expected " + objectKey + "." + fieldKey + " to be '" + expectedValue + "' but was '" + actualValue + "'");
    }

    // ==================== Response Body Assertions ====================

    /**
     * Assert that the response body is not empty.
     */
    public static void assertBodyNotEmpty(APIResponse response) {
        String body = response.text();
        assertNotNull(body, "Response body should not be null");
        assertFalse(body.isEmpty(), "Response body should not be empty");
    }
}
