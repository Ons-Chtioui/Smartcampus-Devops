// tools/CampusAgentTools.java
package com.poly.agentservice.tools;

import com.poly.agentservice.feign.NotesRestClient;
import com.poly.agentservice.feign.ScolariteRestClient;
import com.poly.agentservice.security.JwtUser;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class CampusAgentTools {

    private final ScolariteRestClient scolariteClient;
    private final NotesRestClient notesClient;

    // ---------- Outil 1 : appelle scolarite-service ----------
    @Tool(description = "Récupère la fiche d'un étudiant : nom, prénom, email, CIN et classe. "
            + "Un étudiant connecté obtient sa propre fiche. Un administrateur doit préciser l'identifiant.")
    public Object consulterFicheEtudiant(
            @ToolParam(description = "Identifiant numérique de l'étudiant. Réservé aux administrateurs. "
                    + "À omettre pour un étudiant.", required = false) Long etudiantId) {
        return executer(etudiantId, scolariteClient::getEtudiantById);
    }

    // ---------- Outil 2 : appelle notes-service ----------
    @Tool(description = "Liste toutes les notes d'un étudiant (matière, type DS/TP/EXAMEN, valeur sur 20, date). "
            + "Un étudiant connecté obtient ses propres notes. Un administrateur doit préciser l'identifiant.")
    public Object consulterNotes(
            @ToolParam(description = "Identifiant numérique de l'étudiant. Réservé aux administrateurs. "
                    + "À omettre pour un étudiant.", required = false) Long etudiantId) {
        return executer(etudiantId, notesClient::getNotesByEtudiant);
    }

    // ---------- Outil 3 : appelle notes-service (relevé agrégé) ----------
    @Tool(description = "Donne le relevé complet d'un étudiant : moyenne par matière avec coefficient, "
            + "moyenne générale officielle, nombre d'absences et absences non justifiées. "
            + "À utiliser pour toute question sur la moyenne générale ou les absences.")
    public Object consulterReleve(
            @ToolParam(description = "Identifiant numérique de l'étudiant. Réservé aux administrateurs. "
                    + "À omettre pour un étudiant.", required = false) Long etudiantId) {
        return executer(etudiantId, notesClient::getReleve);
    }

    // ---------- Outil 4 : calcul déterministe, sans appel réseau ----------
    @Tool(description = "Calcule de façon exacte une moyenne pondérée à partir d'une liste de notes sur 20 "
            + "et d'une liste de coefficients de même taille. À utiliser pour tout calcul ou toute simulation "
            + "de moyenne : ne jamais calculer de tête.")
    public Object calculerMoyennePonderee(
            @ToolParam(description = "Liste des notes sur 20, par exemple 12.5, 15 et 9") List<Double> notes,
            @ToolParam(description = "Liste des coefficients, dans le même ordre que les notes") List<Double> coefficients) {

        if (notes == null || coefficients == null || notes.isEmpty() || notes.size() != coefficients.size()) {
            return Map.of("erreur", "Il faut autant de coefficients que de notes, et au moins une note.");
        }
        double somme = 0;
        double sommeCoefficients = 0;
        for (int i = 0; i < notes.size(); i++) {
            double note = notes.get(i);
            double coef = coefficients.get(i);
            if (note < 0 || note > 20 || coef <= 0) {
                return Map.of("erreur", "Chaque note doit être entre 0 et 20 et chaque coefficient positif.");
            }
            somme += note * coef;
            sommeCoefficients += coef;
        }
        return Math.round(somme / sommeCoefficients * 100.0) / 100.0;
    }

    // ================= Méthodes internes =================

    // Identité lue dans le JWT (rempli par JwtAuthenticationFilter), jamais dans le prompt
    private Long resoudreEtudiantId(Long demande) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof JwtUser user)) {
            throw new AccessDeniedException("Utilisateur non authentifié");
        }
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"));

        if (admin) {
            if (demande == null) {
                throw new IllegalArgumentException("Précisez l'identifiant de l'étudiant concerné.");
            }
            return demande;
        }
        if (user.getEtudiantId() == null) {
            throw new IllegalStateException("Ce compte n'est rattaché à aucun étudiant.");
        }
        // RG2 : un étudiant ne consulte que ses propres données
        if (demande != null && !demande.equals(user.getEtudiantId())) {
            throw new AccessDeniedException("Un étudiant ne peut consulter que ses propres données.");
        }
        return user.getEtudiantId();
    }

    // Exécute l'appel Feign et traduit chaque erreur en message exploitable par le modèle
    private Object executer(Long etudiantIdDemande, Function<Long, Object> appel) {
        try {
            return appel.apply(resoudreEtudiantId(etudiantIdDemande));
        } catch (AccessDeniedException | FeignException.Forbidden e) {
            return Map.of("erreur", "Accès refusé : un étudiant ne peut consulter que ses propres données.");
        } catch (FeignException.NotFound e) {
            return Map.of("erreur", "Aucun étudiant ne correspond à cet identifiant.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Map.of("erreur", e.getMessage());
        } catch (Exception e) {
            return Map.of("erreur", "Le service demandé est momentanément indisponible. Réessayez plus tard.");
        }
    }
}