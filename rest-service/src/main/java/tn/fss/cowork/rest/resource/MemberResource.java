package tn.fss.cowork.rest.resource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.cowork.rest.business.MemberService;
import tn.fss.cowork.rest.business.ReservationService;
import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Plan;
import tn.fss.cowork.rest.model.Reservation;

import java.net.URI;
import java.util.List;

/**
 * SERVICE LAYER (REST) - The URLs for members: http://localhost:8080/api/members
 *
 * JAX-RS annotations:
 *   @Path("members")         : the URL of this resource
 *   @GET @POST @PUT @DELETE  : which HTTP verb calls which method
 *   @Path("{id}")            : a part of the URL that changes, read with @PathParam("id")
 *   @QueryParam("plan")      : an optional filter after "?" in the URL, e.g. /members?plan=STUDENT
 *   @Produces / @Consumes    : we send and receive JSON
 *   @Valid                   : checks the Bean Validation annotations of Member (400 if wrong)
 *
 * The resource only receives the request and answers; the rules are in MemberService.
 */
@Path("members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberResource {

    private final MemberService members = new MemberService();
    private final ReservationService reservations = new ReservationService();

    /** GET /members  or  GET /members?plan=STUDENT  -> 200 + list */
    @GET
    public List<Member> list(@QueryParam("plan") Plan plan) {
        return members.list(plan);
    }

    /** GET /members/3  -> 200 + the member, or 404 */
    @GET
    @Path("{id}")
    public Member get(@PathParam("id") long id) {
        return members.get(id);
    }

    /** GET /members/3/reservations  -> the reservations of member 3 */
    @GET
    @Path("{id}/reservations")
    public List<Reservation> reservationsOf(@PathParam("id") long id) {
        members.get(id);   // throws 404 if the member does not exist
        return reservations.list(id, null);
    }

    /** POST /members + JSON  -> 201 Created, with a Location header pointing to the new member */
    @POST
    public Response create(@NotNull @Valid Member member, @Context UriInfo uriInfo) {
        Member created = members.create(member);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id)).build();
        return Response.created(location).entity(created).build();
    }

    /** PUT /members/3 + JSON  -> 200 + the updated member */
    @PUT
    @Path("{id}")
    public Member update(@PathParam("id") long id, @NotNull @Valid Member member) {
        return members.update(id, member);
    }

    /** DELETE /members/3  -> 204 No Content */
    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        members.delete(id);
        return Response.noContent().build();
    }
}
