// EtudiantMapper.java
package com.poly.scolariteservice.mapper;

import com.poly.scolariteservice.dto.EtudiantDTO;
import com.poly.scolariteservice.entities.Etudiant;

public class EtudiantMapper {

    public static EtudiantDTO toDTO(Etudiant e) {
        if (e == null) return null;
        EtudiantDTO dto = EtudiantDTO.builder()
                .id(e.getId())
                .cin(e.getCin())
                .nom(e.getNom())
                .prenom(e.getPrenom())
                .email(e.getEmail())
                .build();
        if (e.getClasse() != null) {
            dto.setClasseId(e.getClasse().getId());
            dto.setClasseNom(e.getClasse().getNom());
        }
        return dto;
    }

    // La classe est associée par le Service après vérification en base
    public static Etudiant toEntity(EtudiantDTO dto) {
        if (dto == null) return null;
        return Etudiant.builder()
                .id(dto.getId())
                .cin(dto.getCin())
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .email(dto.getEmail())
                .build();
    }
}