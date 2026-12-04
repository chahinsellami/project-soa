package tn.fss.cowork.xml;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class XmlDemoTest {

    final URL xml = getClass().getResource("/coworking.xml");
    final URL xsd = getClass().getResource("/coworking.xsd");

    @Test
    void sampleDocumentIsValid() {
        assertDoesNotThrow(() -> XmlDemo.validate(xml, xsd));
    }

    @Test
    void schemaRejectsBadValuesAndDanglingReferences() throws Exception {
        String good = new String(xml.openStream().readAllBytes());
        assertInvalid(good.replace("<capacity>8</capacity>", "<capacity>500</capacity>"));   // maxInclusive
        assertInvalid(good.replace("<kind>DESK</kind>", "<kind>KITCHEN</kind>"));            // enumeration
        assertInvalid(good.replace("member=\"M002\"", "member=\"M999\""));                   // keyref
    }

    @Test
    void xpathQueriesReturnExpectedData() throws Exception {
        var doc = XmlDemo.parse(xml);
        assertEquals(List.of("Meeting Room Olive"), XmlDemo.query(doc, XmlDemo.QUERIES.get("Names of all meeting rooms")));
        assertEquals(List.of("2"), XmlDemo.query(doc, XmlDemo.QUERIES.get("Number of confirmed reservations")));
        assertEquals(List.of("Event Hall Kerkennah"), XmlDemo.query(doc, XmlDemo.QUERIES.get("Space booked by reservation R0003")));
    }

    private void assertInvalid(String content) throws Exception {
        Path tmp = Files.createTempFile("bad", ".xml");
        Files.writeString(tmp, content);
        assertThrows(SAXException.class, () -> XmlDemo.validate(tmp.toUri().toURL(), xsd));
    }
}
