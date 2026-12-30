// service/NoteServiceImpl.java
package com.poly.notesservice.service;

import com.poly.notesservice.dto.NoteDTO;
import com.poly.notesservice.entities.Note;
import com.poly.notesservice.exception.ResourceNotFoundException;
import com.poly.notesservice.mapper.NoteMapper;
import com.poly.notesservice.model.Etudiant;
import com.poly.notesservice.model.Matiere;
import com.poly.notesservice.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements INoteService {

    private final NoteRepository noteRepository;
    private final ScolariteLookup scolarite;

    @Override
    public NoteDTO saveNote(NoteDTO dto) {
        scolarite.verifierReferences(dto.getIdEtudiant(), dto.getIdMatiere());
        Note note = NoteMapper.toEntity(dto);
        note.setId(null);
        Note saved = noteRepository.save(note);
        return enrichir(List.of(saved)).get(0);
    }

    @Override
    public NoteDTO updateNote(Long id, NoteDTO dto) {
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'id : " + id));
        scolarite.verifierReferences(dto.getIdEtudiant(), dto.getIdMatiere());
        existing.setIdEtudiant(dto.getIdEtudiant());
        existing.setIdMatiere(dto.getIdMatiere());
        existing.setType(dto.getType());
        existing.setValeur(dto.getValeur());
        if (dto.getDateNote() != null) existing.setDateNote(dto.getDateNote());
        return enrichir(List.of(noteRepository.save(existing))).get(0);
    }

    @Override
    public void deleteNote(Long id) {
        if (!noteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Note non trouvée avec l'id : " + id);
        }
        noteRepository.deleteById(id);
    }

    @Override
    public NoteDTO getNote(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec l'id : " + id));
        return enrichir(List.of(note)).get(0);
    }

    @Override
    public List<NoteDTO> getAllNotes() {
        return enrichir(noteRepository.findAll());
    }

    @Override
    public List<NoteDTO> getNotesByEtudiant(Long idEtudiant) {
        return enrichir(noteRepository.findByIdEtudiant(idEtudiant));
    }

    // Remplit les champs @Transient via Feign (un seul appel par étudiant ou matière distincts)
    private List<NoteDTO> enrichir(List<Note> notes) {
        Map<Long, Etudiant> etudiants = new HashMap<>();
        Map<Long, Matiere> matieres = new HashMap<>();
        return notes.stream().map(n -> {
            n.setEtudiant(etudiants.computeIfAbsent(n.getIdEtudiant(), scolarite::etudiant));
            n.setMatiere(matieres.computeIfAbsent(n.getIdMatiere(), scolarite::matiere));
            return NoteMapper.toDTO(n);
        }).toList();
    }
}