package si.unilj.fri.prpo.narocila.api.odjemalci;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@RegisterRestClient(configKey = "katalog")
@Path("/v1/restavracije")
public interface KatalogApi {

    @GET
    @Path("/{restavracijaId}")
    void restavracija(@PathParam("restavracijaId") String restavracijaId);

    @GET
    @Path("/{restavracijaId}/jedi/{jedId}")
    JedDto jed(@PathParam("restavracijaId") String restavracijaId, @PathParam("jedId") String jedId);
}
