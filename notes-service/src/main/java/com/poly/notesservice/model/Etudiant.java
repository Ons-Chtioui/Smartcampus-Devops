package com.poly.notesservice.model;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Etudiant {
    private Long id;
    private String cin;
    private String nom;
    private String prenom;
    private String email;
    private Long classeId;
    private String classeNom;
    private boolean degrade; // true si c'est un résultat de secours (fallback)
}