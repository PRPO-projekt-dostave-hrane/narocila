package si.unilj.fri.prpo.narocila.api.odjemalci;

import java.util.UUID;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

@RegisterRestClient(configKey = "placila")
@Path("/v1/placila")
public interface PlacilaApi {

    @POST
    PlaciloDto izvedi(@HeaderParam("Idempotency-Key") UUID placilniKljuc, NovoPlaciloDto placilo);
}
