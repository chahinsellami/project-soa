package tn.fss.cowork.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ext.ContextResolver;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

/** Jersey configuration: resources, error mappers and JSON with ISO dates (2026-12-10T09:00:00). */
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.cowork.rest.resource");
        register(JacksonFeature.withoutExceptionMappers()); // our ErrorMappers give the JSON error shape
        register((ContextResolver<ObjectMapper>) type -> new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS));
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
    }
}
