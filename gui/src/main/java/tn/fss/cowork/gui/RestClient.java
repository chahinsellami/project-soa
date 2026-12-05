package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * The GUI's client for the REST service: sends HTTP requests and reads the JSON answers.
 * It uses HttpClient (built into Java) and Jackson (to read and write JSON).
 *
 * If the server answers with an error (status 400 or more), it throws ApiError
 * with the server's message, e.g. "HTTP 409: Meeting Room Olive is already booked during that time".
 */
public class RestClient {

    /** An error to show to the user. */
    public static class ApiError extends Exception {
        public ApiError(String message) {
            super(message);
        }
    }

    // Reads JSON. These two settings keep amounts exactly as the server sent them:
    // 80.000 stays "80.000" (not "80.0" or "8E+1")
    static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));

    private final HttpClient http = HttpClient.newHttpClient();

    private final String baseUrl = "http://localhost:8080/api";

    /** The address of the REST service (shown in the header of the window). */
    public String baseUrl() {
        return baseUrl;
    }

    public JsonNode get(String path) throws ApiError {
        return send("GET", path, null);
    }

    public JsonNode post(String path, JsonNode body) throws ApiError {
        return send("POST", path, body);
    }

    public JsonNode put(String path, JsonNode body) throws ApiError {
        return send("PUT", path, body);
    }

    public void delete(String path) throws ApiError {
        send("DELETE", path, null);
    }

    /** Sends one request and returns the JSON answer. */
    private JsonNode send(String method, String path, JsonNode body) throws ApiError {
        try {
            // 1. Build the request
            HttpRequest.BodyPublisher content;
            if (body == null) {
                content = HttpRequest.BodyPublishers.noBody();
            } else {
                content = HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body));
            }
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method(method, content)
                    .build();

            // 2. Send it and read the answer
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            // 3. An error status? The server wrote the reason as plain text
            if (response.statusCode() >= 400) {
                throw new ApiError("HTTP " + response.statusCode() + ": " + response.body());
            }
            if (response.body().isBlank()) {
                return JSON.nullNode();   // e.g. 204 No Content after a DELETE
            }
            return JSON.readTree(response.body());
        } catch (IOException e) {
            throw new ApiError("REST service unreachable at " + baseUrl + " (is it started?)");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiError("Interrupted");
        }
    }
}
