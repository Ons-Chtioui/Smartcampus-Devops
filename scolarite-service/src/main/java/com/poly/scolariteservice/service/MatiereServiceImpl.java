// MatiereServiceImpl.java
package com.poly.scolariteservice.service;

import com.poly.scolariteservice.dto.MatiereDTO;
import com.poly.scolariteservice.entities.Matiere;
import com.poly.scolariteservice.exception.ResourceNotFoundException;
import com.poly.scolariteservice.mapper.MatiereMapper;
import com.poly.scolariteservice.repository.MatiereRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MatiereServiceImpl implements IMatiereService {

    private final MatiereRepository matiereRepository;

    @Override
    public MatiereDTO saveMatiere(MatiereDTO dto) {
        Matiere matiere = MatiereMapper.toEntity(dto);
        matiere.setId(null); // création : l'identifiant est généré par la base
        return MatiereMapper.toDTO(matiereRepository.save(matiere));
    }

    @Override
    public MatiereDTO updateMatiere(Long id, MatiereDTO dto) {
        Matiere existing = matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière non trouvée avec l'id : " + id));
        existing.setNom(dto.getNom());
        existing.setCoefficient(dto.getCoefficient());
        existing.setCredits(dto.getCredits());
        existing.setEnseignant(dto.getEnseignant());
        return MatiereMapper.toDTO(matiereRepository.save(existing));
    }

    @Override
    public void deleteMatiere(Long id) {
        if (!matiereRepository.existsById(id)) {
            throw new ResourceNotFoundException("Matière non trouvée avec l'id : " + id);
        }
        matiereRepository.deleteById(id);
    }

    @Override
    public MatiereDTO getMatiere(Long id) {
        return MatiereMapper.toDTO(matiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière non trouvée avec l'id : " + id)));
    }

    @Override
    public List<MatiereDTO> getAllMatieres() {
        return matiereRepository.findAll().stream().map(MatiereMapper::toDTO).toList();
    }
}