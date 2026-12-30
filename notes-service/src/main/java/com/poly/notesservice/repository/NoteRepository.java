// repository/NoteRepository.java
package com.poly.notesservice.repository;

import com.poly.notesservice.entities.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByIdEtudiant(Long idEtudiant);
}