// MatiereDTO.java
package com.poly.scolariteservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MatiereDTO {
    private Long id;

    @NotBlank(message = "Le nom de la matière est obligatoire")
    private String nom;

    @Positive(message = "Le coefficient doit être strictement positif")
    private double coefficient;

    @Min(value = 1, message = "Les crédits doivent être au moins 1")
    private int credits;

    private String enseignant;
}