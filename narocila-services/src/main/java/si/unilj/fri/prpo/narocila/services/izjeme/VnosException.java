package si.unilj.fri.prpo.narocila.services.izjeme;

public class VnosException extends DomenskaException {
    private final String pointer;

    public VnosException(String pointer, String sporocilo) {
        super(sporocilo);
        this.pointer = pointer;
    }

    public String pointer() {
        return pointer;
    }
}