# Dostava hrane - naročila

## Domena

Oblačni sistem za dostavo hrane. Stranke pregledujejo restavracije in menije, oddajo in plačajo naročilo, sledijo dostavi in naročilo ocenijo. Restavracije upravljajo svoj meni ter sprejemajo ali zavračajo naročila.

Ta repozitorij vsebuje storitev **narocila**, ki skrbi za oddajo naročil, njihov življenjski cikel od sprejema do dostave (vključno z zavrnitvijo in preklicem), plačilo prek storitve **placila** ter ocene dostavljenih naročil.

## Člani in lastništvo

| Član | Vloga |
|---|---|
| Matic Klemenc | lastnik storitve |

## Zagon in testi

### Zahteve

- JDK 25
- Maven ni potreben, ker projekt uporablja Maven Wrapper (`mvnw`)
- Docker (za bazo PostgreSQL v testih in pri zagonu)

### Gradnja in testi

```shell
./mvnw verify
```

Na Windowsu namesto `./mvnw` uporabi `.\mvnw.cmd`.

Ukaz generira kodo iz pogodbe, jo prevede in zažene teste (RestAssured), ki preverijo vsako statusno kodo iz pogodbe (razen 503, ki ga mock podatki ne morejo sprožiti).

Testi in način `quarkus:dev` bazo zaženejo sami (Quarkus Dev Services zažene PostgreSQL v Dockerju in jo po koncu odstrani), zato `docker-compose.yml` zanje ni potreben.

### Zagon

Za razvoj:

```shell
./mvnw quarkus:dev
```

Storitev teče na `http://localhost:8080`, Swagger UI pa na `http://localhost:8080/q/swagger-ui`.

Za zapakirano aplikacijo z bazo iz `docker-compose.yml`:

```shell
docker compose up -d
./mvnw package -DskipTests
DB_PASSWORD=narocila java -jar narocila-api/target/quarkus-app/quarkus-run.jar
```

Na Windowsu (PowerShell) geslo nastaviš z `$env:DB_PASSWORD="narocila"` pred ukazom `java -jar`.