// IEtudiantService.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.EtudiantDTO;
import java.util.List;

public interface IEtudiantService {
    EtudiantDTO saveEtudiant(EtudiantDTO dto);
    EtudiantDTO updateEtudiant(Long id, EtudiantDTO dto);
    void deleteEtudiant(Long id);
    EtudiantDTO getEtudiant(Long id);
    List<EtudiantDTO> getAllEtudiants();
    List<EtudiantDTO> getEtudiantsByClasse(Long classeId);
    List<EtudiantDTO> searchEtudiants(String keyword);
}