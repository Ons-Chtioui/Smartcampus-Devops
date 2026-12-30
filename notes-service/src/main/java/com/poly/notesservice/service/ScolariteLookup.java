// service/ScolariteLookup.java
package com.poly.notesservice.service;

import com.poly.notesservice.exception.ResourceNotFoundException;
import com.poly.notesservice.exception.ServiceIndisponibleException;
import com.poly.notesservice.feign.EtudiantRestClient;
import com.poly.notesservice.feign.MatiereRestClient;
import com.poly.notesservice.model.Etudiant;
import com.poly.notesservice.model.Matiere;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Point d'accès unique à scolarite-service : traduit les erreurs Feign en exceptions métier
@Component
@RequiredArgsConstructor
public class ScolariteLookup {

    private final EtudiantRestClient etudiantClient;
    private final MatiereRestClient matiereClient;

    public Etudiant etudiant(Long id) {
        try {
            return etudiantClient.findEtudiantById(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Étudiant non trouvé avec l'id : " + id);
        }
    }

    public Matiere matiere(Long id) {
        try {
            return matiereClient.findMatiereById(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Matière non trouvée avec l'id : " + id);
        }
    }

    // Avant d'écrire une note ou une absence : l'étudiant et la matière existent-ils ?
    public void verifierReferences(Long idEtudiant, Long idMatiere) {
        Etudiant e = etudiant(idEtudiant);
        Matiere m = matiere(idMatiere);
        if (e.isDegrade() || m.isDegrade()) {
            throw new ServiceIndisponibleException(
                    "Vérification impossible : le service de scolarité est indisponible");
        }
    }
}