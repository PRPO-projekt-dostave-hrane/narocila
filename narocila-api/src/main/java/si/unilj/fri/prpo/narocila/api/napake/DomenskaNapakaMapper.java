package si.unilj.fri.prpo.narocila.api.napake;

import java.util.List;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import si.unilj.fri.prpo.narocila.api.model.NapakaVnosa;
import si.unilj.fri.prpo.narocila.api.model.Problem;
import si.unilj.fri.prpo.narocila.api.model.ValidacijskiProblem;
import si.unilj.fri.prpo.narocila.services.izjeme.DomenskaException;
import si.unilj.fri.prpo.narocila.services.izjeme.KonfliktException;
import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;
import si.unilj.fri.prpo.narocila.services.izjeme.NeveljavnaZahtevaException;
import si.unilj.fri.prpo.narocila.services.izjeme.NiNajdenoException;
import si.unilj.fri.prpo.narocila.services.izjeme.VnosException;

@Provider
public class DomenskaNapakaMapper implements ExceptionMapper<DomenskaException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(DomenskaException e) {
        String instance = uriInfo.getRequestUri().getPath();

        if (e instanceof VnosException v) {
            ValidacijskiProblem problem = new ValidacijskiProblem()
            .type(HttpNapakaMapper.OSNOVA + "vnos")
            .title("Neveljavni podatki")
            .status(422)
            .detail(v.getMessage())
            .instance(instance)
            .errors(List.of(new NapakaVnosa().pointer(v.pointer()).detail(v.getMessage())));

            return Response.status(422)
            .type("application/problem+json")
            .entity(problem)
            .build();
        }

        Response.Status statusInfo = switch (e) {
            case NiNajdenoException n -> Response.Status.NOT_FOUND;
            case NeveljavnaZahtevaException z -> Response.Status.BAD_REQUEST;
            case KonfliktException k -> Response.Status.CONFLICT;
            case NedosegljivaStoritevException n -> Response.Status.SERVICE_UNAVAILABLE;
            default -> Response.Status.INTERNAL_SERVER_ERROR;
        };
        int status = statusInfo.getStatusCode();

        String type = switch (e) {
            case KonfliktException k -> HttpNapakaMapper.OSNOVA + k.tip();
            case NedosegljivaStoritevException n -> HttpNapakaMapper.OSNOVA + n.tip();
            default -> HttpNapakaMapper.tip(status);
        };

        Problem problem = new Problem()
        .type(type)
        .title(HttpNapakaMapper.naslov(status, statusInfo))
        .status(status)
        .detail(e.getMessage())
        .instance(instance);

        return Response.status(status)
        .type("application/problem+json")
        .entity(problem)
        .build();
    }
}