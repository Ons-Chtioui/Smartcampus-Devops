// MatiereController.java
package com.poly.scolariteservice.controller;

import com.poly.scolariteservice.dto.MatiereDTO;
import com.poly.scolariteservice.service.IMatiereService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/matieres")
@RequiredArgsConstructor
public class MatiereController {

    private final IMatiereService matiereService;

    @GetMapping
    public ResponseEntity<List<MatiereDTO>> getAll() {
        return ResponseEntity.ok(matiereService.getAllMatieres());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatiereDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(matiereService.getMatiere(id));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ResponseEntity<MatiereDTO> create(@Valid @RequestBody MatiereDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matiereService.saveMatiere(dto));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<MatiereDTO> update(@PathVariable Long id, @Valid @RequestBody MatiereDTO dto) {
        return ResponseEntity.ok(matiereService.updateMatiere(id, dto));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matiereService.deleteMatiere(id);
        return ResponseEntity.noContent().build();
    }
}