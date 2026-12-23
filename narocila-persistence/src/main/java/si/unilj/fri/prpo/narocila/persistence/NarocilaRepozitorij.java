package si.unilj.fri.prpo.narocila.persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class NarocilaRepozitorij implements PanacheRepositoryBase<NarociloEntiteta, String> {

    public Optional<NarociloEntiteta> najdi(String id) {
        return findByIdOptional(id);
    }

    public List<NarociloEntiteta> poisci(String status, String restavracijaId, int limit, int offset) {
        // Oba filtra sta neobvezna, zato pogoj sestavimo le iz podanih.
        List<String> pogoji = new ArrayList<>();
        Map<String, Object> parametri = new HashMap<>();
        if (status != null) {
            pogoji.add("status = :status");
            parametri.put("status", status);
        }
        if (restavracijaId != null) {
            pogoji.add("restavracijaId = :restavracijaId");
            parametri.put("restavracijaId", restavracijaId);
        }

        PanacheQuery<NarociloEntiteta> poizvedba = pogoji.isEmpty()
                ? findAll(Sort.by("id"))
                : find(String.join(" and ", pogoji), Sort.by("id"), parametri);
        int zadnji = (int) Math.min((long) offset + limit - 1, Integer.MAX_VALUE);
        return poizvedba.range(offset, zadnji).list();
    }

    public Optional<NarociloEntiteta> najdiPoPlacilnemKljucu(UUID placilniKljuc) {
        return find("placilniKljuc", placilniKljuc).firstResultOptional();
    }

    public void shrani(NarociloEntiteta narocilo) {
        persist(narocilo);
    }
}
