package com.j2ee.paymentapplication.controller;

import com.j2ee.paymentapplication.models.CarteBancaire;
import com.j2ee.paymentapplication.models.CompteBancaire;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.CarteBancaireRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cartes")
public class CarteBancaireController {

    @Autowired
    private CarteBancaireRepository carteRepo;
    @Autowired
    private UtilisateurRepository utilisateurRepo;

    @PostMapping
    public ResponseEntity<?> createCarte(@RequestBody CarteBancaire carte) {
        if (carte.getUtilisateurId() == null) {
            return ResponseEntity.badRequest().body("Missing utilisateurId");
        }

        Utilisateur user = utilisateurRepo.findById(carte.getUtilisateurId())
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

        carte.setUtilisateur(user); // ✅ link the user entity

        return ResponseEntity.ok(carteRepo.save(carte));
    }

    @GetMapping("/utilisateur/{userId}")
    public ResponseEntity<List<CarteBancaire>> getCartesByUser(@PathVariable Long userId) {
        List<CarteBancaire> cartes = carteRepo.findByUtilisateur_Id(userId);
        return ResponseEntity.ok(cartes);
    }
}
