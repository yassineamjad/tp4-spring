package edu.mlia.inventory;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "salles")
public class Salle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false)
    private String libelle;

    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Machine> machines = new ArrayList<>();

    protected Salle() {
    }

    public Salle(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public Long id() { return id; }

    public String code() { return code; }

    public String libelle() { return libelle; }

    public List<Machine> machines() { return List.copyOf(machines); }

    public Machine addMachine(String ref, String marque, java.time.LocalDate dateAchat) {
        Machine machine = new Machine(ref, marque, dateAchat, this);
        machines.add(machine);
        return machine;
    }
}
