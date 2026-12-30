// ClasseMapper.java
package com.poly.scolariteservice.mapper;

import com.poly.scolariteservice.dto.ClasseDTO;
import com.poly.scolariteservice.entities.Classe;
import com.poly.scolariteservice.entities.Matiere;

public class ClasseMapper {

    public static ClasseDTO toDTO(Classe c) {
        if (c == null) return null;
        return ClasseDTO.builder()
                .id(c.getId())
                .nom(c.getNom())
                .niveau(c.getNiveau())
                .matiereIds(c.getMatieres().stream().map(Matiere::getId).toList())
                .build();
    }

    // Les matières ne sont pas reconstruites ici : le Service les charge depuis la base
    public static Classe toEntity(ClasseDTO dto) {
        if (dto == null) return null;
        return Classe.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .niveau(dto.getNiveau())
                .build();
    }
}