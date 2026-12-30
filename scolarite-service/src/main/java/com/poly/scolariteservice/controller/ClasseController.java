// ClasseController.java
package com.poly.scolariteservice.controller;

import com.poly.scolariteservice.dto.ClasseDTO;
import com.poly.scolariteservice.service.IClasseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClasseController {

    private final IClasseService classeService;

    @GetMapping
    public ResponseEntity<List<ClasseDTO>> getAll() {
        return ResponseEntity.ok(classeService.getAllClasses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClasseDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(classeService.getClasse(id));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ResponseEntity<ClasseDTO> create(@Valid @RequestBody ClasseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(classeService.saveClasse(dto));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ClasseDTO> update(@PathVariable Long id, @Valid @RequestBody ClasseDTO dto) {
        return ResponseEntity.ok(classeService.updateClasse(id, dto));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classeService.deleteClasse(id);
        return ResponseEntity.noContent().build();
    }
}