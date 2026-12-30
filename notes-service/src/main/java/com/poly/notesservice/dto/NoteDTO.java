// dto/NoteDTO.java
package com.poly.notesservice.dto;

import com.poly.notesservice.entities.TypeNote;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class NoteDTO {
    private Long id;

    @NotNull(message = "L'étudiant est obligatoire")
    private Long idEtudiant;

    @NotNull(message = "La matière est obligatoire")
    private Long idMatiere;

    @NotNull(message = "Le type de note est obligatoire (DS, TP ou EXAMEN)")
    private TypeNote type;

    @DecimalMin(value = "0.0", message = "La note doit être au moins 0")
    @DecimalMax(value = "20.0", message = "La note doit être au plus 20")
    private double valeur;

    private LocalDate dateNote;

    // Lecture seule : remplis grâce aux champs @Transient
    private String etudiantNom;
    private String matiereNom;
}