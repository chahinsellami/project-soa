package tn.fss.cowork.xml;

import org.junit.jupiter.api.Test;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Automatic checks for the XML part (run with: mvnw test). */
class XmlDemoTest {

    final URL xml = getClass().getResource("/coworking.xml");
    final URL xsd = getClass().getResource("/coworking.xsd");

    /** The sample file must respect the schema. */
    @Test
    void sampleDocumentIsValid() {
        assertDoesNotThrow(() -> XmlDemo.validate(xml, xsd));
    }

    /** We break the file on purpose: the schema must refuse each broken version. */
    @Test
    void schemaRejectsBadValues() throws Exception {
        String good = new String(xml.openStream().readAllBytes());

        // capacity is limited to 100 (maxInclusive)
        assertInvalid(good.replace("<capacity>8</capacity>", "<capacity>500</capacity>"));
        // KITCHEN is not in the list of allowed kinds (enumeration)
        assertInvalid(good.replace("<kind>DESK</kind>", "<kind>KITCHEN</kind>"));
        // member M999 does not exist (keyref)
        assertInvalid(good.replace("member=\"M002\"", "member=\"M999\""));
    }

    /** The XPath queries must return the expected answers. */
    @Test
    void xpathQueriesReturnExpectedData() throws Exception {
        var doc = XmlDemo.parse(xml);
        assertEquals(List.of("Meeting Room Olive"), XmlDemo.selectNodes(doc, "//space[kind='MEETING_ROOM']/name"));
        assertEquals(List.of("Event Hall Kerkennah"), XmlDemo.selectNodes(doc, "//space[@id = //reservation[@id='R0003']/@space]/name"));
        assertEquals("2", XmlDemo.computeValue(doc, "count(//reservation[status='CONFIRMED'])"));
    }

    /** Writes the content to a temporary file and checks that validation fails. */
    private void assertInvalid(String content) throws Exception {
        Path tmp = Files.createTempFile("bad", ".xml");
        Files.writeString(tmp, content);
        assertThrows(Exception.class, () -> XmlDemo.validate(tmp.toUri().toURL(), xsd));
    }
}
