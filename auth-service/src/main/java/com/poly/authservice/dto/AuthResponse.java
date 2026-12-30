// AuthResponse.java
package com.poly.authservice.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private List<String> roles;
    private Long etudiantId;
}