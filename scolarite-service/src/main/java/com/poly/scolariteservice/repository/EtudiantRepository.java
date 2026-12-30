// EtudiantRepository.java
package com.poly.scolariteservice.repository;

import com.poly.scolariteservice.entities.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // Requête dérivée : navigation par association (classe.id)
    List<Etudiant> findByClasseId(Long classeId);

    // Requête dérivée : recherche insensible à la casse sur nom ou prénom
    List<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}