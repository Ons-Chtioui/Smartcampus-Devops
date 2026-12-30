// ClasseRepository.java
package com.poly.scolariteservice.repository;

import com.poly.scolariteservice.entities.Classe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClasseRepository extends JpaRepository<Classe, Long> {
}