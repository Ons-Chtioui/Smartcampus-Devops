// service/INoteService.java
package com.poly.notesservice.service;

import com.poly.notesservice.dto.NoteDTO;
import java.util.List;

public interface INoteService {
    NoteDTO saveNote(NoteDTO dto);
    NoteDTO updateNote(Long id, NoteDTO dto);
    void deleteNote(Long id);
    NoteDTO getNote(Long id);
    List<NoteDTO> getAllNotes();
    List<NoteDTO> getNotesByEtudiant(Long idEtudiant);
}