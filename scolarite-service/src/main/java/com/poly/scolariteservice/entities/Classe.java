// Classe.java
package com.poly.scolariteservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Classe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nom;

    private String niveau;

    // Une classe suit plusieurs matières, une matière est suivie par plusieurs classes
    @ManyToMany
    @JoinTable(name = "classe_matiere",
            joinColumns = @JoinColumn(name = "classe_id"),
            inverseJoinColumns = @JoinColumn(name = "matiere_id"))
    @Builder.Default
    private List<Matiere> matieres = new ArrayList<>();
}