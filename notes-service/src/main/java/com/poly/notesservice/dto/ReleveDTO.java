// dto/ReleveDTO.java
package com.poly.notesservice.dto;

import com.poly.notesservice.model.Etudiant;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReleveDTO {
    private Etudiant etudiant;
    private List<LigneReleveDTO> lignes;
    private Double moyenneGenerale;       // null si non calculable (mode dégradé)
    private long nombreAbsences;
    private long absencesNonJustifiees;
    private boolean modeDegrade;
    private List<String> avertissements;
}