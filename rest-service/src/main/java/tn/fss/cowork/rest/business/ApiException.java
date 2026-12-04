package tn.fss.cowork.rest.business;

/**
 * BUSINESS - An error that the client must see, with its HTTP status code:
 *   400 Bad Request  : the data sent is wrong
 *   404 Not Found    : the thing asked for does not exist
 *   409 Conflict     : the data is correct but breaks a rule (duplicate, overlap...)
 * ErrorMapper turns it into the HTTP answer, e.g. status 404 + "Space 9 not found"
 */
public class ApiException extends RuntimeException {
    public final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public static ApiException badRequest(String message) {
        return new ApiException(400, message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(404, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(409, message);
    }
}
