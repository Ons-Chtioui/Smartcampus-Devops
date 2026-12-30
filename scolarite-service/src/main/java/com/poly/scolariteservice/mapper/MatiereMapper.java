// MatiereMapper.java
package com.poly.scolariteservice.mapper;

import com.poly.scolariteservice.dto.MatiereDTO;
import com.poly.scolariteservice.entities.Matiere;

public class MatiereMapper {

    public static MatiereDTO toDTO(Matiere m) {
        if (m == null) return null;
        return MatiereDTO.builder()
                .id(m.getId())
                .nom(m.getNom())
                .coefficient(m.getCoefficient())
                .credits(m.getCredits())
                .enseignant(m.getEnseignant())
                .build();
    }

    public static Matiere toEntity(MatiereDTO dto) {
        if (dto == null) return null;
        return Matiere.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .coefficient(dto.getCoefficient())
                .credits(dto.getCredits())
                .enseignant(dto.getEnseignant())
                .build();
    }
}