package si.unilj.fri.prpo.narocila.api.vir;

import java.net.URI;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import si.unilj.fri.prpo.narocila.api.OceneApi;
import si.unilj.fri.prpo.narocila.api.model.NovaOcena;
import si.unilj.fri.prpo.narocila.services.Ocena;
import si.unilj.fri.prpo.narocila.services.OceneStoritev;

@ApplicationScoped
public class OceneVir implements OceneApi {
    private final OceneStoritev storitev;

    @Inject
    OceneVir(OceneStoritev storitev) {
        this.storitev = storitev;
    }

    @Override
    public Response oceniNarocilo(String narociloId, NovaOcena novaOcena) {
        Ocena ocena = storitev.oceni(narociloId, novaOcena.getOcena(), novaOcena.getKomentar());
        URI lokacija = URI.create("/v1/narocila/" + narociloId + "/ocena");
        return Response.created(lokacija).entity(vDto(ocena)).build();
    }

    private static si.unilj.fri.prpo.narocila.api.model.Ocena vDto(Ocena o) {
        return new si.unilj.fri.prpo.narocila.api.model.Ocena()
        .narociloId(o.narociloId())
        .ocena(o.ocena())
        .komentar(o.komentar())
        .ustvarjeno(o.ustvarjeno());
    }
}