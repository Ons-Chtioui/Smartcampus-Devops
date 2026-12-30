package com.poly.notesservice.entities;


import com.poly.notesservice.model.Etudiant;
import com.poly.notesservice.model.Matiere;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Références par identifiant vers scolarite-service (pas de clé étrangère entre bases)
    private Long idEtudiant;
    private Long idMatiere;

    @Enumerated(EnumType.STRING)
    private TypeNote type;

    private double valeur;
    private LocalDate dateNote;

    // Non persistés : enrichis à la volée via OpenFeign
    @Transient
    private Etudiant etudiant;

    @Transient
    private Matiere matiere;
}