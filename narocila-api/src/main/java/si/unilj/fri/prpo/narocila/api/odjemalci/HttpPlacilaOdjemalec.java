package si.unilj.fri.prpo.narocila.api.odjemalci;

import java.util.UUID;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;

import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;
import si.unilj.fri.prpo.narocila.services.odjemalci.PlacilaOdjemalec;

@ApplicationScoped
public class HttpPlacilaOdjemalec implements PlacilaOdjemalec {
    private final PlacilaApi placila;

    @Inject
    HttpPlacilaOdjemalec(@RestClient PlacilaApi placila) {
        this.placila = placila;
    }

    @Override
    public String placaj(UUID placilniKljuc, String narociloId, String znesek, String valuta) {
        try {
            return placila.izvedi(placilniKljuc, new NovoPlaciloDto(narociloId, new CenaDto(znesek, valuta))).transakcijaId();
        } catch (WebApplicationException | ProcessingException e) {
            throw new NedosegljivaStoritevException("placila-nedosegljiva", "Plačila trenutno niso dosegljiva.");
        }
    }
}
