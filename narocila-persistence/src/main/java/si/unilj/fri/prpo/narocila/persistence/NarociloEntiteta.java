package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class NarociloEntiteta {
    private String id;
    private String restavracijaId;
    private String status;
    private List<PostavkaEntiteta> postavke;
    private String naslovDostave;
    private OffsetDateTime ustvarjeno;
    private String transakcijaId;
    private UUID placilniKljuc;

    public NarociloEntiteta() {}

    public NarociloEntiteta(String id, String restavracijaId, String status, List<PostavkaEntiteta> postavke, 
        String naslovDostave, OffsetDateTime ustvarjeno, String transakcijaId, UUID placilniKljuc) {
        this.id = id;
        this.restavracijaId = restavracijaId;
        this.status = status;
        this.postavke = postavke;
        this.naslovDostave = naslovDostave;
        this.ustvarjeno = ustvarjeno;
        this.transakcijaId = transakcijaId;
        this.placilniKljuc = placilniKljuc;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRestavracijaId() {
        return restavracijaId;
    }

    public void setRestavracijaId(String restavracijaId) {
        this.restavracijaId = restavracijaId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PostavkaEntiteta> getPostavke() {
        return postavke;
    }

    public void setPostavke(List<PostavkaEntiteta> postavke) {
        this.postavke = postavke;
    }

    public String getNaslovDostave() {
        return naslovDostave;
    }

    public void setNaslovDostave(String naslovDostave) {
        this.naslovDostave = naslovDostave;
    }

    public OffsetDateTime getUstvarjeno() {
        return ustvarjeno;
    }

    public void setUstvarjeno(OffsetDateTime ustvarjeno) {
        this.ustvarjeno = ustvarjeno;
    }

    public String getTransakcijaId() {
        return transakcijaId;
    }

    public void setTransakcijaId(String transakcijaId) {
        this.transakcijaId = transakcijaId;
    }

    public UUID getPlacilniKljuc() {
        return placilniKljuc;
    }

    public void setPlacilniKljuc(UUID placilniKljuc) {
        this.placilniKljuc = placilniKljuc;
    }
}