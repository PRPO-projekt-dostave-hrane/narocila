package si.unilj.fri.prpo.narocila.api.vir;

import static io.restassured.RestAssured.given;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import io.restassured.http.ContentType;

import si.unilj.fri.prpo.narocila.services.odjemalci.JedIzKataloga;
import si.unilj.fri.prpo.narocila.services.odjemalci.KatalogOdjemalec;
import si.unilj.fri.prpo.narocila.services.odjemalci.PlacilaOdjemalec;

/**
 * Pomožne metode za teste: ustvarijo svežo naročilo in ga premaknejo v želeni status.
 * Testi tako ne spreminjajo testnih podatkov, od katerih so odvisni drugi testi.
 */
final class Pomoc {

    static final String NAROCILA = "/v1/narocila";

    static final String NOVO_NAROCILO = """
            {"restavracijaId": "r-1",
             "postavke": [{"jedId": "j-1", "kolicina": 2}],
             "naslovDostave": "Večna pot 113, Ljubljana"}
            """;

    private Pomoc() {
    }

    /**
     * Lažni katalog in plačila, da testi ne potrebujejo drugih dveh storitev.
     * Restavracije r-1 do r-3 obstajajo, r-1 ima jedi j-1, j-2 in nerazpoložljivo j-3.
     */
    static void nastaviOdjemalca(KatalogOdjemalec katalog, PlacilaOdjemalec placila) {
        when(katalog.restavracijaObstaja("r-1")).thenReturn(true);
        when(katalog.restavracijaObstaja("r-2")).thenReturn(true);
        when(katalog.restavracijaObstaja("r-3")).thenReturn(true);
        when(katalog.najdiJed("r-1", "j-1"))
                .thenReturn(Optional.of(new JedIzKataloga("Margherita", "9.50", "EUR", true)));
        when(katalog.najdiJed("r-1", "j-2"))
                .thenReturn(Optional.of(new JedIzKataloga("Tiramisu", "5.00", "EUR", true)));
        when(katalog.najdiJed("r-1", "j-3"))
                .thenReturn(Optional.of(new JedIzKataloga("Calzone", "11.00", "EUR", false)));
        when(placila.placaj(any(), anyString(), anyString(), anyString()))
                .thenAnswer(klic -> "tx-" + UUID.randomUUID());
    }

    /** Ustvari novo naročilo (CAKA_NA_SPREJEM) in vrne njegov ID. */
    static String ustvari() {
        return given().contentType(ContentType.JSON).body(NOVO_NAROCILO)
                .when().post(NAROCILA)
                .then().statusCode(201)
                .extract().path("id");
    }

    static void dejanje(String narociloId, String dejanje) {
        given().when().post(NAROCILA + "/" + narociloId + "/" + dejanje)
                .then().statusCode(200);
    }

    static void placaj(String narociloId) {
        given().header("Idempotency-Key", UUID.randomUUID().toString())
                .when().post(NAROCILA + "/" + narociloId + "/placilo")
                .then().statusCode(200);
    }

    /** Ustvari naročilo in ga sprejme (SPREJETO). */
    static String sprejeto() {
        String id = ustvari();
        dejanje(id, "sprejem");
        return id;
    }

    /** Ustvari naročilo in ga pripelje do DOSTAVLJENO. */
    static String dostavljeno() {
        String id = sprejeto();
        placaj(id);
        dejanje(id, "prevzem");
        dejanje(id, "dostava");
        return id;
    }
}
