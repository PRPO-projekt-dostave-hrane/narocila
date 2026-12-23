package si.unilj.fri.prpo.narocila.services.odjemalci;

import java.util.UUID;

public interface PlacilaOdjemalec {
    String placaj(UUID placilniKljuc, String narociloId, String znesek, String valuta);
}
