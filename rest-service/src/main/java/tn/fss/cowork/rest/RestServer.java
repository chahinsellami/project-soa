package tn.fss.cowork.rest;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.glassfish.jersey.servlet.ServletContainer;
import tn.fss.cowork.rest.business.Database;

import java.nio.file.Files;

/**
 * Starts an embedded Tomcat 10 with the Jersey servlet on /api/*.
 * Run: mvn -pl rest-service exec:java   (port: -Dport=8080)
 */
public class RestServer {

    public static Tomcat start(int port) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.getConnector(); // creates the HTTP connector
        Context ctx = tomcat.addContext("", null);
        Tomcat.addServlet(ctx, "jersey", new ServletContainer(new RestApplication()));
        ctx.addServletMappingDecoded("/api/*", "jersey");
        tomcat.start();
        return tomcat;
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.getInteger("port", 8080);
        Database.emf(); // fail fast if MySQL is not reachable
        Tomcat tomcat = start(port);
        System.out.println("REST service running at http://localhost:" + port + "/api  (try /api/spaces)");
        tomcat.getServer().await();
    }
}
