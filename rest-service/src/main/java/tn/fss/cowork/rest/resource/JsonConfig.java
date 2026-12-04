package tn.fss.cowork.rest.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

/**
 * SERVICE LAYER (REST) - JSON settings for Jackson (the library that converts objects <-> JSON).
 * Without this, dates like LocalDateTime cannot be converted.
 * With it, they are written as text: "2026-12-10T09:00:00".
 */
@Provider
public class JsonConfig implements ContextResolver<ObjectMapper> {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())                     // support java.time dates
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // write them as text, not numbers

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return mapper;
    }
}
