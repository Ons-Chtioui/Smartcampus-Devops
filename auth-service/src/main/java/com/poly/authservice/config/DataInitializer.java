// DataInitializer.java
package com.poly.authservice.config;

import com.poly.authservice.entities.AppRole;
import com.poly.authservice.entities.AppUser;
import com.poly.authservice.repository.RoleRepository;
import com.poly.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Initialise la base db_auth au premier démarrage :
 *   - crée les rôles USER et ADMIN s'ils sont absents ;
 *   - crée deux comptes par défaut (admin / ali) s'ils n'existent pas.
 *
 * Idempotent : si les données sont déjà présentes rien n'est modifié.
 * Les mots de passe par défaut doivent être changés après le premier déploiement.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository  roleRepository;
    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // ── 1. Rôles ────────────────────────────────────────────────────────────
        AppRole roleUser  = roleRepository.findById("USER")
                .orElseGet(() -> {
                    log.info("DataInitializer : création du rôle USER");
                    return roleRepository.save(new AppRole("USER"));
                });

        AppRole roleAdmin = roleRepository.findById("ADMIN")
                .orElseGet(() -> {
                    log.info("DataInitializer : création du rôle ADMIN");
                    return roleRepository.save(new AppRole("ADMIN"));
                });

        // ── 2. Compte administrateur ─────────────────────────────────────────────
        if (!userRepository.existsByUsername("admin")) {
            AppUser admin = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@smartcampus.fr")
                    .etudiantId(null)
                    .roles(new ArrayList<>(List.of(roleUser, roleAdmin)))
                    .build();
            userRepository.save(admin);
            log.info("DataInitializer : compte 'admin' créé (rôles : USER, ADMIN)");
        }

        // ── 3. Compte étudiant de démonstration ──────────────────────────────────
        if (!userRepository.existsByUsername("ali")) {
            AppUser ali = AppUser.builder()
                    .username("ali")
                    .password(passwordEncoder.encode("user123"))
                    .email("ali@smartcampus.fr")
                    .etudiantId(1L)
                    .roles(new ArrayList<>(List.of(roleUser)))
                    .build();
            userRepository.save(ali);
            log.info("DataInitializer : compte 'ali' créé (rôle : USER, etudiantId : 1)");
        }
    }
}
