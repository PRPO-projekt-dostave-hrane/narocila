package si.unilj.fri.prpo.narocila.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import si.unilj.fri.prpo.narocila.persistence.NarociloEntiteta;

public record Narocilo(String id, String restavracijaId, StatusNarocila status, List<Postavka> postavke, 
    String skupaj, String naslovDostave, OffsetDateTime ustvarjeno, String transakcijaId) {

    static Narocilo vDomeno(NarociloEntiteta e) {
        List<Postavka> postavke = e.getPostavke().stream()
        .map(Postavka::vDomeno)
        .toList();

        return new Narocilo(
            e.getId(), 
            e.getRestavracijaId(), 
            StatusNarocila.valueOf(e.getStatus()),
            postavke, 
            skupaj(postavke), 
            e.getNaslovDostave(), 
            e.getUstvarjeno(), 
            e.getTransakcijaId()
        );
    }

    private static String skupaj(List<Postavka> postavke) {
        BigDecimal vsota = postavke.stream()
        .map(p -> new BigDecimal(p.znesek()).multiply(BigDecimal.valueOf(p.kolicina())))
        .reduce(BigDecimal.ZERO, BigDecimal::add);
        return vsota.setScale(2).toPlainString();
    }
}