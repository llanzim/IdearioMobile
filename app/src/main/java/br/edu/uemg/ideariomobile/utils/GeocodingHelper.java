package br.edu.uemg.ideariomobile.utils;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GeocodingHelper {

    public interface Callback {
        void onResult(String locationName, boolean resolvedOnline);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int TIMEOUT_MS = 5000;

    private GeocodingHelper() {
    }

    public static String formatCoordinates(double latitude, double longitude) {
        return String.format(Locale.US, "%.5f, %.5f", latitude, longitude);
    }

    public static void resolveLocationName(double latitude, double longitude, Callback callback) {
        final String fallback = formatCoordinates(latitude, longitude);

        EXECUTOR.execute(() -> {
            String resolved = fetchFromNominatim(latitude, longitude);
            boolean onlineSuccess = resolved != null && !resolved.trim().isEmpty();
            String finalName = onlineSuccess ? resolved : fallback;

            MAIN_HANDLER.post(() -> {
                if (callback != null) {
                    callback.onResult(finalName, onlineSuccess);
                }
            });
        });
    }

    private static String fetchFromNominatim(double latitude, double longitude) {
        HttpURLConnection connection = null;
        try {
            String urlStr = String.format(
                    Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=json&lat=%.6f&lon=%.6f&zoom=16&addressdetails=1",
                    latitude,
                    longitude
            );
            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", "IdearioMobile/1.0 (br.edu.uemg.ideariomobile)");
            connection.setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9");

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            return parseLocationJson(sb.toString());
        } catch (IOException | SecurityException e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String parseLocationJson(String jsonText) {
        try {
            JSONObject root = new JSONObject(jsonText);
            JSONObject address = root.optJSONObject("address");
            if (address != null) {
                String neighborhood = firstNonEmpty(
                        address.optString("suburb", ""),
                        address.optString("neighbourhood", ""),
                        address.optString("quarter", ""),
                        address.optString("road", "")
                );
                String city = firstNonEmpty(
                        address.optString("city", ""),
                        address.optString("town", ""),
                        address.optString("municipality", ""),
                        address.optString("village", "")
                );
                String state = address.optString("state", "").trim();

                if (!neighborhood.isEmpty() && !city.isEmpty()) {
                    return neighborhood + ", " + city;
                }
                if (!city.isEmpty() && !state.isEmpty()) {
                    return city + " - " + state;
                }
                if (!city.isEmpty()) {
                    return city;
                }
                if (!neighborhood.isEmpty()) {
                    return neighborhood;
                }
            }

            String displayName = root.optString("display_name", "").trim();
            if (!displayName.isEmpty()) {
                String[] parts = displayName.split(",");
                if (parts.length >= 2) {
                    return parts[0].trim() + ", " + parts[1].trim();
                }
                return displayName;
            }
            return null;
        } catch (JSONException e) {
            return null;
        }
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }
}