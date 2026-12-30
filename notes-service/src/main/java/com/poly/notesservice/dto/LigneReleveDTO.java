// dto/LigneReleveDTO.java
package com.poly.notesservice.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LigneReleveDTO {
    private Long matiereId;
    private String matiereNom;
    private double coefficient;
    private double moyenne;
    private int nombreNotes;
    private boolean matiereIndisponible;
}