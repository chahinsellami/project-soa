package tn.fss.cowork.rest;

import jakarta.xml.ws.Endpoint;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tn.fss.cowork.soap.service.BillingSoapService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automatic end-to-end test (run with: mvnw test).
 * It starts the real SOAP service and the real REST server, uses H2 (an in-memory database) instead
 * of MySQL, and sends real HTTP requests, checking every status code.
 */
class RestApiTest {

    static Tomcat tomcat;
    static Endpoint soap;
    static final int PORT = 18080;
    static final HttpClient http = HttpClient.newHttpClient();

    @BeforeAll
    static void start() throws Exception {
        System.setProperty("jakarta.persistence.jdbc.url", "jdbc:h2:mem:cowork;MODE=MySQL;DB_CLOSE_DELAY=-1");
        System.setProperty("jakarta.persistence.jdbc.user", "sa");
        System.setProperty("hibernate.hbm2ddl.auto", "create-drop");   // H2 builds the tables from the entities
        System.setProperty("billing.url", "http://localhost:18081/billing");
        soap = Endpoint.publish("http://localhost:18081/billing", new BillingSoapService());
        tomcat = RestServer.start(PORT);
    }

    @AfterAll
    static void stop() throws Exception {
        tomcat.stop();
        soap.stop();
    }

    record Res(int status, String body) {
        long id() {
            Matcher m = Pattern.compile("\"id\":([0-9]+)").matcher(body);
            assertTrue(m.find(), body);
            return Long.parseLong(m.group(1));
        }
    }

    static Res call(String method, String path, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + PORT + "/api" + path))
                .header("Content-Type", "application/json")
                .method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json));
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return new Res(r.statusCode(), r.body());
    }

    @Test
    void fullCrudWithBusinessRulesAndSoapInvoice() throws Exception {
        // Create a space
        Res space = call("POST", "/spaces", "{\"name\":\"Room A\",\"kind\":\"MEETING_ROOM\",\"capacity\":6,\"hourlyRate\":20.000}");
        assertEquals(201, space.status(), space.body());
        long s = space.id();

        // Validation and consistency
        assertEquals(400, call("POST", "/spaces", "{\"name\":\"Big\",\"kind\":\"DESK\",\"capacity\":500,\"hourlyRate\":5}").status());
        assertEquals(400, call("POST", "/spaces", "{\"name\":\"Bad\",\"kind\":\"KITCHEN\",\"capacity\":5,\"hourlyRate\":5}").status());
        assertEquals(409, call("POST", "/spaces", "{\"name\":\"Room A\",\"kind\":\"DESK\",\"capacity\":1,\"hourlyRate\":5}").status(), "same name");
        assertEquals(404, call("GET", "/spaces/999", null).status());

        // Reservations: overlap and capacity rules
        String booking = "{\"memberName\":\"Ines Kammoun\",\"memberEmail\":\"ines@example.tn\",\"plan\":\"STUDENT\","
                + "\"spaceId\":" + s + ",\"start\":\"2026-12-20T09:00:00\",\"end\":\"2026-12-20T11:00:00\",\"attendees\":%d}";
        Res res = call("POST", "/reservations", booking.formatted(4));
        assertEquals(201, res.status(), res.body());
        long r = res.id();
        assertEquals(409, call("POST", "/reservations", booking.formatted(2)).status(), "overlap");
        assertEquals(400, call("POST", "/reservations", booking.formatted(50)).status(), "over capacity");
        assertEquals(400, call("POST", "/reservations", booking.replace("ines@example.tn", "not-an-email").formatted(1)).status());

        // Read / Update
        assertEquals(200, call("GET", "/reservations", null).status());
        Res renamed = call("PUT", "/spaces/" + s, "{\"name\":\"Room Olive\",\"kind\":\"MEETING_ROOM\",\"capacity\":6,\"hourlyRate\":25.000}");
        assertEquals(200, renamed.status());
        assertTrue(renamed.body().contains("Room Olive"));

        // SOAP composition: invoice through the billing service, only once
        Res invoice = call("POST", "/reservations/" + r + "/invoice", null);
        assertEquals(201, invoice.status(), invoice.body());
        assertTrue(invoice.body().contains("\"total\":41.650"), invoice.body()); // 2h x 25 = 50, -30% = 35, +19% VAT
        assertEquals(409, call("POST", "/reservations/" + r + "/invoice", null).status());

        // Delete: a space with reservations cannot be removed
        assertEquals(409, call("DELETE", "/spaces/" + s, null).status());
        assertEquals(204, call("DELETE", "/reservations/" + r, null).status());
        assertEquals(404, call("GET", "/reservations/" + r, null).status());
        assertEquals(204, call("DELETE", "/spaces/" + s, null).status());
    }
}
