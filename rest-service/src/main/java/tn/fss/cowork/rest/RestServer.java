package tn.fss.cowork.rest;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.glassfish.jersey.servlet.ServletContainer;
import tn.fss.cowork.rest.business.Database;

import java.nio.file.Files;

/**
 * Starts the REST service: a Tomcat 10 server started from our own code ("embedded"),
 * so there is no WAR file to deploy. Jersey answers every URL that starts with /api/.
 *
 * Run it with:  mvnw -pl rest-service exec:java
 * Then open:    http://localhost:8080/api/spaces
 */
public class RestServer {

    /** Starts Tomcat on the given port (also used by the tests). */
    public static Tomcat start(int port) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());   // Tomcat's working folder
        tomcat.getConnector();                                                // creates the HTTP connector

        Context context = tomcat.addContext("", null);
        // The Jersey servlet receives the HTTP requests and calls our resources
        Tomcat.addServlet(context, "jersey", new ServletContainer(new RestApplication()));
        context.addServletMappingDecoded("/api/*", "jersey");

        tomcat.start();
        return tomcat;
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.getInteger("port", 8080);
        Database.factory();   // connect to MySQL now, so we see at once if it is not running
        Tomcat tomcat = start(port);
        System.out.println("REST service running at http://localhost:" + port + "/api  (try /api/spaces)");
        tomcat.getServer().await();   // keep running until stopped
    }
}
