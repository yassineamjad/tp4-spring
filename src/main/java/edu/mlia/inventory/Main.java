package edu.mlia.inventory;

import java.time.LocalDate;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        try (var factory = HibernateUtil.open()) {
            Inventory inventory = new Inventory(factory);
            String sample = UUID.randomUUID().toString().substring(0, 8);
            long salle = inventory.addRoom("TP-" + sample, "Salle informatique");
            LocalDate date = LocalDate.of(2025, 1, 15);
            long machine = inventory.addMachine(salle, "PC-" + sample, "Dell", date);

            System.out.println("Salles : " + inventory.roomCodes());
            System.out.println("Marque Dell : " + inventory.findByBrand("Dell"));
            System.out.println("Achat par HQL : " + inventory.findByPurchaseDate(date, date, false));
            System.out.println("Achat par SQL : " + inventory.findByPurchaseDate(date, date, true));

            inventory.changeBrand(machine, "Lenovo");
            System.out.println("Après mise à jour : " + inventory.machineBrand(machine).orElseThrow());
            System.out.println("Machine supprimée : " + inventory.deleteMachine(machine));
        }
    }
}
