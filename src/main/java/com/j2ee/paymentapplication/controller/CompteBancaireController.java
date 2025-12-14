package com.j2ee.paymentapplication.controller;

import com.j2ee.paymentapplication.models.CompteBancaire;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.CompteBancaireRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comptes")
public class CompteBancaireController {

    @Autowired
    private CompteBancaireRepository compteRepo;
    @Autowired
    private UtilisateurRepository utilisateurRepo;
    @PostMapping
    public ResponseEntity<?> createCompte(@RequestBody CompteBancaire compte) {
        if (compte.getUtilisateurId() == null) {
            return ResponseEntity.badRequest().body("Missing utilisateurId");
        }

        Utilisateur user = utilisateurRepo.findById(compte.getUtilisateurId())
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

        compte.setUtilisateur(user); // ✅ bind real entity

        return ResponseEntity.ok(compteRepo.save(compte));
    }

    @GetMapping("/utilisateur/{userId}")
    public ResponseEntity<List<CompteBancaire>> getComptesByUser(@PathVariable Long userId) {
        List<CompteBancaire> comptes = compteRepo.findByUtilisateur_Id(userId);
        return ResponseEntity.ok(comptes);
    }
}
