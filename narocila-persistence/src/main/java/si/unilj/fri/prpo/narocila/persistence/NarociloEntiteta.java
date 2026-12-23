package si.unilj.fri.prpo.narocila.persistence;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "narocilo")
public class NarociloEntiteta {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "restavracija_id", nullable = false, length = 64)
    private String restavracijaId;

    @Column(nullable = false, length = 20)
    private String status;

    // Postavke nimajo lastne identitete, zato so shranjene kot del naročila v tabeli postavka.
    // Vedno jih potrebujemo skupaj z naročilom, vrstni red pa ohrani stolpec vrstni_red.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "postavka", joinColumns = @JoinColumn(name = "narocilo_id"))
    @OrderColumn(name = "vrstni_red")
    private List<PostavkaEntiteta> postavke = new ArrayList<>();

    @Column(name = "naslov_dostave", nullable = false, length = 200)
    private String naslovDostave;

    @Column(nullable = false)
    private OffsetDateTime ustvarjeno;

    @Column(name = "transakcija_id", length = 64)
    private String transakcijaId;

    @Column(name = "placilni_kljuc", unique = true)
    private UUID placilniKljuc;

    // Ob sočasni spremembi istega naročila uspe le prva transakcija.
    @Version
    private long verzija;

    protected NarociloEntiteta() {}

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

    public long getVerzija() {
        return verzija;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof NarociloEntiteta n && id != null && id.equals(n.id);
    }

    @Override
    public int hashCode() {
        return NarociloEntiteta.class.hashCode();
    }
}
