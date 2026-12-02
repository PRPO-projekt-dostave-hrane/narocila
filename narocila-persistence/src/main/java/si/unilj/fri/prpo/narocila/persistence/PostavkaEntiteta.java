package si.unilj.fri.prpo.narocila.persistence;

public class PostavkaEntiteta {
    private String jedId;
    private String ime;
    private String znesek;
    private String valuta;
    private int kolicina;

    public PostavkaEntiteta() {}

    public PostavkaEntiteta(String jedId, String ime, String znesek, String valuta, int kolicina) {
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

    public String getZnesek() {
        return znesek;
    }

    public void setZnesek(String znesek) {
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
