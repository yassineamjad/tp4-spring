package edu.mlia.inventory;

import org.hibernate.SessionFactory;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

final class Inventory {
    private final SessionFactory factory;
    private final Dao<Salle> rooms = new Dao<>(Salle.class);
    private final MachineDao machines = new MachineDao();

    Inventory(SessionFactory factory) {
        this.factory = factory;
    }

    long addRoom(String code, String label) {
        return HibernateUtil.transaction(factory, session -> {
            Salle salle = new Salle(code, label);
            rooms.create(session, salle);
            return salle.id();
        });
    }

    long addMachine(long roomId, String ref, String brand, LocalDate purchaseDate) {
        return HibernateUtil.transaction(factory, session -> {
            Salle salle = rooms.find(session, roomId).orElseThrow(NoSuchElementException::new);
            Machine machine = salle.addMachine(ref, brand, purchaseDate);
            machines.create(session, machine);
            return machine.id();
        });
    }

    List<String> roomCodes() {
        return HibernateUtil.transaction(factory, session -> rooms.all(session).stream()
                .map(Salle::code).sorted().toList());
    }

    Optional<String> machineBrand(long id) {
        return HibernateUtil.transaction(factory, session -> machines.find(session, id).map(Machine::marque));
    }

    void changeBrand(long id, String brand) {
        HibernateUtil.transaction(factory, session -> {
            machines.find(session, id).orElseThrow(NoSuchElementException::new).renameBrand(brand);
            return null;
        });
    }

    boolean deleteMachine(long id) {
        return HibernateUtil.transaction(factory, session -> machines.delete(session, id));
    }

    List<String> findByBrand(String brand) {
        return HibernateUtil.transaction(factory, session -> machines.byBrand(session, brand).stream()
                .map(Machine::ref).toList());
    }

    List<String> findByPurchaseDate(LocalDate start, LocalDate end, boolean nativeSql) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("L’intervalle de dates est inversé.");
        }
        return HibernateUtil.transaction(factory, session -> machines.byDate(session, start, end, nativeSql).stream()
                .map(Machine::ref).toList());
    }
}
