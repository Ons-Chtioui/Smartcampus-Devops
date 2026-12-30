// AppUser.java
package com.poly.authservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // toujours haché en BCrypt

    private String email;

    // Référence par identifiant vers Etudiant (scolarite-service), null pour un ADMIN
    private Long etudiantId;

    // EAGER : les rôles sont lus hors transaction par UserDetailsService (voir TP2)
    @ManyToMany(fetch = FetchType.EAGER)
    private List<AppRole> roles;
}