package tn.fss.cowork.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Part A1 of the project: XML, XSD and XPath, using only JAXP (built into Java).
 *
 * What this program does, in order:
 *   1. checks that coworking.xml respects the rules written in coworking.xsd (validation)
 *   2. loads coworking.xml into memory as a tree (DOM)
 *   3. runs XPath queries on that tree and prints the answers
 *
 * Run it with:  mvnw -pl xml exec:java
 */
public class XmlDemo {

    /**
     * STEP 1 - Validation.
     * Reads the XSD, then checks the XML against it.
     * If the XML breaks a rule (wrong value, missing element, bad reference...),
     * validate() throws an exception that says which line and which rule.
     */
    public static void validate(URL xmlFile, URL xsdFile) throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Validator validator = factory.newSchema(xsdFile).newValidator();
        validator.validate(new StreamSource(xmlFile.openStream()));
    }

    /**
     * STEP 2 - Parsing.
     * Turns the XML file into a Document (a tree of elements) that XPath can search.
     */
    public static Document parse(URL xmlFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // Security: refuse DOCTYPE declarations, which blocks "XXE" attacks (external entities)
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return factory.newDocumentBuilder().parse(xmlFile.openStream());
    }

    /**
     * STEP 3a - An XPath query that selects elements or attributes.
     * Example: //space[kind='MEETING_ROOM']/name  ->  ["Meeting Room Olive"]
     * Returns the text of every element found.
     */
    public static List<String> selectNodes(Document doc, String xpathExpression) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        NodeList nodes = (NodeList) xpath.evaluate(xpathExpression, doc, XPathConstants.NODESET);

        List<String> results = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            results.add(nodes.item(i).getTextContent());
        }
        return results;
    }

    /**
     * STEP 3b - An XPath query that computes ONE value (count, sum, average...).
     * Example: count(//reservation[status='CONFIRMED'])  ->  "2"
     */
    public static String computeValue(Document doc, String xpathExpression) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        return xpath.evaluate(xpathExpression, doc);
    }

    public static void main(String[] args) throws Exception {
        // The two files are in src/main/resources, so we load them from the classpath
        URL xml = XmlDemo.class.getResource("/coworking.xml");
        URL xsd = XmlDemo.class.getResource("/coworking.xsd");

        // 1. Validation
        try {
            validate(xml, xsd);
            System.out.println("coworking.xml is VALID against coworking.xsd");
        } catch (Exception e) {
            System.out.println("coworking.xml is INVALID: " + e.getMessage());
            return;
        }

        // 2. Load the document
        Document doc = parse(xml);

        // 3. Queries that return a list of elements
        System.out.println();
        show("Names of all meeting rooms", "//space[kind='MEETING_ROOM']/name", selectNodes(doc, "//space[kind='MEETING_ROOM']/name"));
        show("Spaces for 5 people or more", "//space[capacity >= 5]/name", selectNodes(doc, "//space[capacity >= 5]/name"));
        show("Spaces that have a projector", "//space[equipment/item='Projector']/name", selectNodes(doc, "//space[equipment/item='Projector']/name"));
        show("Members without a phone number", "//member[not(phone)]/fullName", selectNodes(doc, "//member[not(phone)]/fullName"));
        show("Reservation ids of member M001", "//reservation[@member='M001']/@id", selectNodes(doc, "//reservation[@member='M001']/@id"));
        // A "join": find the space whose id is the one written in reservation R0003
        show("Space booked by reservation R0003", "//space[@id = //reservation[@id='R0003']/@space]/name",
                selectNodes(doc, "//space[@id = //reservation[@id='R0003']/@space]/name"));

        // 3. Queries that compute one value
        show("Number of confirmed reservations", "count(//reservation[status='CONFIRMED'])",
                List.of(computeValue(doc, "count(//reservation[status='CONFIRMED'])")));
        show("Average hourly rate (TND)", "sum(//hourlyRate) div count(//hourlyRate)",
                List.of(computeValue(doc, "sum(//hourlyRate) div count(//hourlyRate)")));
    }

    /** Prints one query and its result. */
    private static void show(String question, String xpathExpression, List<String> result) {
        System.out.println(question);
        System.out.println("  XPath : " + xpathExpression);
        System.out.println("  Result: " + result);
        System.out.println();
    }
}
