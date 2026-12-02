package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OceneRepozitorij {
    private final Map<String, OcenaEntiteta> ocene = new ConcurrentHashMap<>();

    public OceneRepozitorij() {
        shraniCeNeObstaja(new OcenaEntiteta("n-6", 5, "Odlično, še topla.",
        OffsetDateTime.parse("2026-11-12T19:45:00Z")));
    }

    public boolean shraniCeNeObstaja(OcenaEntiteta ocena) {
        return ocene.putIfAbsent(ocena.getNarociloId(), ocena) == null;
    }
}