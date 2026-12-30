// ClasseServiceImpl.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.ClasseDTO;
import com.poly.scolariteservice.entities.Classe;
import com.poly.scolariteservice.entities.Matiere;
import com.poly.scolariteservice.exception.ResourceNotFoundException;
import com.poly.scolariteservice.mapper.ClasseMapper;
import com.poly.scolariteservice.repository.ClasseRepository;
import com.poly.scolariteservice.repository.MatiereRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ClasseServiceImpl implements IClasseService {

    private final ClasseRepository classeRepository;
    private final MatiereRepository matiereRepository;

    @Override
    public ClasseDTO saveClasse(ClasseDTO dto) {
        Classe classe = ClasseMapper.toEntity(dto);
        classe.setId(null);
        classe.setMatieres(chargerMatieres(dto.getMatiereIds()));
        return ClasseMapper.toDTO(classeRepository.save(classe));
    }

    @Override
    public ClasseDTO updateClasse(Long id, ClasseDTO dto) {
        Classe existing = classeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classe non trouvée avec l'id : " + id));
        existing.setNom(dto.getNom());
        existing.setNiveau(dto.getNiveau());
        existing.setMatieres(chargerMatieres(dto.getMatiereIds()));
        return ClasseMapper.toDTO(classeRepository.save(existing));
    }

    @Override
    public void deleteClasse(Long id) {
        if (!classeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Classe non trouvée avec l'id : " + id);
        }
        classeRepository.deleteById(id);
    }

    @Override
    public ClasseDTO getClasse(Long id) {
        return ClasseMapper.toDTO(classeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classe non trouvée avec l'id : " + id)));
    }

    @Override
    public List<ClasseDTO> getAllClasses() {
        return classeRepository.findAll().stream().map(ClasseMapper::toDTO).toList();
    }

    // Charge les matières depuis la base et vérifie que tous les identifiants existent
    private List<Matiere> chargerMatieres(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return new ArrayList<>();
        List<Long> distincts = ids.stream().distinct().toList();
        List<Matiere> matieres = matiereRepository.findAllById(distincts);
        if (matieres.size() != distincts.size()) {
            throw new ResourceNotFoundException("Une ou plusieurs matières sont introuvables");
        }
        return new ArrayList<>(matieres);
    }
}