// dto/ReleveDTO.java
package com.poly.agentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class ReleveDTO {
    private EtudiantDTO etudiant;
    private List<LigneReleveDTO> lignes;
    private Double moyenneGenerale;
    private long nombreAbsences;
    private long absencesNonJustifiees;
    private boolean modeDegrade;
    private List<String> avertissements;
}