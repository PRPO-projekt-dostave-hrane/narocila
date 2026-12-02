package si.unilj.fri.prpo.narocila.api.vir;

import java.util.List;
import java.net.URI;
import java.util.UUID;

import jakarta.ws.rs.core.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import si.unilj.fri.prpo.narocila.api.NarocilaApi;
import si.unilj.fri.prpo.narocila.api.model.Cena;
import si.unilj.fri.prpo.narocila.api.model.NovoNarocilo;
import si.unilj.fri.prpo.narocila.api.model.SeznamNarocil;
import si.unilj.fri.prpo.narocila.services.NarocilaStoritev;
import si.unilj.fri.prpo.narocila.services.Narocilo;
import si.unilj.fri.prpo.narocila.services.NovaPostavka;
import si.unilj.fri.prpo.narocila.services.Postavka;
import si.unilj.fri.prpo.narocila.services.StatusNarocila;

@ApplicationScoped
public class NarocilaVir implements NarocilaApi {
    private final NarocilaStoritev storitev;

    @Inject 
    NarocilaVir(NarocilaStoritev storitev) {
        this.storitev = storitev;
    }

    @Override 
    public Response ustvariNarocilo(NovoNarocilo novoNarocilo) {
        List<NovaPostavka> postavke = novoNarocilo.getPostavke().stream()
        .map(p -> new NovaPostavka(p.getJedId(), p.getKolicina()))
        .toList();

        Narocilo narocilo = storitev.ustvari(novoNarocilo.getRestavracijaId(), novoNarocilo.getNaslovDostave(), postavke);

        URI lokacija = URI.create("/v1/narocila/" + narocilo.id());
        return Response.created(lokacija).entity(vDto(narocilo)).build();
    }
    
    @Override 
    public Response seznamNarocil(si.unilj.fri.prpo.narocila.api.model.StatusNarocila status, String restavracijaId, Integer limit, Integer offset) {
        StatusNarocila domenski = status == null ? null : StatusNarocila.valueOf(status.name());
        SeznamNarocil seznam = new SeznamNarocil().items(
            storitev.seznam(domenski, restavracijaId, limit, offset).stream()
            .map(NarocilaVir::vDto)
            .toList()
        );
        return Response.ok(seznam).build();
    }


    @Override 
    public Response podrobnostiNarocila(String narociloId) {
        return Response.ok(vDto(storitev.najdi(narociloId))).build();
    }

    @Override
    public Response sprejmiNarocilo(String narociloId) {
        return Response.ok(vDto(storitev.sprejmi(narociloId))).build();
    }

    @Override
    public Response zavrniNarocilo(String narociloId) {
        return Response.ok(vDto(storitev.zavrni(narociloId))).build();
    }

    @Override
    public Response prekliciNarocilo(String narociloId) {
        return Response.ok(vDto(storitev.preklici(narociloId))).build();
    }

    @Override
    public Response placajNarocilo(UUID idempotencyKey, String narociloId) {
        return Response.ok(vDto(storitev.placaj(idempotencyKey, narociloId))).build();
    }

    @Override
    public Response prevzemiNarocilo(String narociloId) {
        return Response.ok(vDto(storitev.prevzemi(narociloId))).build();
    }

    @Override
    public Response dostaviNarocilo(String narociloId) {
        return Response.ok(vDto(storitev.dostavi(narociloId))).build();
    }

    private static si.unilj.fri.prpo.narocila.api.model.Narocilo vDto(Narocilo n) {
        return new si.unilj.fri.prpo.narocila.api.model.Narocilo()
        .id(n.id())
        .restavracijaId(n.restavracijaId())
        .status(si.unilj.fri.prpo.narocila.api.model.StatusNarocila.valueOf(n.status().name()))
        .postavke(n.postavke().stream().map(NarocilaVir::postavkaVDto).toList())
        .skupaj(new Cena().znesek(n.skupaj()).valuta(Cena.ValutaEnum.EUR))
        .naslovDostave(n.naslovDostave())
        .ustvarjeno(n.ustvarjeno())
        .transakcijaId(n.transakcijaId());
    }

    private static si.unilj.fri.prpo.narocila.api.model.Postavka postavkaVDto(Postavka p) {
        return new si.unilj.fri.prpo.narocila.api.model.Postavka()
        .jedId(p.jedId())
        .ime(p.ime())
        .cena(new Cena().znesek(p.znesek()).valuta(Cena.ValutaEnum.fromValue(p.valuta())))
        .kolicina(p.kolicina());
    }
}