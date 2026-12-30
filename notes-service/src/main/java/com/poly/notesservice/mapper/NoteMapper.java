// mapper/NoteMapper.java
package com.poly.notesservice.mapper;

import com.poly.notesservice.dto.NoteDTO;
import com.poly.notesservice.entities.Note;
import java.time.LocalDate;

public class NoteMapper {

    public static NoteDTO toDTO(Note n) {
        if (n == null) return null;
        NoteDTO dto = NoteDTO.builder()
                .id(n.getId())
                .idEtudiant(n.getIdEtudiant())
                .idMatiere(n.getIdMatiere())
                .type(n.getType())
                .valeur(n.getValeur())
                .dateNote(n.getDateNote())
                .build();
        // Données enrichies par Feign (champs @Transient)
        if (n.getEtudiant() != null) {
            String prenom = n.getEtudiant().getPrenom();
            dto.setEtudiantNom((prenom == null ? "" : prenom + " ") + n.getEtudiant().getNom());
        }
        if (n.getMatiere() != null) {
            dto.setMatiereNom(n.getMatiere().getNom());
        }
        return dto;
    }

    public static Note toEntity(NoteDTO dto) {
        if (dto == null) return null;
        return Note.builder()
                .id(dto.getId())
                .idEtudiant(dto.getIdEtudiant())
                .idMatiere(dto.getIdMatiere())
                .type(dto.getType())
                .valeur(dto.getValeur())
                .dateNote(dto.getDateNote() != null ? dto.getDateNote() : LocalDate.now())
                .build();
    }
}