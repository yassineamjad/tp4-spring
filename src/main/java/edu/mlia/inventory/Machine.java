package edu.mlia.inventory;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "machines")
@NamedQuery(name = "Machine.byPurchaseDate", query = """
        select m from Machine m where m.dateAchat between :debut and :fin order by m.ref
        """)
@NamedNativeQuery(name = "Machine.byPurchaseDateNative",
        query = "select * from machines where date_achat between :debut and :fin order by ref",
        resultClass = Machine.class)
public class Machine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ref;

    @Column(nullable = false)
    private String marque;

    @Column(name = "date_achat", nullable = false)
    private LocalDate dateAchat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    protected Machine() {
    }

    Machine(String ref, String marque, LocalDate dateAchat, Salle salle) {
        this.ref = ref;
        this.marque = marque;
        this.dateAchat = dateAchat;
        this.salle = salle;
    }

    public Long id() { return id; }

    public String ref() { return ref; }

    public String marque() { return marque; }

    public void renameBrand(String marque) { this.marque = marque; }
}
