package com.j2ee.paymentapplication.controller;

import com.j2ee.paymentapplication.dto.MoyenPaiementDTO;
import com.j2ee.paymentapplication.enums.TypeMoyenPaiement;
import com.j2ee.paymentapplication.models.CarteBancaire;
import com.j2ee.paymentapplication.models.CompteBancaire;
import com.j2ee.paymentapplication.models.MoyenPaiement;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.Security.JwtUtil;
import com.j2ee.paymentapplication.repository.CarteBancaireRepository;
import com.j2ee.paymentapplication.repository.CompteBancaireRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import com.j2ee.paymentapplication.service.MoyenPaiementService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/moyens-paiement")
public class MoyenPaiementController {


    private final MoyenPaiementService moyenPaiementService;

    private CarteBancaireRepository carteRepo;

    private CompteBancaireRepository compteRepo;
    private UtilisateurRepository utilRepo;


    @Autowired
    public MoyenPaiementController(MoyenPaiementService moyenPaiementService ,CarteBancaireRepository carteRepo
     , CompteBancaireRepository compteRepo, UtilisateurRepository utilRepo) {
        this.moyenPaiementService = moyenPaiementService;
        this.carteRepo = carteRepo;
        this.compteRepo = compteRepo;
        this.utilRepo = utilRepo;
    }

    @PostMapping("/api/moyens-paiement/cartes")
    public ResponseEntity<CarteBancaire> createCarte(@RequestBody CarteBancaire carte) {
        return ResponseEntity.ok(carteRepo.save(carte));
    }

    // CompteBancaireController.java
    @PostMapping("/api/moyens-paiement/comptes")
    public ResponseEntity<CompteBancaire> createCompte(@RequestBody CompteBancaire compte) {
        return ResponseEntity.ok(compteRepo.save(compte));
    }


    @GetMapping("/utilisateur/{userId}/cartes")
    public List<CarteBancaire> getByUser(@PathVariable Long userId) {
        return carteRepo.findByUtilisateur_Id(userId);
    }

    @GetMapping("/utilisateur/{userId}/comptes")
    public ResponseEntity<List<CompteBancaire>> getComptesByUser(@PathVariable Long userId) {
        List<CompteBancaire> comptes = compteRepo.findByUtilisateur_Id(userId);
        return ResponseEntity.ok(comptes);
    }
}