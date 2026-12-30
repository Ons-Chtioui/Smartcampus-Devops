// RoleRepository.java
package com.poly.authservice.repository;

import com.poly.authservice.entities.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<AppRole, String> {
}