package tn.fss.cowork.soap;

import jakarta.xml.ws.Endpoint;
import tn.fss.cowork.soap.service.BillingService;

import java.util.concurrent.Executors;

/**
 * Publishes the SOAP service. Run: mvn -pl soap-service exec:java
 * Contract: http://localhost:8081/billing?wsdl  (schema: ?xsd=1)
 */
public class BillingPublisher {
    public static final String URL = "http://localhost:8081/billing";

    public static void main(String[] args) {
        Endpoint endpoint = Endpoint.create(new BillingService());
        // HTTP threads must see the app's class loader, or JAXB is not found when run through mvn exec:java
        ClassLoader appLoader = BillingPublisher.class.getClassLoader();
        endpoint.setExecutor(Executors.newCachedThreadPool(task -> {
            Thread t = new Thread(task);
            t.setContextClassLoader(appLoader);
            return t;
        }));
        endpoint.publish(URL);
        System.out.println("Billing SOAP service published at " + URL);
        System.out.println("WSDL: " + URL + "?wsdl   XSD: " + URL + "?xsd=1");
        System.out.println("Press Ctrl+C to stop.");
    }
}
