// IMatiereService.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.MatiereDTO;
import java.util.List;

public interface IMatiereService {
    MatiereDTO saveMatiere(MatiereDTO dto);
    MatiereDTO updateMatiere(Long id, MatiereDTO dto);
    void deleteMatiere(Long id);
    MatiereDTO getMatiere(Long id);
    List<MatiereDTO> getAllMatieres();
}