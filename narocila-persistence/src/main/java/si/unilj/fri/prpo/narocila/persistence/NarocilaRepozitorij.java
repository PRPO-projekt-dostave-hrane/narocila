package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class NarocilaRepozitorij {
    private final Map<String, NarociloEntiteta> narocila = new ConcurrentHashMap<>();

    public NarocilaRepozitorij() {
        dodaj("n-1", "CAKA_NA_SPREJEM", null, "2026-11-14T18:00:00Z", margherita(2));
        dodaj("n-2", "SPREJETO", null, "2026-11-14T18:10:00Z", margherita(1), tiramisu(1));
        dodaj("n-3", "PLACANO", "tx-0003", "2026-11-14T18:20:00Z", tiramisu(2));
        dodaj("n-4", "V_DOSTAVI", "tx-0004", "2026-11-14T18:30:00Z", margherita(3));
        dodaj("n-5", "DOSTAVLJENO", "tx-0005", "2026-11-13T19:00:00Z", margherita(1));
        dodaj("n-6", "DOSTAVLJENO", "tx-0006", "2026-11-12T19:00:00Z", margherita(2), tiramisu(1));
        dodaj("n-7", "PREKLICANO", null, "2026-11-11T12:00:00Z", tiramisu(1));
        dodaj("n-8", "ZAVRNJENO", null, "2026-11-11T13:00:00Z", margherita(1));
    }

    private void dodaj(String id, String status, String transakcijaId, String ustvarjeno,
        PostavkaEntiteta... postavke) {
        shrani(new NarociloEntiteta(id, "r-1", status, new ArrayList<>(List.of(postavke)), 
        "Večna pot 113, Ljubljana", OffsetDateTime.parse(ustvarjeno), transakcijaId, null));
    }

    private static PostavkaEntiteta margherita(int kolicina) {
        return new PostavkaEntiteta("j-1", "Margherita", "9.50", "EUR", kolicina);
    }

    private static PostavkaEntiteta tiramisu(int kolicina) {
        return new PostavkaEntiteta("j-2", "Tiramisu", "5.00", "EUR", kolicina);
    }

    public Optional<NarociloEntiteta> najdi(String id) {
        return Optional.ofNullable(narocila.get(id));
    }

    public List<NarociloEntiteta> poisci(String status, String restavracijaId, int limit, int offset) {
        return narocila.values().stream()
        .filter(n -> status == null || n.getStatus().equals(status))
        .filter(n -> restavracijaId == null || n.getRestavracijaId().equals(restavracijaId))
        .sorted(Comparator.comparing(NarociloEntiteta::getId))
        .skip(offset)
        .limit(limit)
        .toList();
    }

    public Optional<NarociloEntiteta> najdiPoPlacilnemKljucu(UUID placilniKljuc) {
        return narocila.values().stream()
        .filter(n -> placilniKljuc.equals(n.getPlacilniKljuc()))
        .findFirst();
    }

    public void shrani(NarociloEntiteta narocilo) {
        narocila.put(narocilo.getId(), narocilo);
    }
}
