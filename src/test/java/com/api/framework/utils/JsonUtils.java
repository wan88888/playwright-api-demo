package com.api.framework.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Utility class for JSON operations.
 */
public final class JsonUtils {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonUtils() {
        // Prevent instantiation
    }

    /**
     * Pretty print a JSON string.
     */
    public static String prettyPrint(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        try {
            JsonElement element = JsonParser.parseString(json);
            return GSON.toJson(element);
        } catch (Exception e) {
            return json;
        }
    }

    /**
     * Parse JSON string to JsonObject.
     */
    public static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    /**
     * Get a string value from JSON by key.
     */
    public static String getString(String json, String key) {
        JsonObject obj = parse(json);
        return obj.has(key) ? obj.get(key).getAsString() : null;
    }

    /**
     * Get an integer value from JSON by key.
     */
    public static int getInt(String json, String key) {
        return parse(json).get(key).getAsInt();
    }

    /**
     * Get a boolean value from JSON by key.
     */
    public static boolean getBoolean(String json, String key) {
        return parse(json).get(key).getAsBoolean();
    }

    /**
     * Get a nested JsonObject by key.
     */
    public static JsonObject getObject(String json, String key) {
        return parse(json).getAsJsonObject(key);
    }

    /**
     * Check if JSON has a specific key.
     */
    public static boolean hasKey(String json, String key) {
        try {
            return parse(json).has(key);
        } catch (Exception e) {
            return false;
        }
    }
}
