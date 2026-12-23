package si.unilj.fri.prpo.narocila.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;

import si.unilj.fri.prpo.narocila.persistence.NarocilaRepozitorij;
import si.unilj.fri.prpo.narocila.persistence.NarociloEntiteta;
import si.unilj.fri.prpo.narocila.persistence.PostavkaEntiteta;
import si.unilj.fri.prpo.narocila.services.izjeme.KonfliktException;
import si.unilj.fri.prpo.narocila.services.izjeme.NeveljavnaZahtevaException;
import si.unilj.fri.prpo.narocila.services.izjeme.NiNajdenoException;
import si.unilj.fri.prpo.narocila.services.izjeme.VnosException;
import si.unilj.fri.prpo.narocila.services.odjemalci.JedIzKataloga;
import si.unilj.fri.prpo.narocila.services.odjemalci.KatalogOdjemalec;
import si.unilj.fri.prpo.narocila.services.odjemalci.PlacilaOdjemalec;

@ApplicationScoped
public class NarocilaStoritev {
    private final NarocilaRepozitorij repozitorij;
    private final KatalogOdjemalec katalog;
    private final PlacilaOdjemalec placila;

    @Inject
    NarocilaStoritev(NarocilaRepozitorij repozitorij, KatalogOdjemalec katalog, PlacilaOdjemalec placila) {
        this.repozitorij = repozitorij;
        this.katalog = katalog;
        this.placila = placila;
    }

    @Transactional
    public Narocilo ustvari(String restavracijaId, String naslovDostave, List<NovaPostavka> nove) {
        if (!katalog.restavracijaObstaja(restavracijaId)) {
            throw new VnosException("#/restavracijaId", "Restavracija " + restavracijaId + " ne obstaja.");
        }

        List<PostavkaEntiteta> postavke = new ArrayList<>();
        for (int i = 0; i < nove.size(); i++) {
            NovaPostavka nova = nove.get(i);
            JedIzKataloga jed = katalog.najdiJed(restavracijaId, nova.jedId()).orElseThrow(vnosJedi(i, nova.jedId()));
            if (!jed.razpolozljiva()) {
                throw new KonfliktException("jed-ni-na-voljo", "Jed " + nova.jedId() + " ni na voljo.");
            }
            postavke.add(new PostavkaEntiteta(nova.jedId(), jed.ime(), new BigDecimal(jed.znesek()), jed.valuta(), nova.kolicina()));
        }

        NarociloEntiteta narocilo = new NarociloEntiteta(
            "n-" + UUID.randomUUID(), 
            restavracijaId, 
            StatusNarocila.CAKA_NA_SPREJEM.name(), 
            postavke,
            naslovDostave, 
            OffsetDateTime.now(ZoneOffset.UTC), 
            null, 
            null
        );
        repozitorij.shrani(narocilo);
        return Narocilo.vDomeno(narocilo);
    }

    public List<Narocilo> seznam(StatusNarocila status, String restavracijaId, int limit, int offset) {
        String statusBesedilo = status == null ? null : status.name();
        return repozitorij.poisci(statusBesedilo, restavracijaId, limit, offset).stream()
        .map(Narocilo::vDomeno)
        .toList();
    }

    public Narocilo najdi(String narociloId) {
        return Narocilo.vDomeno(najdiEntiteto(narociloId));
    }

    @Transactional
    public Narocilo sprejmi(String narociloId) {
        return prehod(narociloId, StatusNarocila.SPREJETO, "sprejeti", StatusNarocila.CAKA_NA_SPREJEM);
    }

    @Transactional
    public Narocilo zavrni(String narociloId) {
        return prehod(narociloId, StatusNarocila.ZAVRNJENO, "zavrniti", StatusNarocila.CAKA_NA_SPREJEM);
    }

    @Transactional
    public Narocilo preklici(String narociloId) {
        return prehod(narociloId, StatusNarocila.PREKLICANO, "preklicati",
                StatusNarocila.CAKA_NA_SPREJEM, StatusNarocila.SPREJETO);
    }

    @Transactional
    public Narocilo prevzemi(String narociloId) {
        return prehod(narociloId, StatusNarocila.V_DOSTAVI, "prevzeti", StatusNarocila.PLACANO);
    }

    @Transactional
    public Narocilo dostavi(String narociloId) {
        return prehod(narociloId, StatusNarocila.DOSTAVLJENO, "dostaviti", StatusNarocila.V_DOSTAVI);
    }

    @Transactional
    public Narocilo placaj(UUID placilniKljuc, String narociloId) {
        NarociloEntiteta narocilo = najdiEntiteto(narociloId);

        Optional<NarociloEntiteta> zIstimKljucem = repozitorij.najdiPoPlacilnemKljucu(placilniKljuc);
        if (zIstimKljucem.isPresent()) {
            if (!zIstimKljucem.get().getId().equals(narociloId)) {
                throw new NeveljavnaZahtevaException("Idempotency-Key je že uporabljen za drugo naročilo.");
            }
            return Narocilo.vDomeno(narocilo);
        }

        StatusNarocila status = StatusNarocila.valueOf(narocilo.getStatus());
        if (status != StatusNarocila.SPREJETO) {
            throw new KonfliktException("slab-prehod", "Naročila " + narociloId + " s statusom " + status + " ni mogoče plačati.");
        }

        Narocilo trenutno = Narocilo.vDomeno(narocilo);
        String transakcijaId = placila.placaj(placilniKljuc, narociloId, trenutno.skupaj(), trenutno.postavke().get(0).valuta());
        narocilo.setPlacilniKljuc(placilniKljuc);
        narocilo.setTransakcijaId(transakcijaId);

        narocilo.setStatus(StatusNarocila.PLACANO.name());
        zapisi(narociloId);
        return Narocilo.vDomeno(narocilo);
    }

    private Narocilo prehod(String narociloId, StatusNarocila novi, String dejanje, StatusNarocila... dovoljeni) {
        NarociloEntiteta narocilo = najdiEntiteto(narociloId);
        StatusNarocila trenutni = StatusNarocila.valueOf(narocilo.getStatus());
        if (!List.of(dovoljeni).contains(trenutni)) {
            throw new KonfliktException("slab-prehod", "Naročila " + narociloId + " s statusom " + trenutni + " ni mogoče " + dejanje + ".");
        }
        narocilo.setStatus(novi.name());
        zapisi(narociloId);
        return Narocilo.vDomeno(narocilo);
    }

    // Spremembo zapišemo takoj, da sočasen prehod istega naročila (npr. sprejem in zavrnitev hkrati)
    // vrne 409 in ne 500. Status, iz katerega je prehod veljal, se je medtem spremenil.
    private void zapisi(String narociloId) {
        try {
            repozitorij.flush();
        } catch (OptimisticLockException e) {
            throw new KonfliktException("slab-prehod", "Naročilo " + narociloId + " je medtem spremenil nekdo drug.");
        }
    }

    private NarociloEntiteta najdiEntiteto(String narociloId) {
        return repozitorij.najdi(narociloId).orElseThrow(() -> new NiNajdenoException("Naročilo ni bilo najdeno."));
    }

    private static Supplier<VnosException> vnosJedi(int i, String jedId) {
        return () -> new VnosException("#/postavke/" + i + "/jedId", "Jed " + jedId + " ne obstaja.");
    }
}
