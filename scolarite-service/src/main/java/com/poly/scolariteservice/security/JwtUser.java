// security/JwtUser.java
package com.poly.scolariteservice.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.security.Principal;

@Getter
@AllArgsConstructor
public class JwtUser implements Principal {
    private final String username;
    private final Long etudiantId; // null pour un ADMIN

    @Override
    public String getName() {
        return username;
    }
}