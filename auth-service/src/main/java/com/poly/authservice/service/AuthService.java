// AuthService.java
package com.poly.authservice.service;

import com.poly.authservice.dto.AuthResponse;
import com.poly.authservice.dto.LoginRequest;
import com.poly.authservice.dto.RegisterRequest;
import com.poly.authservice.entities.AppRole;
import com.poly.authservice.entities.AppUser;
import com.poly.authservice.exception.UsernameAlreadyExistsException;
import com.poly.authservice.repository.RoleRepository;
import com.poly.authservice.repository.UserRepository;
import com.poly.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        // Lève une AuthenticationException si les identifiants sont faux
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // L'objet Authentication ne contient pas l'etudiantId : on relit l'utilisateur
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        return buildResponse(user);
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException("Ce nom d'utilisateur existe déjà");
        }

        AppRole roleUser = roleRepository.findById("USER")
                .orElseThrow(() -> new IllegalStateException("Rôle USER absent de la base"));

        // Une inscription crée toujours un compte USER, sans lien étudiant (voir remarque)
        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .roles(new ArrayList<>(List.of(roleUser)))
                .build();

        return buildResponse(userRepository.save(user));
    }

    private AuthResponse buildResponse(AppUser user) {
        List<String> roles = user.getRoles().stream().map(AppRole::getNom).toList();
        String token = jwtService.generateToken(user.getUsername(), roles, user.getEtudiantId());
        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .roles(roles)
                .etudiantId(user.getEtudiantId())
                .build();
    }
}