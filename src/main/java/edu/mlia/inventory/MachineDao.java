package edu.mlia.inventory;

import org.hibernate.Session;
import java.time.LocalDate;
import java.util.List;

final class MachineDao extends Dao<Machine> {
    MachineDao() {
        super(Machine.class);
    }

    List<Machine> byBrand(Session session, String brand) {
        return session.createSelectionQuery("from Machine where marque = :brand order by ref", Machine.class)
                .setParameter("brand", brand).getResultList();
    }

    List<Machine> byDate(Session session, LocalDate start, LocalDate end, boolean nativeSql) {
        String name = nativeSql ? "Machine.byPurchaseDateNative" : "Machine.byPurchaseDate";
        return session.createNamedQuery(name, Machine.class)
                .setParameter("debut", start).setParameter("fin", end).getResultList();
    }
}
