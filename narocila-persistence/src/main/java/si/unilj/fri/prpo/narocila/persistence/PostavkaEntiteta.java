package si.unilj.fri.prpo.narocila.persistence;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PostavkaEntiteta {

    @Column(name = "jed_id", nullable = false, length = 64)
    private String jedId;

    @Column(nullable = false, length = 120)
    private String ime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal znesek;

    @Column(nullable = false, length = 3)
    private String valuta;

    @Column(nullable = false)
    private int kolicina;

    protected PostavkaEntiteta() {}

    public PostavkaEntiteta(String jedId, String ime, BigDecimal znesek, String valuta, int kolicina) {
        this.jedId = jedId;
        this.ime = ime;
        this.znesek = znesek;
        this.valuta = valuta;
        this.kolicina = kolicina;
    }

    public String getJedId() {
        return jedId;
    }

    public void setJedId(String jedId) {
        this.jedId = jedId;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public BigDecimal getZnesek() {
        return znesek;
    }

    public void setZnesek(BigDecimal znesek) {
        this.znesek = znesek;
    }

    public String getValuta() {
        return valuta;
    }

    public void setValuta(String valuta) {
        this.valuta = valuta;
    }

    public int getKolicina() {
        return kolicina;
    }

    public void setKolicina(int kolicina) {
        this.kolicina = kolicina;
    }
}
