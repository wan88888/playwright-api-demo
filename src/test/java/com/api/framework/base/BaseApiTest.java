package com.api.framework.base;

import com.api.framework.config.ApiConfig;
import com.api.framework.utils.JsonUtils;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Base class for all API tests.
 * Manages Playwright lifecycle and provides common HTTP methods.
 */
public abstract class BaseApiTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected static Playwright playwright;
    protected static APIRequestContext requestContext;
    protected static String authToken;

    @BeforeAll
    static void setUpAll() {
        playwright = Playwright.create();
        requestContext = playwright.request().newContext();
    }

    @AfterAll
    static void tearDownAll() {
        if (requestContext != null) {
            requestContext.dispose();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        log.info("========== Starting: {} ==========", testInfo.getDisplayName());
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        log.info("========== Finished: {} ==========", testInfo.getDisplayName());
    }

    // ==================== Authentication ====================

    /**
     * Authenticate and store the token for subsequent requests.
     */
    protected String authenticate(String username, String password) {
        APIResponse response = post(ApiConfig.AUTH_ENDPOINT, Map.of(
                "username", username,
                "password", password
        ));
        String body = response.text();
        logResponse("Auth", response, body);

        authToken = JsonUtils.getString(body, "token");
        return authToken;
    }

    /**
     * Authenticate with default credentials.
     */
    protected String authenticate() {
        return authenticate(ApiConfig.DEFAULT_USERNAME, ApiConfig.DEFAULT_PASSWORD);
    }

    /**
     * Ensure authentication is done, authenticate if not.
     */
    protected void ensureAuthenticated() {
        if (authToken == null) {
            authenticate();
        }
    }

    // ==================== HTTP Methods ====================

    protected APIResponse get(String endpoint) {
        log.debug("GET {}", endpoint);
        return requestContext.get(ApiConfig.BASE_URL + endpoint);
    }

    protected APIResponse get(String endpoint, RequestOptions options) {
        log.debug("GET {} with options", endpoint);
        return requestContext.get(ApiConfig.BASE_URL + endpoint, options);
    }

    protected APIResponse post(String endpoint, Object data) {
        log.debug("POST {}", endpoint);
        return requestContext.post(
                ApiConfig.BASE_URL + endpoint,
                RequestOptions.create()
                        .setHeader("Content-Type", "application/json")
                        .setData(data)
        );
    }

    protected APIResponse put(String endpoint, Object data) {
        log.debug("PUT {}", endpoint);
        return requestContext.put(ApiConfig.BASE_URL + endpoint, buildAuthOptions(data));
    }

    protected APIResponse patch(String endpoint, Object data) {
        log.debug("PATCH {}", endpoint);
        return requestContext.patch(ApiConfig.BASE_URL + endpoint, buildAuthOptions(data));
    }

    protected APIResponse delete(String endpoint) {
        log.debug("DELETE {}", endpoint);
        return requestContext.delete(ApiConfig.BASE_URL + endpoint, buildAuthOptions(null));
    }

    // ==================== Private Helpers ====================

    private RequestOptions buildAuthOptions(Object data) {
        RequestOptions options = RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setHeader("Accept", "application/json");

        if (authToken != null) {
            options.setHeader("Cookie", "token=" + authToken);
        }
        if (data != null) {
            options.setData(data);
        }
        return options;
    }

    // ==================== Logging ====================

    protected void logResponse(String operation, APIResponse response, String body) {
        log.info("[{}] Status: {} {}", operation, response.status(), response.statusText());
        log.debug("[{}] Body:\n{}", operation, JsonUtils.prettyPrint(body));
    }

    protected void logResponse(String operation, APIResponse response) {
        logResponse(operation, response, response.text());
    }
}
