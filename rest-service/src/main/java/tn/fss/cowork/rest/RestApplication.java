package tn.fss.cowork.rest;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

/** Jersey configuration: scans resources, error mappers and JSON settings in the resource package. */
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.cowork.rest.resource");
        register(JacksonFeature.withoutExceptionMappers()); // our ErrorMappers give the JSON error shape
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
    }
}
