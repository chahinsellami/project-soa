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

import java.util.List;

@Path("reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    private final ReservationService reservations = new ReservationService();

    @GET
    public List<Reservation> list(@QueryParam("memberId") Long memberId, @QueryParam("spaceId") Long spaceId) {
        return reservations.list(memberId, spaceId);
    }

    @GET
    @Path("{id}")
    public Reservation get(@PathParam("id") long id) {
        return reservations.get(id);
    }

    @POST
    public Response create(@NotNull @Valid ReservationInput in, @Context UriInfo uri) {
        Reservation created = reservations.create(in);
        return Response.created(uri.getAbsolutePathBuilder().path(String.valueOf(created.id)).build()).entity(created).build();
    }

    @PUT
    @Path("{id}")
    public Reservation update(@PathParam("id") long id, @NotNull @Valid ReservationInput in) {
        return reservations.update(id, in);
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        reservations.delete(id);
        return Response.noContent().build();
    }

    /** Creates the invoice of this reservation by calling the SOAP billing service. */
    @POST
    @Path("{id}/invoice")
    public Response invoice(@PathParam("id") long id) {
        return Response.status(Response.Status.CREATED).entity(reservations.invoice(id)).build();
    }
}
