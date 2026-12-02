package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;

public class OcenaEntiteta {
    private String narociloId;
    private int ocena;
    private String komentar;
    private OffsetDateTime ustvarjeno;

    public OcenaEntiteta() {}

    public OcenaEntiteta(String narociloId, int ocena, String komentar, OffsetDateTime ustvarjeno) {
        this.narociloId = narociloId;
        this.ocena = ocena;
        this.komentar = komentar;
        this.ustvarjeno = ustvarjeno;
    }

    public String getNarociloId() {
        return narociloId;
    }

    public void setNarociloId(String narociloId) {
        this.narociloId = narociloId;
    }

    public int getOcena() {
        return ocena;
    }

    public void setOcena(int ocena) {
        this.ocena = ocena;
    }

    public String getKomentar() {
        return komentar;
    }

    public void setKomentar(String komentar) {
        this.komentar = komentar;
    }

    public OffsetDateTime getUstvarjeno() {
        return ustvarjeno;
    }

    public void setUstvarjeno(OffsetDateTime ustvarjeno) {
        this.ustvarjeno = ustvarjeno;
    }
}
