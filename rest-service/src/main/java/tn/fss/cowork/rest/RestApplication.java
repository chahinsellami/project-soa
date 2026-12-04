package tn.fss.cowork.rest;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Configuration of Jersey (our JAX-RS implementation).
 * It scans the "resource" package and finds the resources, the error mappers and the JSON settings.
 */
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.cowork.rest.resource");
        // Use Jackson for JSON, but keep our own error messages (ErrorMappers)
        register(JacksonFeature.withoutExceptionMappers());
    }
}
