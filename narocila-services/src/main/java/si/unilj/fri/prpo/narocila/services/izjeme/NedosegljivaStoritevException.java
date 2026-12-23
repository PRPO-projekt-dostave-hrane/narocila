package si.unilj.fri.prpo.narocila.services.izjeme;

public class NedosegljivaStoritevException extends DomenskaException {
    private final String tip;

    public NedosegljivaStoritevException(String tip, String sporocilo) {
        super(sporocilo);
        this.tip = tip;
    }

    public String tip() {
        return tip;
    }
}
