package tn.fss.cowork.rest.resource;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.cowork.rest.business.ApiException;

/**
 * SERVICE LAYER (REST) - Turns an error into an HTTP answer: a status code + the message as text.
 *   ApiException          -> its own status (400, 404, 409, 503)
 *   PersistenceException  -> 409 (MySQL refused: duplicate name, space still has reservations...)
 *   anything else         -> 500
 *
 * Jersey calls an ExceptionMapper when a method throws. @Provider makes Jersey find it.
 * (Bad JSON and failed @Valid checks are already answered with 400 by Jersey itself.)
 */
@Provider
public class ErrorMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception e) {
        int status = 500;
        String message = e.getMessage();
        if (e instanceof ApiException api) {
            status = api.status;
        } else if (e instanceof WebApplicationException web) {
            status = web.getResponse().getStatus();   // e.g. 404 for an unknown URL
        } else if (e instanceof PersistenceException) {
            status = 409;
            message = "Refused by the database (duplicate name, or the space still has reservations)";
        }
        return Response.status(status).type(MediaType.TEXT_PLAIN).entity(message).build();
    }
}
