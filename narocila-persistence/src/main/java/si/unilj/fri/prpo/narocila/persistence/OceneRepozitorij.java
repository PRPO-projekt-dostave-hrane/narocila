package si.unilj.fri.prpo.narocila.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OceneRepozitorij implements PanacheRepositoryBase<OcenaEntiteta, String> {

    public boolean shraniCeNeObstaja(OcenaEntiteta ocena) {
        if (findByIdOptional(ocena.getNarociloId()).isPresent()) {
            return false;
        }
        persist(ocena);
        return true;
    }
}
