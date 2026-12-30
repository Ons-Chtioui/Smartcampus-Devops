// service/IAbsenceService.java
package com.poly.notesservice.service;

import com.poly.notesservice.dto.AbsenceDTO;
import java.util.List;

public interface IAbsenceService {
    AbsenceDTO saveAbsence(AbsenceDTO dto);
    AbsenceDTO updateAbsence(Long id, AbsenceDTO dto);
    AbsenceDTO justifierAbsence(Long id, String motif);
    void deleteAbsence(Long id);
    List<AbsenceDTO> getAllAbsences();
    List<AbsenceDTO> getAbsencesByEtudiant(Long idEtudiant);
}