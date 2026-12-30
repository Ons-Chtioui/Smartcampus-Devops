// dto/NoteDTO.java
package com.poly.agentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class NoteDTO {
    private Long id;
    private Long idEtudiant;
    private Long idMatiere;
    private String type;        // DS, TP ou EXAMEN
    private double valeur;
    private String dateNote;
    private String etudiantNom;
    private String matiereNom;
}