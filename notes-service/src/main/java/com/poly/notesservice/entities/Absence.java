// entities/Absence.java
package com.poly.notesservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Absence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idEtudiant;
    private Long idMatiere;
    private LocalDate dateAbsence;
    private boolean justifiee;
    private String motif;
}