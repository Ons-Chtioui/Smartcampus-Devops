// Etudiant.java
package com.poly.scolariteservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cin;

    private String nom;
    private String prenom;
    private String email;

    @ManyToOne
    @JoinColumn(name = "classe_id")
    private Classe classe;
}