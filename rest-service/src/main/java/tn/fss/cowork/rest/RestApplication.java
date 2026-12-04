package tn.fss.cowork.rest;

import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Configuration of Jersey (our JAX-RS implementation).
 * It scans the "resource" package and finds the resources, the error mapper and the JSON settings.
 */
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.cowork.rest.resource");
        // A wrong JSON value (e.g. "capacity": 500) -> 400 with the reason written in the answer
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
    }
}
