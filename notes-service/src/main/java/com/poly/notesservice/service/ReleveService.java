// service/ReleveService.java
package com.poly.notesservice.service;

import com.poly.notesservice.dto.LigneReleveDTO;
import com.poly.notesservice.dto.ReleveDTO;
import com.poly.notesservice.entities.Note;
import com.poly.notesservice.exception.ResourceNotFoundException;
import com.poly.notesservice.model.Etudiant;
import com.poly.notesservice.model.Matiere;
import com.poly.notesservice.repository.AbsenceRepository;
import com.poly.notesservice.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReleveService {

    private final NoteRepository noteRepository;
    private final AbsenceRepository absenceRepository;
    private final ScolariteLookup scolarite;

    public ReleveDTO getReleve(Long idEtudiant) {
        List<String> avertissements = new ArrayList<>();

        // 1. Appel Feign : fiche étudiant (404 si inexistant, fiche de secours si service en panne)
        Etudiant etudiant = scolarite.etudiant(idEtudiant);
        boolean degrade = etudiant.isDegrade();
        if (degrade) {
            avertissements.add("Fiche étudiant indisponible : le service de scolarité ne répond pas");
        }

        // 2. Base locale : notes groupées par matière
        List<Note> notes = noteRepository.findByIdEtudiant(idEtudiant);
        Map<Long, List<Note>> parMatiere = notes.stream()
                .collect(Collectors.groupingBy(Note::getIdMatiere, LinkedHashMap::new, Collectors.toList()));

        List<LigneReleveDTO> lignes = new ArrayList<>();
        double sommePonderee = 0;
        double sommeCoefficients = 0;
        boolean matiereIndisponible = false;

        for (Map.Entry<Long, List<Note>> entry : parMatiere.entrySet()) {
            // 3. Appel Feign : matière (nom, coefficient)
            Matiere matiere = chargerMatiere(entry.getKey());
            double moyenne = entry.getValue().stream().mapToDouble(Note::getValeur).average().orElse(0);

            lignes.add(LigneReleveDTO.builder()
                    .matiereId(entry.getKey())
                    .matiereNom(matiere.getNom())
                    .coefficient(matiere.getCoefficient())
                    .moyenne(arrondir(moyenne))
                    .nombreNotes(entry.getValue().size())
                    .matiereIndisponible(matiere.isDegrade())
                    .build());

            if (matiere.isDegrade()) {
                matiereIndisponible = true;
            } else {
                sommePonderee += moyenne * matiere.getCoefficient();
                sommeCoefficients += matiere.getCoefficient();
            }
        }

        // Moyenne générale = Σ(moyenne × coefficient) / Σ coefficients (RG4)
        Double moyenneGenerale = null;
        if (matiereIndisponible) {
            degrade = true;
            avertissements.add("Coefficients indisponibles : la moyenne générale ne peut pas être calculée");
        } else if (sommeCoefficients > 0) {
            moyenneGenerale = arrondir(sommePonderee / sommeCoefficients);
        }

        // 4. Base locale : absences
        long total = absenceRepository.countByIdEtudiant(idEtudiant);
        long nonJustifiees = absenceRepository.countByIdEtudiantAndJustifieeFalse(idEtudiant);

        return ReleveDTO.builder()
                .etudiant(etudiant)
                .lignes(lignes)
                .moyenneGenerale(moyenneGenerale)
                .nombreAbsences(total)
                .absencesNonJustifiees(nonJustifiees)
                .modeDegrade(degrade)
                .avertissements(avertissements)
                .build();
    }

    // Une matière supprimée de scolarite ne doit pas faire échouer tout le relevé
    private Matiere chargerMatiere(Long id) {
        try {
            return scolarite.matiere(id);
        } catch (ResourceNotFoundException e) {
            Matiere m = new Matiere();
            m.setId(id);
            m.setNom("Matière introuvable");
            m.setDegrade(true);
            return m;
        }
    }

    private double arrondir(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}