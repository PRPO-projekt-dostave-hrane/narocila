package si.unilj.fri.prpo.narocila.services.izjeme;

public class KonfliktException extends DomenskaException {
    private final String tip;

    public KonfliktException(String tip, String sporocilo) {
        super(sporocilo);
        this.tip = tip;
    }

    public String tip() {
        return tip;
    }
}