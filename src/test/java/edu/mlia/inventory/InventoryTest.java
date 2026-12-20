package edu.mlia.inventory;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @Test
    void persistsAndQueriesMachineAcrossTransactions() {
        try (var factory = HibernateUtil.open()) {
            var service = new Inventory(factory);
            long room = service.addRoom("A20", "Salle réseau");
            var date = LocalDate.of(2025, 1, 15);
            long machine = service.addMachine(room, "PC-01", "Dell", date);
            assertEquals(List.of("A20"), service.roomCodes());
            assertEquals(List.of("PC-01"), service.findByBrand("Dell"));
            assertEquals(List.of("PC-01"), service.findByPurchaseDate(date, date, false));
            assertEquals(List.of("PC-01"), service.findByPurchaseDate(date, date, true));
            assertTrue(service.findByPurchaseDate(date.plusDays(1), date.plusDays(2), true).isEmpty());
            service.changeBrand(machine, "Lenovo");
            assertEquals("Lenovo", service.machineBrand(machine).orElseThrow());
            assertTrue(service.deleteMachine(machine));
            assertTrue(service.machineBrand(machine).isEmpty());
        }
    }

    @Test
    void rollsBackFailedOperation() {
        try (var factory = HibernateUtil.open()) {
            var service = new Inventory(factory);
            assertThrows(IllegalStateException.class, () -> HibernateUtil.transaction(factory, session -> {
                session.persist(new Salle("TMP", "Temporaire"));
                throw new IllegalStateException("Échec simulé");
            }));
            assertTrue(service.roomCodes().isEmpty());
        }
    }
}
