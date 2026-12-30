// controller/AbsenceController.java
package com.poly.notesservice.controller;
import com.poly.notesservice.dto.AbsenceDTO;
import com.poly.notesservice.service.IAbsenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/absences")
@RequiredArgsConstructor
public class AbsenceController {

    private final IAbsenceService absenceService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<AbsenceDTO>> getAll() {
        return ResponseEntity.ok(absenceService.getAllAbsences());
    }

    @GetMapping("/etudiant/{idEtudiant}")
    @PreAuthorize("hasAuthority('ADMIN') or #idEtudiant == authentication.principal.etudiantId")
    public ResponseEntity<List<AbsenceDTO>> getByEtudiant(@PathVariable Long idEtudiant) {
        return ResponseEntity.ok(absenceService.getAbsencesByEtudiant(idEtudiant));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<AbsenceDTO> create(@Valid @RequestBody AbsenceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(absenceService.saveAbsence(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<AbsenceDTO> update(@PathVariable Long id, @Valid @RequestBody AbsenceDTO dto) {
        return ResponseEntity.ok(absenceService.updateAbsence(id, dto));
    }

    @PutMapping("/{id}/justifier")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<AbsenceDTO> justifier(@PathVariable Long id, @RequestParam String motif) {
        return ResponseEntity.ok(absenceService.justifierAbsence(id, motif));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        absenceService.deleteAbsence(id);
        return ResponseEntity.noContent().build();
    }
}