package com.j2ee.paymentapplication.controller;


import com.j2ee.paymentapplication.Security.JwtUtil;
import com.j2ee.paymentapplication.dto.ChangePasswordRequest;
import com.j2ee.paymentapplication.dto.UpdateProfileRequest;
import com.j2ee.paymentapplication.dto.UtilisateurDTO;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UtilisateurController(UtilisateurService utilisateurService, JwtUtil jwtUtil) {
        this.utilisateurService = utilisateurService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<Utilisateur> createUser(@RequestBody Utilisateur user) {
        return ResponseEntity.ok(utilisateurService.createUtilisateur(user));
    }

    @GetMapping
    public ResponseEntity<List<Utilisateur>> getAllUsers() {
        return ResponseEntity.ok(utilisateurService.getAllUtilisateurs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurDTO> getUserById(@PathVariable Long id) {
        Utilisateur user = utilisateurService.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        UtilisateurDTO dto = new UtilisateurDTO(
                user.getId(),
                user.getNom(),
                user.getEmail(),
                user.getSolde(),
                user.getDateCreation(),
                user.getRole()
        );

        return ResponseEntity.ok(dto);
    }



    @PutMapping("/{id}")
    public ResponseEntity<Utilisateur> updateUser(
            @PathVariable Long id,
            @RequestBody Utilisateur userDetails) {
        return ResponseEntity.ok(utilisateurService.updateUtilisateur(id, userDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        utilisateurService.deleteUtilisateur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<Utilisateur> getCurrentUserProfile(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token.substring(7)); // assuming Bearer
        Utilisateur user = utilisateurService.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        return ResponseEntity.ok(user);
    }


    @PutMapping("/update-profile")
    public ResponseEntity<Utilisateur> updateProfile(@RequestBody UpdateProfileRequest request,
                                                     @RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token.substring(7));
        Utilisateur user = utilisateurService.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        utilisateurService.save(user);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request,
                                            @RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token.substring(7));
        Utilisateur user = utilisateurService.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getMotDePasse())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Mot de passe actuel incorrect.");
        }
        user.setMotDePasse(passwordEncoder.encode(request.getNewPassword()));
        utilisateurService.save(user);
        return ResponseEntity.ok("Mot de passe mis à jour avec succès.");
    }



}