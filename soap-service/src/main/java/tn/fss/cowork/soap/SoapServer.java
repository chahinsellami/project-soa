package tn.fss.cowork.soap;

import jakarta.xml.ws.Endpoint;
import tn.fss.cowork.soap.service.BillingSoapService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * PUBLISHING the SOAP service (step 2 of the web service lifecycle).
 * Endpoint starts a small HTTP server and puts BillingSoapService on it.
 *
 * Run it with:  mvnw -pl soap-service exec:java
 * Then open:    http://localhost:8081/billing?wsdl   (the contract)
 *               http://localhost:8081/billing?xsd=1  (the XML schema of the messages)
 */
public class SoapServer {
    public static final String URL = "http://localhost:8081/billing";

    public static void main(String[] args) {
        Endpoint endpoint = Endpoint.create(new BillingSoapService());

        // Technical detail: when started with "mvnw exec:java", the HTTP threads cannot find
        // the JAXB library by themselves. We give each thread our class loader so they can.
        ClassLoader appLoader = SoapServer.class.getClassLoader();
        ExecutorService threads = Executors.newCachedThreadPool(task -> {
            Thread thread = new Thread(task);
            thread.setContextClassLoader(appLoader);
            return thread;
        });
        endpoint.setExecutor(threads);

        endpoint.publish(URL);
        System.out.println("Billing SOAP service published at " + URL);
        System.out.println("WSDL: " + URL + "?wsdl   XSD: " + URL + "?xsd=1");
        System.out.println("Press Ctrl+C to stop.");
    }
}
