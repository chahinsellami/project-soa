package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import java.time.LocalDateTime;

/**
 * MODEL - Helper for JAXB.
 * JAXB does not know how to write a LocalDateTime in XML, so we tell it:
 *   marshal   : Java -> XML   2026-12-10T09:00 (object) becomes the text "2026-12-10T09:00"
 *   unmarshal : XML -> Java   the text becomes a LocalDateTime again
 */
public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {

    @Override
    public LocalDateTime unmarshal(String text) {
        if (text == null) return null;
        return LocalDateTime.parse(text.trim());
    }

    @Override
    public String marshal(LocalDateTime date) {
        if (date == null) return null;
        return date.toString();
    }
}
