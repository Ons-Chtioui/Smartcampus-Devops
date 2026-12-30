// service/AbsenceServiceImpl.java
package com.poly.notesservice.service;

import com.poly.notesservice.dto.AbsenceDTO;
import com.poly.notesservice.entities.Absence;
import com.poly.notesservice.exception.ResourceNotFoundException;
import com.poly.notesservice.mapper.AbsenceMapper;
import com.poly.notesservice.repository.AbsenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbsenceServiceImpl implements IAbsenceService {

    private final AbsenceRepository absenceRepository;
    private final ScolariteLookup scolarite;

    @Override
    public AbsenceDTO saveAbsence(AbsenceDTO dto) {
        scolarite.verifierReferences(dto.getIdEtudiant(), dto.getIdMatiere());
        Absence absence = AbsenceMapper.toEntity(dto);
        absence.setId(null);
        return AbsenceMapper.toDTO(absenceRepository.save(absence));
    }

    @Override
    public AbsenceDTO updateAbsence(Long id, AbsenceDTO dto) {
        Absence existing = trouver(id);
        scolarite.verifierReferences(dto.getIdEtudiant(), dto.getIdMatiere());
        existing.setIdEtudiant(dto.getIdEtudiant());
        existing.setIdMatiere(dto.getIdMatiere());
        if (dto.getDateAbsence() != null) existing.setDateAbsence(dto.getDateAbsence());
        existing.setJustifiee(dto.isJustifiee());
        existing.setMotif(dto.getMotif());
        return AbsenceMapper.toDTO(absenceRepository.save(existing));
    }

    @Override
    public AbsenceDTO justifierAbsence(Long id, String motif) {
        Absence absence = trouver(id);
        absence.setJustifiee(true);
        absence.setMotif(motif);
        return AbsenceMapper.toDTO(absenceRepository.save(absence));
    }

    @Override
    public void deleteAbsence(Long id) {
        if (!absenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Absence non trouvée avec l'id : " + id);
        }
        absenceRepository.deleteById(id);
    }

    @Override
    public List<AbsenceDTO> getAllAbsences() {
        return absenceRepository.findAll().stream().map(AbsenceMapper::toDTO).toList();
    }

    @Override
    public List<AbsenceDTO> getAbsencesByEtudiant(Long idEtudiant) {
        return absenceRepository.findByIdEtudiant(idEtudiant).stream().map(AbsenceMapper::toDTO).toList();
    }

    private Absence trouver(Long id) {
        return absenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Absence non trouvée avec l'id : " + id));
    }
}