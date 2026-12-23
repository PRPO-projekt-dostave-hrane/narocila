package si.unilj.fri.prpo.narocila.api.odjemalci;

import java.util.Optional;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;

import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;
import si.unilj.fri.prpo.narocila.services.odjemalci.JedIzKataloga;
import si.unilj.fri.prpo.narocila.services.odjemalci.KatalogOdjemalec;

@ApplicationScoped
public class HttpKatalogOdjemalec implements KatalogOdjemalec {
    private final KatalogApi katalog;

    @Inject
    HttpKatalogOdjemalec(@RestClient KatalogApi katalog) {
        this.katalog = katalog;
    }

    @Override
    public boolean restavracijaObstaja(String restavracijaId) {
        try {
            katalog.restavracija(restavracijaId);
            return true;
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == 404) {
                return false;
            }
            throw nedosegljiv();
        } catch (ProcessingException e) {
            throw nedosegljiv();
        }
    }

    @Override
    public Optional<JedIzKataloga> najdiJed(String restavracijaId, String jedId) {
        try {
            JedDto jed = katalog.jed(restavracijaId, jedId);
            return Optional.of(new JedIzKataloga(jed.ime(), jed.cena().znesek(), jed.cena().valuta(), jed.razpolozljiva()));
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == 404) {
                return Optional.empty();
            }
            throw nedosegljiv();
        } catch (ProcessingException e) {
            throw nedosegljiv();
        }
    }

    private static NedosegljivaStoritevException nedosegljiv() {
        return new NedosegljivaStoritevException("katalog-nedosegljiv", "Katalog trenutno ni dosegljiv.");
    }
}
