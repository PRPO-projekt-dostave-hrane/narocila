package si.unilj.fri.prpo.narocila.api.odjemalci;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.UUID;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import si.unilj.fri.prpo.narocila.services.izjeme.NedosegljivaStoritevException;

class HttpPlacilaOdjemalecTest {

    PlacilaApi api;

    HttpPlacilaOdjemalec odjemalec;

    private final UUID kljuc = UUID.randomUUID();

    private final NovoPlaciloDto placilo = new NovoPlaciloDto("n-2", new CenaDto("19.00", "EUR"));

    @BeforeEach
    void pripravi() {
        api = mock(PlacilaApi.class);
        odjemalec = new HttpPlacilaOdjemalec(api);
    }

    // Odgovor z dano statusno kodo, kot ga REST client vrže pri 4xx ali 5xx.
    private static WebApplicationException napaka(int status) {
        Response odgovor = mock(Response.class);
        when(odgovor.getStatus()).thenReturn(status);
        when(odgovor.getStatusInfo()).thenReturn(Response.Status.fromStatusCode(status));
        return new WebApplicationException(odgovor);
    }

    @Test
    void uspesnoPlaciloVrneTransakcijo() {
        when(api.izvedi(kljuc, placilo)).thenReturn(new PlaciloDto("tx-1"));

        assertEquals("tx-1", odjemalec.placaj(kljuc, "n-2", "19.00", "EUR"));
    }

    @Test
    void napakaPlacilVrzeNedosegljiva() {
        doThrow(napaka(500)).when(api).izvedi(kljuc, placilo);

        NedosegljivaStoritevException e = assertThrows(NedosegljivaStoritevException.class,
                () -> odjemalec.placaj(kljuc, "n-2", "19.00", "EUR"));

        assertEquals("placila-nedosegljiva", e.tip());
    }

    @Test
    void placilaBrezOdgovoraVrzejoNedosegljiva() {
        when(api.izvedi(kljuc, placilo)).thenThrow(new ProcessingException("Connection refused"));

        NedosegljivaStoritevException e = assertThrows(NedosegljivaStoritevException.class,
                () -> odjemalec.placaj(kljuc, "n-2", "19.00", "EUR"));

        assertEquals("placila-nedosegljiva", e.tip());
    }
}
