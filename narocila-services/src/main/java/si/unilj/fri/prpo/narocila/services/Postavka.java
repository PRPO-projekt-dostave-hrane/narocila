package si.unilj.fri.prpo.narocila.services;

import si.unilj.fri.prpo.narocila.persistence.PostavkaEntiteta;

public record Postavka(String jedId, String ime, String znesek, String valuta, int kolicina) {

    static Postavka vDomeno(PostavkaEntiteta e) {
        return new Postavka(e.getJedId(), e.getIme(), e.getZnesek().toPlainString(), e.getValuta(), e.getKolicina());
    }
}