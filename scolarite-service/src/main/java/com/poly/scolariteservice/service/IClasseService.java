// IClasseService.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.ClasseDTO;
import java.util.List;

public interface IClasseService {
    ClasseDTO saveClasse(ClasseDTO dto);
    ClasseDTO updateClasse(Long id, ClasseDTO dto);
    void deleteClasse(Long id);
    ClasseDTO getClasse(Long id);
    List<ClasseDTO> getAllClasses();
}