// dto/EtudiantDTO.java
package com.poly.agentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class EtudiantDTO {
    private Long id;
    private String cin;
    private String nom;
    private String prenom;
    private String email;
    private Long classeId;
    private String classeNom;
}