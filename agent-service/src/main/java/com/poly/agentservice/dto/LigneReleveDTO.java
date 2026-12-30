// dto/LigneReleveDTO.java
package com.poly.agentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class LigneReleveDTO {
    private Long matiereId;
    private String matiereNom;
    private double coefficient;
    private double moyenne;
    private int nombreNotes;
    private boolean matiereIndisponible;
}