// controller/ReleveController.java
package com.poly.notesservice.controller;

import com.poly.notesservice.dto.ReleveDTO;
import com.poly.notesservice.service.ReleveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/releves")
@RequiredArgsConstructor
public class ReleveController {

    private final ReleveService releveService;

    @GetMapping("/{idEtudiant}")
    @PreAuthorize("hasAuthority('ADMIN') or #idEtudiant == authentication.principal.etudiantId")
    public ResponseEntity<ReleveDTO> getReleve(@PathVariable Long idEtudiant) {
        return ResponseEntity.ok(releveService.getReleve(idEtudiant));
    }
}