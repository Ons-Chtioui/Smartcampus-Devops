package com.poly.scolariteservice.controller;

import com.poly.scolariteservice.dto.EtudiantDTO;
import com.poly.scolariteservice.service.IEtudiantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/etudiants")
@RequiredArgsConstructor
public class EtudiantController {

    private final IEtudiantService etudiantService;

    // Liste complète : réservée à l'administration
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<EtudiantDTO>> getAll() {
        return ResponseEntity.ok(etudiantService.getAllEtudiants());
    }

    // RG2 : un USER ne lit que sa propre fiche (id demandé = etudiantId du jeton)
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN') or #id == authentication.principal.etudiantId")
    public ResponseEntity<EtudiantDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(etudiantService.getEtudiant(id));
    }

    @GetMapping("/classe/{classeId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<EtudiantDTO>> getByClasse(@PathVariable Long classeId) {
        return ResponseEntity.ok(etudiantService.getEtudiantsByClasse(classeId));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<EtudiantDTO>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(etudiantService.searchEtudiants(keyword));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<EtudiantDTO> create(@Valid @RequestBody EtudiantDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(etudiantService.saveEtudiant(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<EtudiantDTO> update(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
        return ResponseEntity.ok(etudiantService.updateEtudiant(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        etudiantService.deleteEtudiant(id);
        return ResponseEntity.noContent().build();
    }
}