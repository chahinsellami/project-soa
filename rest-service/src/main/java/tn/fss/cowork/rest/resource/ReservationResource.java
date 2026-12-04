package tn.fss.cowork.rest.resource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.cowork.rest.business.ReservationService;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.rest.model.ReservationInput;
import tn.fss.cowork.soapclient.generated.Invoice;

import java.net.URI;
import java.util.List;

/**
 * SERVICE LAYER (REST) - The URLs for reservations: http://localhost:8080/api/reservations
 * Same structure as MemberResource (see the comments there), plus one extra URL to create the invoice.
 */
@Path("reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    private final ReservationService reservations = new ReservationService();

    /** GET /reservations  or  /reservations?memberId=1&spaceId=2 */
    @GET
    public List<Reservation> list(@QueryParam("memberId") Long memberId, @QueryParam("spaceId") Long spaceId) {
        return reservations.list(memberId, spaceId);
    }

    /** GET /reservations/5 */
    @GET
    @Path("{id}")
    public Reservation get(@PathParam("id") long id) {
        return reservations.get(id);
    }

    /** POST /reservations + JSON  -> 201 Created (or 400 / 409 if a rule is broken) */
    @POST
    public Response create(@NotNull @Valid ReservationInput input, @Context UriInfo uriInfo) {
        Reservation created = reservations.create(input);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id)).build();
        return Response.created(location).entity(created).build();
    }

    /** PUT /reservations/5 + JSON  (also used to cancel: "status":"CANCELLED") */
    @PUT
    @Path("{id}")
    public Reservation update(@PathParam("id") long id, @NotNull @Valid ReservationInput input) {
        return reservations.update(id, input);
    }

    /** DELETE /reservations/5  -> 204 */
    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        reservations.delete(id);
        return Response.noContent().build();
    }

    /** POST /reservations/5/invoice  -> 201 + the invoice made by the SOAP billing service */
    @POST
    @Path("{id}/invoice")
    public Response createInvoice(@PathParam("id") long id) {
        Invoice invoice = reservations.createInvoice(id);
        return Response.status(Response.Status.CREATED).entity(invoice).build();
    }
}
