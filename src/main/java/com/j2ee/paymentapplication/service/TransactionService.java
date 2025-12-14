package com.j2ee.paymentapplication.service;

import com.j2ee.paymentapplication.enums.StatutTransaction;
import com.j2ee.paymentapplication.models.Transaction;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.TransactionRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository,
                              UtilisateurRepository utilisateurRepository) {
        this.transactionRepository = transactionRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Créer une nouvelle transaction
    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        // Validation des soldes et autres règles métier
        if (transaction.getExpediteur() == null || transaction.getDestinataire() == null) {
            throw new IllegalArgumentException("L'expéditeur et le destinataire sont obligatoires");
        }

        if (transaction.getMontant() <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }

        transaction.setDate(LocalDateTime.now());
        transaction.setStatut(StatutTransaction.EN_COURS);

        return transactionRepository.save(transaction);
    }

    // Récupérer toutes les transactions
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Récupérer une transaction par son ID
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    // Mettre à jour le statut d'une transaction
    @Transactional
    public Transaction updateTransactionStatus(Long id, StatutTransaction newStatus) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction non trouvée"));

        transaction.setStatut(newStatus);
        return transactionRepository.save(transaction);
    }

    // Annuler une transaction
    @Transactional
    public Transaction cancelTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction non trouvée"));

        if (transaction.getStatut() != StatutTransaction.EN_COURS) {
            throw new IllegalStateException("Seules les transactions en attente peuvent être annulées");
        }

        transaction.setStatut(StatutTransaction.ANNULEE);
        return transactionRepository.save(transaction);
    }

    // Valider et exécuter une transaction
    @Transactional
    public Transaction executeTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction non trouvée"));

        if (transaction.getStatut() != StatutTransaction.EN_COURS) {
            throw new IllegalStateException("Seules les transactions en attente peuvent être exécutées");
        }

        // Ici vous devriez ajouter la logique de transfert des fonds
        // et toute autre logique métier nécessaire

        transaction.setStatut(StatutTransaction.COMPLETE);
        return transactionRepository.save(transaction);

    }

    // Récupérer les transactions d'un utilisateur (expéditeur ou destinataire)
    public List<Transaction> getTransactionsForsender(String email) {
        Utilisateur sender = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return transactionRepository.findByExpediteur(sender);
    }

    // Récupérer les transactions par statut
    public List<Transaction> getTransactionsByStatus(StatutTransaction status) {
        return transactionRepository.findByStatut(status);
    }

    // Vérifier si une référence existe déjà
    public boolean referenceExists(String reference) {
        return transactionRepository.existsByReference(reference);
    }
}

