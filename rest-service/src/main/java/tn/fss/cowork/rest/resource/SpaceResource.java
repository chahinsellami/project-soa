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

import java.util.List;

@Path("spaces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpaceResource {

    private final SpaceService spaces = new SpaceService();

    @GET
    public List<Space> list(@QueryParam("kind") SpaceKind kind, @QueryParam("minCapacity") Integer minCapacity) {
        return spaces.list(kind, minCapacity);
    }

    @GET
    @Path("{id}")
    public Space get(@PathParam("id") long id) {
        return spaces.get(id);
    }

    @POST
    public Response create(@NotNull @Valid Space s, @Context UriInfo uri) {
        Space created = spaces.create(s);
        return Response.created(uri.getAbsolutePathBuilder().path(String.valueOf(created.id)).build()).entity(created).build();
    }

    @PUT
    @Path("{id}")
    public Space update(@PathParam("id") long id, @NotNull @Valid Space s) {
        return spaces.update(id, s);
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") long id) {
        spaces.delete(id);
        return Response.noContent().build();
    }
}
