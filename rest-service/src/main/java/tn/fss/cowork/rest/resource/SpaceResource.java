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

import java.net.URI;
import java.util.List;

/**
 * SERVICE LAYER (REST) - The URLs for spaces: http://localhost:8080/api/spaces
 *
 * JAX-RS annotations:
 *   @Path("spaces")          : the URL of this resource
 *   @GET @POST @PUT @DELETE  : which HTTP verb calls which method
 *   @Path("{id}")            : a part of the URL that changes, read with @PathParam("id")
 *   @Produces / @Consumes    : we send and receive JSON
 *   @Valid                   : checks the Bean Validation annotations of Space (400 if wrong)
 *
 * The resource only receives the request and answers; the work is done in SpaceService.
 */
@Path("spaces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpaceResource {

    private final SpaceService spaces = new SpaceService();

    /** GET /spaces  -> 200 + list */
    @GET
    public List<Space> list() {
        return spaces.list();
    }

    /** GET /spaces/2 */
    @GET
    @Path("{id}")
    public Space get(@PathParam("id") long id) {
        return spaces.get(id);
    }

    /** POST /spaces + JSON  -> 201 Created + the "Location" header (URL of the new space) */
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
