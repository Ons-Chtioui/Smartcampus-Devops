// ClasseDTO.java
package com.poly.scolariteservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ClasseDTO {
    private Long id;

    @NotBlank(message = "Le nom de la classe est obligatoire")
    private String nom;

    private String niveau;

    // On expose uniquement les identifiants des matières
    private List<Long> matiereIds;
}