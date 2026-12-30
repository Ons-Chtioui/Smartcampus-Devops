// AppRole.java
package com.poly.authservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AppRole {
    @Id
    private String nom; // "USER" ou "ADMIN", sans préfixe ROLE_
}