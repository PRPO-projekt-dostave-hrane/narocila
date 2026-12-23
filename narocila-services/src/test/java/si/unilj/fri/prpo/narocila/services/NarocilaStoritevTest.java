package si.unilj.fri.prpo.narocila.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.OptimisticLockException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.unilj.fri.prpo.narocila.persistence.NarocilaRepozitorij;
import si.unilj.fri.prpo.narocila.persistence.NarociloEntiteta;
import si.unilj.fri.prpo.narocila.persistence.PostavkaEntiteta;
import si.unilj.fri.prpo.narocila.services.izjeme.KonfliktException;
import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;
import si.unilj.fri.prpo.narocila.services.izjeme.NeveljavnaZahtevaException;
import si.unilj.fri.prpo.narocila.services.izjeme.NiNajdenoException;
import si.unilj.fri.prpo.narocila.services.izjeme.VnosException;
import si.unilj.fri.prpo.narocila.services.odjemalci.JedIzKataloga;
import si.unilj.fri.prpo.narocila.services.odjemalci.KatalogOdjemalec;
import si.unilj.fri.prpo.narocila.services.odjemalci.PlacilaOdjemalec;

@ExtendWith(MockitoExtension.class)
class NarocilaStoritevTest {

    @Mock
    NarocilaRepozitorij repozitorij;

    @Mock
    KatalogOdjemalec katalog;

    @Mock
    PlacilaOdjemalec placila;

    NarocilaStoritev storitev;

    private final UUID kljuc = UUID.randomUUID();

    @BeforeEach
    void pripravi() {
        storitev = new NarocilaStoritev(repozitorij, katalog, placila);
    }

    private NarociloEntiteta narocilo(String id, StatusNarocila status) {
        List<PostavkaEntiteta> postavke = new ArrayList<>(List.of(
                new PostavkaEntiteta("j-1", "Margherita", new BigDecimal("9.50"), "EUR", 2)));
        return new NarociloEntiteta(id, "r-1", status.name(), postavke,
                "Večna pot 113, Ljubljana", OffsetDateTime.parse("2026-11-14T18:00:00Z"), null, null);
    }

    private static JedIzKataloga margherita() {
        return new JedIzKataloga("Margherita", "9.50", "EUR", true);
    }

    // ustvari

    @Test
    void ustvariShraniNarociloSPodatkiIzKataloga() {
        when(katalog.restavracijaObstaja("r-1")).thenReturn(true);
        when(katalog.najdiJed("r-1", "j-1")).thenReturn(Optional.of(margherita()));

        Narocilo narocilo = storitev.ustvari("r-1", "Večna pot 113, Ljubljana",
                List.of(new NovaPostavka("j-1", 2)));

        ArgumentCaptor<NarociloEntiteta> shranjeno = ArgumentCaptor.forClass(NarociloEntiteta.class);
        verify(repozitorij).shrani(shranjeno.capture());
        assertEquals("r-1", shranjeno.getValue().getRestavracijaId());
        assertEquals("Margherita", shranjeno.getValue().getPostavke().get(0).getIme());
        assertTrue(narocilo.id().startsWith("n-"));
        assertEquals(StatusNarocila.CAKA_NA_SPREJEM, narocilo.status());
        assertEquals("19.00", narocilo.skupaj());
    }

    @Test
    void ustvariVNeobstojeciRestavracijiVrzeVnos() {
        when(katalog.restavracijaObstaja("r-99")).thenReturn(false);

        VnosException napaka = assertThrows(VnosException.class, () -> storitev.ustvari("r-99",
                "Večna pot 113, Ljubljana", List.of(new NovaPostavka("j-1", 1))));

        assertEquals("#/restavracijaId", napaka.pointer());
        verify(repozitorij, never()).shrani(any());
    }

    @Test
    void ustvariZNeobstojecoJedVrzeVnosSKazalcemNaPostavko() {
        when(katalog.restavracijaObstaja("r-1")).thenReturn(true);
        when(katalog.najdiJed("r-1", "j-1")).thenReturn(Optional.of(margherita()));
        when(katalog.najdiJed("r-1", "j-99")).thenReturn(Optional.empty());

        VnosException napaka = assertThrows(VnosException.class, () -> storitev.ustvari("r-1",
                "Večna pot 113, Ljubljana", List.of(new NovaPostavka("j-1", 1), new NovaPostavka("j-99", 1))));

        assertEquals("#/postavke/1/jedId", napaka.pointer());
        verify(repozitorij, never()).shrani(any());
    }

    @Test
    void ustvariZNerazpolozljivoJedVrzeKonflikt() {
        when(katalog.restavracijaObstaja("r-1")).thenReturn(true);
        when(katalog.najdiJed("r-1", "j-3"))
                .thenReturn(Optional.of(new JedIzKataloga("Calzone", "11.00", "EUR", false)));

        KonfliktException napaka = assertThrows(KonfliktException.class, () -> storitev.ustvari("r-1",
                "Večna pot 113, Ljubljana", List.of(new NovaPostavka("j-3", 1))));

        assertEquals("jed-ni-na-voljo", napaka.tip());
        verify(repozitorij, never()).shrani(any());
    }

    // seznam in najdi

    @Test
    void seznamPodaStatusKotBesedilo() {
        when(repozitorij.poisci("SPREJETO", null, 10, 0))
                .thenReturn(List.of(narocilo("n-2", StatusNarocila.SPREJETO)));

        List<Narocilo> seznam = storitev.seznam(StatusNarocila.SPREJETO, null, 10, 0);

        assertEquals(1, seznam.size());
        assertEquals(StatusNarocila.SPREJETO, seznam.get(0).status());
    }

    @Test
    void najdiNeobstojecegaVrzeNiNajdeno() {
        when(repozitorij.najdi("n-99")).thenReturn(Optional.empty());

        assertThrows(NiNajdenoException.class, () -> storitev.najdi("n-99"));
    }

    // prehodi statusov

    @Test
    void sprejmiIzCakaNaSprejemSpremeniStatus() {
        NarociloEntiteta entiteta = narocilo("n-1", StatusNarocila.CAKA_NA_SPREJEM);
        when(repozitorij.najdi("n-1")).thenReturn(Optional.of(entiteta));

        Narocilo narocilo = storitev.sprejmi("n-1");

        assertEquals(StatusNarocila.SPREJETO, narocilo.status());
        assertEquals("SPREJETO", entiteta.getStatus());
    }

    @Test
    void sprejmiIzNapacnegaStatusaVrzeKonfliktInNeSpremeni() {
        NarociloEntiteta entiteta = narocilo("n-3", StatusNarocila.PLACANO);
        when(repozitorij.najdi("n-3")).thenReturn(Optional.of(entiteta));

        KonfliktException napaka = assertThrows(KonfliktException.class, () -> storitev.sprejmi("n-3"));

        assertEquals("slab-prehod", napaka.tip());
        assertEquals("PLACANO", entiteta.getStatus());
    }

    @Test
    void socasnaSpremembaObFlushVrzeKonflikt() {
        NarociloEntiteta entiteta = narocilo("n-1", StatusNarocila.CAKA_NA_SPREJEM);
        when(repozitorij.najdi("n-1")).thenReturn(Optional.of(entiteta));
        doThrow(new OptimisticLockException()).when(repozitorij).flush();

        KonfliktException napaka = assertThrows(KonfliktException.class, () -> storitev.sprejmi("n-1"));

        assertEquals("slab-prehod", napaka.tip());
    }

    @Test
    void preklicJeDovoljenTudiIzSprejeto() {
        NarociloEntiteta entiteta = narocilo("n-2", StatusNarocila.SPREJETO);
        when(repozitorij.najdi("n-2")).thenReturn(Optional.of(entiteta));

        Narocilo narocilo = storitev.preklici("n-2");

        assertEquals(StatusNarocila.PREKLICANO, narocilo.status());
    }

    @Test
    void dostaviIzVDostaviSpremeniStatus() {
        NarociloEntiteta entiteta = narocilo("n-4", StatusNarocila.V_DOSTAVI);
        when(repozitorij.najdi("n-4")).thenReturn(Optional.of(entiteta));

        Narocilo narocilo = storitev.dostavi("n-4");

        assertEquals(StatusNarocila.DOSTAVLJENO, narocilo.status());
    }

    // placilo

    @Test
    void placajSprejetoPosljeSkupajPlacilomInShraniTransakcijo() {
        NarociloEntiteta entiteta = narocilo("n-2", StatusNarocila.SPREJETO);
        when(repozitorij.najdi("n-2")).thenReturn(Optional.of(entiteta));
        when(repozitorij.najdiPoPlacilnemKljucu(kljuc)).thenReturn(Optional.empty());
        when(placila.placaj(kljuc, "n-2", "19.00", "EUR")).thenReturn("tx-123");

        Narocilo narocilo = storitev.placaj(kljuc, "n-2");

        assertEquals(StatusNarocila.PLACANO, narocilo.status());
        assertEquals("tx-123", narocilo.transakcijaId());
        assertEquals(kljuc, entiteta.getPlacilniKljuc());
    }

    @Test
    void nedosegljivaPlacilaNeSpremenijoNarocila() {
        NarociloEntiteta entiteta = narocilo("n-2", StatusNarocila.SPREJETO);
        when(repozitorij.najdi("n-2")).thenReturn(Optional.of(entiteta));
        when(repozitorij.najdiPoPlacilnemKljucu(kljuc)).thenReturn(Optional.empty());
        when(placila.placaj(kljuc, "n-2", "19.00", "EUR"))
                .thenThrow(new NedosegljivaStoritevException("placila-nedosegljiva", "Plačila trenutno niso dosegljiva."));

        assertThrows(NedosegljivaStoritevException.class, () -> storitev.placaj(kljuc, "n-2"));

        assertEquals("SPREJETO", entiteta.getStatus());
        assertEquals(null, entiteta.getPlacilniKljuc());
        verify(repozitorij, never()).flush();
    }

    @Test
    void placajZIstimKljucemZaIstoNarociloVrneObstojecePlacilo() {
        NarociloEntiteta entiteta = narocilo("n-3", StatusNarocila.PLACANO);
        entiteta.setTransakcijaId("tx-0003");
        entiteta.setPlacilniKljuc(kljuc);
        when(repozitorij.najdi("n-3")).thenReturn(Optional.of(entiteta));
        when(repozitorij.najdiPoPlacilnemKljucu(kljuc)).thenReturn(Optional.of(entiteta));

        Narocilo narocilo = storitev.placaj(kljuc, "n-3");

        assertEquals(StatusNarocila.PLACANO, narocilo.status());
        assertEquals("tx-0003", narocilo.transakcijaId());
        verify(placila, never()).placaj(any(), anyString(), anyString(), anyString());
    }

    @Test
    void placajSKljucemDrugegaNarocilaVrzeNeveljavnaZahteva() {
        NarociloEntiteta drugo = narocilo("n-3", StatusNarocila.PLACANO);
        drugo.setPlacilniKljuc(kljuc);
        NarociloEntiteta entiteta = narocilo("n-2", StatusNarocila.SPREJETO);
        when(repozitorij.najdi("n-2")).thenReturn(Optional.of(entiteta));
        when(repozitorij.najdiPoPlacilnemKljucu(kljuc)).thenReturn(Optional.of(drugo));

        assertThrows(NeveljavnaZahtevaException.class, () -> storitev.placaj(kljuc, "n-2"));
        assertEquals("SPREJETO", entiteta.getStatus());
        verify(placila, never()).placaj(any(), anyString(), anyString(), anyString());
    }

    @Test
    void placajNesprejetoVrzeKonflikt() {
        NarociloEntiteta entiteta = narocilo("n-1", StatusNarocila.CAKA_NA_SPREJEM);
        when(repozitorij.najdi("n-1")).thenReturn(Optional.of(entiteta));
        when(repozitorij.najdiPoPlacilnemKljucu(kljuc)).thenReturn(Optional.empty());

        KonfliktException napaka = assertThrows(KonfliktException.class, () -> storitev.placaj(kljuc, "n-1"));

        assertEquals("slab-prehod", napaka.tip());
        assertEquals("CAKA_NA_SPREJEM", entiteta.getStatus());
        verify(placila, never()).placaj(any(), anyString(), anyString(), anyString());
    }
}
