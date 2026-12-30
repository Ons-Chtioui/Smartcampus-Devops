// controller/NoteController.java
package com.poly.notesservice.controller;

import com.poly.notesservice.dto.NoteDTO;
import com.poly.notesservice.service.INoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final INoteService noteService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<NoteDTO>> getAll() {
        return ResponseEntity.ok(noteService.getAllNotes());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<NoteDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getNote(id));
    }

    // RG2 : ADMIN, ou l'étudiant lui-même
    @GetMapping("/etudiant/{idEtudiant}")
    @PreAuthorize("hasAuthority('ADMIN') or #idEtudiant == authentication.principal.etudiantId")
    public ResponseEntity<List<NoteDTO>> getByEtudiant(@PathVariable Long idEtudiant) {
        return ResponseEntity.ok(noteService.getNotesByEtudiant(idEtudiant));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<NoteDTO> create(@Valid @RequestBody NoteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.saveNote(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<NoteDTO> update(@PathVariable Long id, @Valid @RequestBody NoteDTO dto) {
        return ResponseEntity.ok(noteService.updateNote(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
}