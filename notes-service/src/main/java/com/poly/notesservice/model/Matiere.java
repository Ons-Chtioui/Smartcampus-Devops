package com.poly.notesservice.model;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Matiere {
    private Long id;
    private String nom;
    private double coefficient;
    private int credits;
    private String enseignant;
    private boolean degrade;
}