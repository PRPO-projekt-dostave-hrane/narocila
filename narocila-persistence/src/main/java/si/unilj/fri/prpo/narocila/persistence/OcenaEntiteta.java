package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ocena")
public class OcenaEntiteta {

    // Naročilo ima največ eno oceno, zato je ID naročila tudi ID ocene.
    @Id
    @Column(name = "narocilo_id", length = 64)
    private String narociloId;

    @Column(nullable = false)
    private int ocena;

    @Column(length = 500)
    private String komentar;

    @Column(nullable = false)
    private OffsetDateTime ustvarjeno;

    protected OcenaEntiteta() {}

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof OcenaEntiteta oc && narociloId != null && narociloId.equals(oc.narociloId);
    }

    @Override
    public int hashCode() {
        return OcenaEntiteta.class.hashCode();
    }
}
