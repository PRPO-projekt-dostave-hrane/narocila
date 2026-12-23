package si.unilj.fri.prpo.narocila.api.odjemalci;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JedDto(String ime, CenaDto cena, boolean razpolozljiva) {}
