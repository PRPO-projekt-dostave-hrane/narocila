package si.unilj.fri.prpo.narocila.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.unilj.fri.prpo.narocila.persistence.NarocilaRepozitorij;
import si.unilj.fri.prpo.narocila.persistence.NarociloEntiteta;
import si.unilj.fri.prpo.narocila.persistence.OceneRepozitorij;
import si.unilj.fri.prpo.narocila.persistence.PostavkaEntiteta;
import si.unilj.fri.prpo.narocila.services.izjeme.KonfliktException;
import si.unilj.fri.prpo.narocila.services.izjeme.NiNajdenoException;

@ExtendWith(MockitoExtension.class)
class OceneStoritevTest {

    @Mock
    NarocilaRepozitorij narocila;

    @Mock
    OceneRepozitorij ocene;

    OceneStoritev storitev;

    @BeforeEach
    void pripravi() {
        storitev = new OceneStoritev(narocila, ocene);
    }

    private NarociloEntiteta narocilo(String id, StatusNarocila status) {
        List<PostavkaEntiteta> postavke = new ArrayList<>(List.of(
                new PostavkaEntiteta("j-1", "Margherita", new BigDecimal("9.50"), "EUR", 1)));
        return new NarociloEntiteta(id, "r-1", status.name(), postavke,
                "Večna pot 113, Ljubljana", OffsetDateTime.parse("2026-11-13T19:00:00Z"), "tx-0005", null);
    }

    @Test
    void oceniDostavljenoShraniOceno() {
        when(narocila.najdi("n-5")).thenReturn(Optional.of(narocilo("n-5", StatusNarocila.DOSTAVLJENO)));
        when(ocene.shraniCeNeObstaja(any())).thenReturn(true);

        Ocena ocena = storitev.oceni("n-5", 4, "Hitro in toplo.");

        assertEquals("n-5", ocena.narociloId());
        assertEquals(4, ocena.ocena());
        assertEquals("Hitro in toplo.", ocena.komentar());
    }

    @Test
    void oceniNedostavljenoVrzeKonfliktInNeShrani() {
        when(narocila.najdi("n-4")).thenReturn(Optional.of(narocilo("n-4", StatusNarocila.V_DOSTAVI)));

        KonfliktException napaka = assertThrows(KonfliktException.class,
                () -> storitev.oceni("n-4", 5, null));

        assertEquals("ni-dostavljeno", napaka.tip());
        verify(ocene, never()).shraniCeNeObstaja(any());
    }

    @Test
    void oceniZeOcenjenoVrzeKonflikt() {
        when(narocila.najdi("n-6")).thenReturn(Optional.of(narocilo("n-6", StatusNarocila.DOSTAVLJENO)));
        when(ocene.shraniCeNeObstaja(any())).thenReturn(false);

        KonfliktException napaka = assertThrows(KonfliktException.class,
                () -> storitev.oceni("n-6", 5, null));

        assertEquals("ze-ocenjeno", napaka.tip());
    }

    @Test
    void oceniNeobstojeceVrzeNiNajdeno() {
        when(narocila.najdi("n-99")).thenReturn(Optional.empty());

        assertThrows(NiNajdenoException.class, () -> storitev.oceni("n-99", 5, null));
        verify(ocene, never()).shraniCeNeObstaja(any());
    }
}
