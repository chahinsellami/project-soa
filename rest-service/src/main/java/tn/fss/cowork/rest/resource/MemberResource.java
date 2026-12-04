package tn.fss.cowork.rest.resource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import tn.fss.cowork.rest.business.MemberService;
import tn.fss.cowork.rest.business.ReservationService;
import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Plan;
import tn.fss.cowork.rest.model.Reservation;

import java.util.List;

@Path("members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberResource {

    private final MemberService members = new MemberService();
    private final ReservationService reservations = new ReservationService();

    @GET
    public List<Member> list(@QueryParam("plan") Plan plan) {
        return members.list(plan);
    }

    @GET
    @Path("{id}")
    public Member get(@PathParam("id") long id) {
        return members.get(id);
    }

    @GET
    @Path("{id}/reservations")
    public List<Reservation> reservationsOf(@PathParam("id") long id) {
        members.get(id); // 404 if the member does not exist
        return reservations.list(id, null);
    }

    @POST
    public Response create(@NotNull @Valid Member m, @Context UriInfo uri) {
        Member created = members.create(m);
        return Response.created(uri.getAbsolutePathBuilder().path(String.valueOf(created.id)).build()).entity(created).build();
    }

    @PUT
    @Path("{id}")
    public Member update(@PathParam("id") long id, @NotNull @Valid Member m) {
        return members.update(id, m);
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        members.delete(id);
        return Response.noContent().build();
    }
}
