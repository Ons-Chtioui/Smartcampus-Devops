// EtudiantServiceImpl.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.EtudiantDTO;
import com.poly.scolariteservice.entities.Classe;
import com.poly.scolariteservice.entities.Etudiant;
import com.poly.scolariteservice.exception.ResourceNotFoundException;
import com.poly.scolariteservice.mapper.EtudiantMapper;
import com.poly.scolariteservice.repository.ClasseRepository;
import com.poly.scolariteservice.repository.EtudiantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class EtudiantServiceImpl implements IEtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final ClasseRepository classeRepository;

    @Override
    public EtudiantDTO saveEtudiant(EtudiantDTO dto) {
        Etudiant etudiant = EtudiantMapper.toEntity(dto);  // 1. DTO -> Entité
        etudiant.setId(null);
        etudiant.setClasse(chargerClasse(dto.getClasseId())); // 2. association vérifiée en base
        return EtudiantMapper.toDTO(etudiantRepository.save(etudiant)); // 3. Entité -> DTO
    }

    @Override
    public EtudiantDTO updateEtudiant(Long id, EtudiantDTO dto) {
        Etudiant existing = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant non trouvé avec l'id : " + id));
        existing.setCin(dto.getCin());
        existing.setNom(dto.getNom());
        existing.setPrenom(dto.getPrenom());
        existing.setEmail(dto.getEmail());
        existing.setClasse(chargerClasse(dto.getClasseId()));
        return EtudiantMapper.toDTO(etudiantRepository.save(existing));
    }

    @Override
    public void deleteEtudiant(Long id) {
        if (!etudiantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Étudiant non trouvé avec l'id : " + id);
        }
        etudiantRepository.deleteById(id);
    }

    @Override
    public EtudiantDTO getEtudiant(Long id) {
        return EtudiantMapper.toDTO(etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant non trouvé avec l'id : " + id)));
    }

    @Override
    public List<EtudiantDTO> getAllEtudiants() {
        return etudiantRepository.findAll().stream().map(EtudiantMapper::toDTO).toList();
    }

    @Override
    public List<EtudiantDTO> getEtudiantsByClasse(Long classeId) {
        return etudiantRepository.findByClasseId(classeId).stream().map(EtudiantMapper::toDTO).toList();
    }

    @Override
    public List<EtudiantDTO> searchEtudiants(String keyword) {
        return etudiantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(keyword, keyword)
                .stream().map(EtudiantMapper::toDTO).toList();
    }

    // Retourne null si aucune classe n'est précisée, sinon vérifie qu'elle existe
    private Classe chargerClasse(Long classeId) {
        if (classeId == null) return null;
        return classeRepository.findById(classeId)
                .orElseThrow(() -> new ResourceNotFoundException("Classe non trouvée avec l'id : " + classeId));
    }
}