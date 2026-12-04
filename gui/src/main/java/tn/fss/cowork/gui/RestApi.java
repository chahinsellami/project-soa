package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Small HTTP client for the REST service. Errors come back as ApiError with the server's message. */
public class RestApi {

    public static class ApiError extends Exception {
        public ApiError(String message) {
            super(message);
        }
    }

    // keeps amounts like 3.500 exact instead of turning them into the double 3.5
    static final ObjectMapper JSON = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    private final HttpClient http = HttpClient.newHttpClient();
    final String base = System.getProperty("rest.url", System.getenv().getOrDefault("REST_URL", "http://localhost:8080/api"));

    public JsonNode get(String path) throws ApiError { return send("GET", path, null); }
    public JsonNode post(String path, JsonNode body) throws ApiError { return send("POST", path, body); }
    public JsonNode put(String path, JsonNode body) throws ApiError { return send("PUT", path, body); }
    public void delete(String path) throws ApiError { send("DELETE", path, null); }

    private JsonNode send(String method, String path, JsonNode body) throws ApiError {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            JsonNode json = res.body().isBlank() ? JSON.nullNode() : JSON.readTree(res.body());
            if (res.statusCode() >= 400)
                throw new ApiError("HTTP " + res.statusCode() + ": " + json.path("error").asText(res.body()));
            return json;
        } catch (IOException e) {
            throw new ApiError("REST service unreachable at " + base + " (" + e.getClass().getSimpleName() + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiError("Interrupted");
        }
    }
}
