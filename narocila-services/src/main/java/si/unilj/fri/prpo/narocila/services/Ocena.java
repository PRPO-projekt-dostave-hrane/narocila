package si.unilj.fri.prpo.narocila.services;

import java.time.OffsetDateTime;

import si.unilj.fri.prpo.narocila.persistence.OcenaEntiteta;

public record Ocena(String narociloId, int ocena, String komentar, OffsetDateTime ustvarjeno) {

    static Ocena vDomeno(OcenaEntiteta e) {
        return new Ocena(e.getNarociloId(), e.getOcena(), e.getKomentar(), e.getUstvarjeno());
    }
}