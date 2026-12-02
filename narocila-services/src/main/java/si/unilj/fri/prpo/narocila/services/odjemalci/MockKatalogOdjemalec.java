package si.unilj.fri.prpo.narocila.services.odjemalci;

import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MockKatalogOdjemalec implements KatalogOdjemalec {

    private final Map<String, Map<String, JedIzKataloga>> meniji = Map.of(
            "r-1", Map.of(
                "j-1", new JedIzKataloga("Margherita", "9.50", "EUR", true),
                "j-2", new JedIzKataloga("Tiramisu", "5.00", "EUR", true),
                "j-3", new JedIzKataloga("Calzone", "11.00", "EUR", false)),
            "r-2", Map.of(),
            "r-3", Map.of());

    @Override
    public boolean restavracijaObstaja(String restavracijaId) {
        return meniji.containsKey(restavracijaId);
    }

    @Override
    public Optional<JedIzKataloga> najdiJed(String restavracijaId, String jedId) {
        return Optional.ofNullable(meniji.getOrDefault(restavracijaId, Map.of()).get(jedId));
    }
}