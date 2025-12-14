package com.j2ee.paymentapplication.service;

import com.j2ee.paymentapplication.dto.MoyenPaiementDTO;
import com.j2ee.paymentapplication.enums.TypeMoyenPaiement;
import com.j2ee.paymentapplication.models.CarteBancaire;
import com.j2ee.paymentapplication.models.CompteBancaire;
import com.j2ee.paymentapplication.models.MoyenPaiement;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.CarteBancaireRepository;
import com.j2ee.paymentapplication.repository.CompteBancaireRepository;
import com.j2ee.paymentapplication.repository.MoyenPaiementRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Service
public class MoyenPaiementService {

    private final CarteBancaireRepository carteBancaireRepository;
    private final CompteBancaireRepository compteBancaireRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    public MoyenPaiementService(CarteBancaireRepository carteBancaireRepository,
                                CompteBancaireRepository compteBancaireRepository) {
        this.carteBancaireRepository = carteBancaireRepository;
        this.compteBancaireRepository = compteBancaireRepository;
    }

    // --- Flat version: create a Carte or Compte directly ---

    public void createFromDto(MoyenPaiementDTO dto) {
        Utilisateur user = utilisateurRepository.findById(dto.getUtilisateurId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (dto.getType() == TypeMoyenPaiement.CARTE_BANCAIRE) {
            CarteBancaire carte = new CarteBancaire();
            carte.setNumero(dto.getNumero());
            carte.setCvv(dto.getCvv());
            carte.setDateExpiration(dto.getDateExpiration());
            carte.setDateAjout(LocalDateTime.now());
            carte.setUtilisateur(user);
            carte.setPrincipal(dto.isPrincipal());
            carteBancaireRepository.save(carte);
        } else {
            CompteBancaire compte = new CompteBancaire();
            compte.setIban(dto.getIban());
            compte.setBic(dto.getBic());
            compte.setNomBanque(dto.getNomBanque());
            compte.setTitulaire(dto.getTitulaire());
            compte.setDateAjout(LocalDateTime.now());
            compte.setUtilisateur(user);
            compte.setPrincipal(dto.isPrincipal());
            compteBancaireRepository.save(compte);
        }
    }

    public List<CarteBancaire> getCartesBancairesByUser(Long userId) {
        return carteBancaireRepository.findByUtilisateur_Id(userId);
    }

    public List<CompteBancaire> getComptesBancairesByUser(Long userId) {
        return compteBancaireRepository.findByUtilisateur_Id(userId);
    }

    @Transactional
    public void deleteCarte(Long id) {
        carteBancaireRepository.deleteById(id);
    }

    @Transactional
    public void deleteCompte(Long id) {
        compteBancaireRepository.deleteById(id);
    }

    @Transactional
    public void setCartePrincipale(Long userId, Long carteId) {
        carteBancaireRepository.clearAllPrincipalFlags(userId);
        carteBancaireRepository.setPrincipalFlag(carteId, true);
    }

    @Transactional
    public void setComptePrincipal(Long userId, Long compteId) {
        compteBancaireRepository.clearAllPrincipalFlags(userId);
        compteBancaireRepository.setPrincipalFlag(compteId, true);
    }
}

