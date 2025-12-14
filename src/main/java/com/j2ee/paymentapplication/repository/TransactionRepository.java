package com.j2ee.paymentapplication.repository;

import com.j2ee.paymentapplication.enums.StatutTransaction;
import com.j2ee.paymentapplication.models.Transaction;
import com.j2ee.paymentapplication.models.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByExpediteurOrDestinataire(Utilisateur expediteur, Utilisateur destinataire);
    List<Transaction> findByStatut(StatutTransaction statut);
    List<Transaction> findByExpediteur(Utilisateur expediteur);



    boolean existsByReference(String reference);
}
