package si.unilj.fri.prpo.narocila.services;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import si.unilj.fri.prpo.narocila.persistence.NarocilaRepozitorij;
import si.unilj.fri.prpo.narocila.persistence.NarociloEntiteta;
import si.unilj.fri.prpo.narocila.persistence.OcenaEntiteta;
import si.unilj.fri.prpo.narocila.persistence.OceneRepozitorij;
import si.unilj.fri.prpo.narocila.services.izjeme.KonfliktException;
import si.unilj.fri.prpo.narocila.services.izjeme.NiNajdenoException;

@ApplicationScoped
public class OceneStoritev {
    private final NarocilaRepozitorij narocila;
    private final OceneRepozitorij ocene;

    @Inject
    OceneStoritev(NarocilaRepozitorij narocila, OceneRepozitorij ocene) {
        this.narocila = narocila;
        this.ocene = ocene;
    }

    @Transactional
    public Ocena oceni(String narociloId, int ocena, String komentar) {
        NarociloEntiteta narocilo = narocila.najdi(narociloId).orElseThrow(() -> new NiNajdenoException("Naročilo ni bilo najdeno."));

        StatusNarocila status = StatusNarocila.valueOf(narocilo.getStatus());
        if (status != StatusNarocila.DOSTAVLJENO) {
            throw new KonfliktException("ni-dostavljeno", "Naročila " + narociloId + " s statusom " + status + " ni mogoče oceniti.");
        }

        OcenaEntiteta nova = new OcenaEntiteta(narociloId, ocena, komentar, OffsetDateTime.now(ZoneOffset.UTC));
        if (!ocene.shraniCeNeObstaja(nova)) {
            throw new KonfliktException("ze-ocenjeno", "Naročilo " + narociloId + " je že ocenjeno.");
        }
        return Ocena.vDomeno(nova);
    }
}