package com.j2ee.paymentapplication.controller;

import com.j2ee.paymentapplication.Security.JwtUtil;
import com.j2ee.paymentapplication.dto.LoginRequest;
import com.j2ee.paymentapplication.dto.AuthResponse;
import com.j2ee.paymentapplication.dto.RegisterRequest;
import com.j2ee.paymentapplication.dto.UserProfileDTO;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;


import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;


    // Use a strong, secret key (can be in application.properties)
    private final Key key = Keys.hmacShaKeyFor("your-256-bit-secret-your-256-bit-secret".getBytes());

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        System.out.println("🔐 Received login request: " + request.getEmail() + " / " + request.getPassword());

        Utilisateur user = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("❌ User not found"));

        System.out.println("🔐 Stored hash: " + user.getMotDePasse());
        System.out.println("🔐 Role: " + user.getRole());

        if (!passwordEncoder.matches(request.getPassword(), user.getMotDePasse())) {
            System.out.println("❌ Invalid password");
            return ResponseEntity.status(401).build(); // Unauthorized
        }

        UserDetails userDetails = new User(
                user.getEmail(),
                user.getMotDePasse(),
                List.of()
        );

        String token = jwtUtil.generateTokenWithUserId(user);
        System.out.println("✅ Login successful. Token: " + token);
        return ResponseEntity.ok(new AuthResponse(token, user.getRole().name()));

    }

    private String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 1 day
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        if (utilisateurRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists.");
        }

        Utilisateur user = Utilisateur.builder()
                .email(request.getEmail())
                .MotDePasse(passwordEncoder.encode(request.getPassword()))
                .Nom(request.getNom())
                .Telephone(request.getTelephone())
                .role(com.j2ee.paymentapplication.enums.Role.USER) // change if needed
                .EstVerifie(true)
                .solde(0.0)
                .DateCreation(java.time.LocalDateTime.now())
                .build();

        utilisateurRepository.save(user);
        return ResponseEntity.ok("✅ User registered successfully.");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String email = authentication.getName(); // this comes from the token
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(new UserProfileDTO(
                user.getId(),
                user.getEmail(),
                user.getNom(),
                user.getTelephone(),
                user.getSolde(),
                user.getRole().name()
        ));

    }

}
