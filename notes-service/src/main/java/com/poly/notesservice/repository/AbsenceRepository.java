// repository/AbsenceRepository.java
package com.poly.notesservice.repository;

import com.poly.notesservice.entities.Absence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {
    List<Absence> findByIdEtudiant(Long idEtudiant);
    long countByIdEtudiant(Long idEtudiant);
    long countByIdEtudiantAndJustifieeFalse(Long idEtudiant);
}