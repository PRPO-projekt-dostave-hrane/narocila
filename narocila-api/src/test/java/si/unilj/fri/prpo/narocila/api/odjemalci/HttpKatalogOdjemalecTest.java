package si.unilj.fri.prpo.narocila.api.odjemalci;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;
import si.unilj.fri.prpo.narocila.services.odjemalci.JedIzKataloga;

class HttpKatalogOdjemalecTest {

    KatalogApi api;

    HttpKatalogOdjemalec odjemalec;

    @BeforeEach
    void pripravi() {
        api = mock(KatalogApi.class);
        odjemalec = new HttpKatalogOdjemalec(api);
    }

    // Odgovor z dano statusno kodo, kot ga REST client vrže pri 4xx ali 5xx.
    private static WebApplicationException napaka(int status) {
        Response odgovor = mock(Response.class);
        when(odgovor.getStatus()).thenReturn(status);
        when(odgovor.getStatusInfo()).thenReturn(Response.Status.fromStatusCode(status));
        return new WebApplicationException(odgovor);
    }

    @Test
    void obstojecaRestavracijaVrneTrue() {
        assertTrue(odjemalec.restavracijaObstaja("r-1"));
    }

    @Test
    void restavracija404VrneFalse() {
        doThrow(napaka(404)).when(api).restavracija("r-99");

        assertFalse(odjemalec.restavracijaObstaja("r-99"));
    }

    @Test
    void napakaKatalogaVrzeNedosegljiv() {
        doThrow(napaka(500)).when(api).restavracija("r-1");

        NedosegljivaStoritevException e = assertThrows(NedosegljivaStoritevException.class,
                () -> odjemalec.restavracijaObstaja("r-1"));

        assertEquals("katalog-nedosegljiv", e.tip());
    }

    @Test
    void katalogBrezOdgovoraVrzeNedosegljiv() {
        doThrow(new ProcessingException("Connection refused")).when(api).restavracija("r-1");

        NedosegljivaStoritevException e = assertThrows(NedosegljivaStoritevException.class,
                () -> odjemalec.restavracijaObstaja("r-1"));

        assertEquals("katalog-nedosegljiv", e.tip());
    }

    @Test
    void jedSePretvoriVPodatkeIzKataloga() {
        when(api.jed("r-1", "j-1")).thenReturn(new JedDto("Margherita", new CenaDto("9.50", "EUR"), true));

        Optional<JedIzKataloga> jed = odjemalec.najdiJed("r-1", "j-1");

        assertEquals(Optional.of(new JedIzKataloga("Margherita", "9.50", "EUR", true)), jed);
    }

    @Test
    void jed404VrnePrazno() {
        doThrow(napaka(404)).when(api).jed("r-1", "j-99");

        assertTrue(odjemalec.najdiJed("r-1", "j-99").isEmpty());
    }
}
