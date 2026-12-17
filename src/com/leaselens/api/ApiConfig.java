package com.leaselens.api;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class is storing the API keys and URLs for all the APIs we use
 * The keys are read from environment variables or from a .env file in the project folder
 * (copy .env.example to .env and put your own free keys there)
 *
 * pre-condition: none
 * post-condition: none
 */
public class ApiConfig {

    // MBTA API - get free key at https://api-v3.mbta.com
    public static final String MBTA_API_KEY = readKey("MBTA_API_KEY");
    public static final String MBTA_BASE_URL = "https://api-v3.mbta.com";

    // Overpass API (OpenStreetMap) - no key needed, counts nearby amenities for walkability
    public static final String OVERPASS_BASE_URL = "https://overpass-api.de/api/interpreter";
    // backup overpass server in case main one is busy
    public static final String OVERPASS_BACKUP_URL = "https://overpass.kumi.systems/api/interpreter";

    // OpenStreetMap Nominatim - no key needed
    public static final String NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/search";

    // Boston Crime Open Data API - no key needed, completely free
    public static final String BOSTON_CRIME_BASE_URL = "https://data.boston.gov/api/3/action/datastore_search_sql";

    // Recreation.gov RIDB API - get free key at https://ridb.recreation.gov
    public static final String RECREATION_BASE_URL = "https://ridb.recreation.gov/api/v1/recareas";
    public static final String RECREATION_API_KEY = readKey("RECREATION_API_KEY");

    /**
     * This method is reading one key, first from the environment, then from the .env file
     *
     * pre-condition: name is not null
     * post-condition: returns the key, or an empty string (with a warning) if it is not set
     */
    private static String readKey(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = readDotEnv().get(name);
        }
        if (value == null || value.isBlank()) {
            System.err.println("Warning: " + name + " is not set. Add it to the .env file.");
            return "";
        }
        return value.trim();
    }

    /**
     * This method is reading KEY=value lines from the .env file in the working folder
     *
     * pre-condition: none
     * post-condition: returns the pairs found, or an empty map if there is no .env file
     */
    private static Map<String, String> readDotEnv() {
        Map<String, String> pairs = new HashMap<>();
        Path file = Path.of(".env");
        if (!Files.isRegularFile(file)) {
            return pairs;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (String line : lines) {
                String trimmed = line.trim();
                int equals = trimmed.indexOf('=');
                if (trimmed.isEmpty() || trimmed.startsWith("#") || equals < 1) {
                    continue;
                }
                String value = trimmed.substring(equals + 1).trim();
                if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                pairs.put(trimmed.substring(0, equals).trim(), value);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not read .env: " + e.getMessage());
        }
        return pairs;
    }
}
