package tn.fss.cowork.rest.resource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.cowork.rest.business.SpaceService;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.SpaceKind;

import java.net.URI;
import java.util.List;

/**
 * SERVICE LAYER (REST) - The URLs for spaces: http://localhost:8080/api/spaces
 * Same structure as MemberResource (see the comments there).
 */
@Path("spaces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpaceResource {

    private final SpaceService spaces = new SpaceService();

    /** GET /spaces  or  /spaces?kind=MEETING_ROOM&minCapacity=5 */
    @GET
    public List<Space> list(@QueryParam("kind") SpaceKind kind, @QueryParam("minCapacity") Integer minCapacity) {
        return spaces.list(kind, minCapacity);
    }

    /** GET /spaces/2 */
    @GET
    @Path("{id}")
    public Space get(@PathParam("id") long id) {
        return spaces.get(id);
    }

    /** POST /spaces + JSON  -> 201 Created */
    @POST
    public Response create(@NotNull @Valid Space space, @Context UriInfo uriInfo) {
        Space created = spaces.create(space);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id)).build();
        return Response.created(location).entity(created).build();
    }

    /** PUT /spaces/2 + JSON */
    @PUT
    @Path("{id}")
    public Space update(@PathParam("id") long id, @NotNull @Valid Space space) {
        return spaces.update(id, space);
    }

    /** DELETE /spaces/2  -> 204 */
    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        spaces.delete(id);
        return Response.noContent().build();
    }
}
