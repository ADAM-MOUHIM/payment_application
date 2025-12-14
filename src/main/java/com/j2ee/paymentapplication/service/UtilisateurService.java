package com.j2ee.paymentapplication.service;

import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;


@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder ;

    @Autowired
    public UtilisateurService(UtilisateurRepository utilisateurRepository,PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Créer un nouvel utilisateur
    @Transactional
    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        // Encoder le mot de passe avant sauvegarde
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        return utilisateurRepository.save(utilisateur);
    }

    // Récupérer tous les utilisateurs
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    // Récupérer un utilisateur par son ID
    public Optional<Utilisateur> getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id);
    }

    // Mettre à jour un utilisateur
    @Transactional
    public Utilisateur updateUtilisateur(Long id, Utilisateur utilisateurDetails) {
        Utilisateur existingUtilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Mise à jour des champs
        if (utilisateurDetails.getNom() != null) {
            existingUtilisateur.setNom(utilisateurDetails.getNom());
        }
        if (utilisateurDetails.getEmail() != null) {
            existingUtilisateur.setEmail(utilisateurDetails.getEmail());
        }
//        if (utilisateurDetails.getMotDePasse() != null) {
//            existingUtilisateur.setMotDePasse(passwordEncoder.encode(utilisateurDetails.getMotDePasse()));
//        }
        // Ajouter d'autres champs à mettre à jour selon votre modèle

        return utilisateurRepository.save(existingUtilisateur);
    }

    // Supprimer un utilisateur
    @Transactional
    public void deleteUtilisateur(Long id) {
        utilisateurRepository.deleteById(id);
    }

    // Trouver un utilisateur par email
    public Optional<Utilisateur> findByEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }

    // Vérifier si un email existe déjà
    public boolean emailExists(String email) {
        return utilisateurRepository.findByEmail(email).isPresent();
    }

    public Optional<Utilisateur> findById(Long id) {
        return utilisateurRepository.findById(id);
    }

    public Utilisateur save(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }
    // Désactiver un utilisateur
    @Transactional
    public void disableUser(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        // Implémentez la logique de désactivation selon votre modèle
        utilisateurRepository.save(utilisateur);
    }
}

