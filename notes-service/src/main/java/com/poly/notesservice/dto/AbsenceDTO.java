// dto/AbsenceDTO.java
package com.poly.notesservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AbsenceDTO {
    private Long id;

    @NotNull(message = "L'étudiant est obligatoire")
    private Long idEtudiant;

    @NotNull(message = "La matière est obligatoire")
    private Long idMatiere;

    private LocalDate dateAbsence;
    private boolean justifiee;
    private String motif;
}