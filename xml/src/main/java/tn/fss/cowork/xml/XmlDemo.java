package tn.fss.cowork.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A1 - XML technologies with JAXP: XSD validation and XPath queries on coworking.xml.
 * Run: mvn -pl xml exec:java
 */
public class XmlDemo {

    /** XPath queries shown in the report, with what each one answers. */
    static final Map<String, String> QUERIES = new LinkedHashMap<>();
    static {
        QUERIES.put("Names of all meeting rooms", "//space[kind='MEETING_ROOM']/name");
        QUERIES.put("Spaces for 5 people or more", "//space[capacity >= 5]/name");
        QUERIES.put("Spaces that have a projector", "//space[equipment/item='Projector']/name");
        QUERIES.put("Members without a phone number", "//member[not(phone)]/fullName");
        QUERIES.put("Reservation ids of member M001", "//reservation[@member='M001']/@id");
        QUERIES.put("Space booked by reservation R0003", "//space[@id = //reservation[@id='R0003']/@space]/name");
        QUERIES.put("Number of confirmed reservations", "count(//reservation[status='CONFIRMED'])");
        QUERIES.put("Average hourly rate (TND)", "sum(//hourlyRate) div count(//hourlyRate)");
    }

    /** Throws SAXException with the line and reason if the document breaks the schema. */
    public static void validate(URL xml, URL xsd) throws Exception {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        sf.newSchema(xsd).newValidator().validate(new StreamSource(xml.openStream(), xml.toString()));
    }

    public static Document parse(URL xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // blocks XXE
        return f.newDocumentBuilder().parse(xml.openStream());
    }

    /** Returns the text of every matched node, or the single value for count()/sum() style queries. */
    public static List<String> query(Document doc, String expression) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        List<String> out = new ArrayList<>();
        try {
            NodeList nodes = (NodeList) xp.evaluate(expression, doc, XPathConstants.NODESET);
            for (int i = 0; i < nodes.getLength(); i++) out.add(nodes.item(i).getTextContent());
        } catch (javax.xml.xpath.XPathExpressionException notANodeSet) {
            out.add(xp.evaluate(expression, doc));
        }
        return out;
    }

    public static void main(String[] args) throws Exception {
        URL xml = XmlDemo.class.getResource("/coworking.xml");
        URL xsd = XmlDemo.class.getResource("/coworking.xsd");

        try {
            validate(xml, xsd);
            System.out.println("coworking.xml is VALID against coworking.xsd\n");
        } catch (SAXException e) {
            System.out.println("coworking.xml is INVALID: " + e.getMessage());
            return;
        }

        Document doc = parse(xml);
        for (var q : QUERIES.entrySet()) {
            System.out.println(q.getKey());
            System.out.println("  XPath : " + q.getValue());
            System.out.println("  Result: " + query(doc, q.getValue()) + "\n");
        }
    }
}
