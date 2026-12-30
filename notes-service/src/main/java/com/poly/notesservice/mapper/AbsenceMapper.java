// mapper/AbsenceMapper.java
package com.poly.notesservice.mapper;

import com.poly.notesservice.dto.AbsenceDTO;
import com.poly.notesservice.entities.Absence;
import java.time.LocalDate;

public class AbsenceMapper {

    public static AbsenceDTO toDTO(Absence a) {
        if (a == null) return null;
        return AbsenceDTO.builder()
                .id(a.getId())
                .idEtudiant(a.getIdEtudiant())
                .idMatiere(a.getIdMatiere())
                .dateAbsence(a.getDateAbsence())
                .justifiee(a.isJustifiee())
                .motif(a.getMotif())
                .build();
    }

    public static Absence toEntity(AbsenceDTO dto) {
        if (dto == null) return null;
        return Absence.builder()
                .id(dto.getId())
                .idEtudiant(dto.getIdEtudiant())
                .idMatiere(dto.getIdMatiere())
                .dateAbsence(dto.getDateAbsence() != null ? dto.getDateAbsence() : LocalDate.now())
                .justifiee(dto.isJustifiee())
                .motif(dto.getMotif())
                .build();
    }
}