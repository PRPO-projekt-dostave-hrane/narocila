package si.unilj.fri.prpo.narocila.services.odjemalci;

import java.util.Optional;

public interface KatalogOdjemalec {
    boolean restavracijaObstaja(String restavracijaId);

    Optional<JedIzKataloga> najdiJed(String restavracijaId, String jedId);
}