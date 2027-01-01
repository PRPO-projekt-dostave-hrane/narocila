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

Ukaz generira kodo iz pogodbe, jo prevede in zažene teste (RestAssured), ki preverijo vsako statusno kodo iz pogodbe.

Testi ne kličejo storitev **katalog** in **placila**: v testih ju nadomestita lažna odjemalca, zato ju za `verify` ni treba zagnati.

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

#### Zagon skupaj s katalogom in plačili

Naročila ob oddaji preverijo restavracijo in jedi v storitvi **katalog**, ob plačilu pa pokličejo storitev **placila**. Vsaka storitev teče na svojem portu:

| Storitev | Port |
|---|---|
| narocila | 8080 |
| katalog | 8081 |
| placila | 8082 |

V vsakem repozitoriju v svojem terminalu:

```shell
# katalog
./mvnw quarkus:dev -Dquarkus.http.port=8081
# placila
./mvnw quarkus:dev -Dquarkus.http.port=8082
# narocila
./mvnw quarkus:dev
```

Na Windowsu (PowerShell) daj nastavitev porta v narekovaje: `.\mvnw.cmd quarkus:dev "-Dquarkus.http.port=8081"`.

Naslova drugih dveh storitev se nastavita z okoljskima spremenljivkama `KATALOG_URL` in `PLACILA_URL` (privzeto `http://localhost:8081` in `http://localhost:8082`).

Če katalog ali plačila ne odgovorijo v nekaj sekundah, naročila vrnejo **503** s tipom `katalog-nedosegljiv` oziroma `placila-nedosegljiva`.

### Vsebnik

Slika se zgradi z večstopenjskim `Dockerfile` (gradnja z Mavenom, izvajanje z JRE) in je objavljena kot `matick1/narocila`. Swagger UI je na voljo tudi v zapakirani aplikaciji, na `/q/swagger-ui`.

```shell
docker compose up -d
docker build -t matick1/narocila:1.0.2 .
docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5434/narocila \
  -e DB_PASSWORD=narocila \
  matick1/narocila:1.0.2
```

Storitev je nato na `http://localhost:8080`. Na Windowsu (PowerShell) namesto `\` na koncu vrstice uporabi `` ` ``. Brez `KATALOG_URL` in `PLACILA_URL` vsebnik drugih dveh storitev ne najde, zato oddaja in plačilo vrneta 503.

Stanje storitve vrnejo končne točke za preverjanje zdravja, ki jih uporablja Kubernetes:

| Končna točka | Vprašanje | Preverja |
|---|---|---|
| `/q/health/live` | Ali proces teče? | samo proces |
| `/q/health/ready` | Ali lahko sprejema zahteve? | tudi povezavo z bazo |
| `/q/health/started` | Ali se je že zagnala? | zagon |

Odgovor `200` pomeni `UP`, `503` pa `DOWN`. Dosegljivost kataloga in plačil ni del teh kontrol: ko ena od njiju ne odgovori, naročila še vedno delujejo in vrnejo 503 le za oddajo oziroma plačilo.

Celotno aplikacijo (katalog, plačila, naročila in njihove baze) zaženeš z enim ukazom v repozitoriju [namestitev](https://github.com/PRPO-projekt-dostave-hrane/namestitev).
