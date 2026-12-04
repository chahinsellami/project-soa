package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import java.time.LocalDateTime;

/** JAXB has no built-in mapping for java.time: dates travel as ISO-8601 text (2026-12-10T09:00). */
public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {
    @Override
    public LocalDateTime unmarshal(String v) {
        return v == null ? null : LocalDateTime.parse(v.trim());
    }

    @Override
    public String marshal(LocalDateTime v) {
        return v == null ? null : v.toString();
    }
}
