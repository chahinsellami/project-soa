package tn.fss.cowork.rest.resource;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.cowork.rest.business.ApiException;

import java.util.Map;
import java.util.stream.Collectors;

/** Turns every error into the same JSON shape: {"status": 404, "error": "..."}. */
public final class ErrorMappers {

    private ErrorMappers() {
    }

    static Response json(int status, String message) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("status", status, "error", message)).build();
    }

    @Provider
    public static class Api implements ExceptionMapper<ApiException> {
        public Response toResponse(ApiException e) {
            return json(e.status, e.getMessage());
        }
    }

    /** Bean Validation failures (@NotBlank, @Email, ...) -> 400 listing each bad field. */
    @Provider
    public static class Validation implements ExceptionMapper<ConstraintViolationException> {
        public Response toResponse(ConstraintViolationException e) {
            String details = e.getConstraintViolations().stream()
                    .map(v -> {
                        String path = v.getPropertyPath().toString();
                        return path.substring(path.lastIndexOf('.') + 1) + " " + v.getMessage();
                    })
                    .sorted().collect(Collectors.joining("; "));
            return json(400, details);
        }
    }

    /** Malformed JSON or a wrong value type (e.g. "plan": "GOLD") -> 400. */
    @Provider
    public static class BadJson implements ExceptionMapper<JsonProcessingException> {
        public Response toResponse(JsonProcessingException e) {
            return json(400, "Invalid JSON: " + e.getOriginalMessage());
        }
    }

    /** A database constraint the business checks did not catch -> 409. */
    @Provider
    public static class Database implements ExceptionMapper<PersistenceException> {
        public Response toResponse(PersistenceException e) {
            return json(409, "Database constraint violated");
        }
    }

    /** 404 for unknown URLs, 405 for wrong verbs, bad query parameters, etc. */
    @Provider
    public static class Web implements ExceptionMapper<WebApplicationException> {
        public Response toResponse(WebApplicationException e) {
            return json(e.getResponse().getStatus(), e.getMessage());
        }
    }
}
