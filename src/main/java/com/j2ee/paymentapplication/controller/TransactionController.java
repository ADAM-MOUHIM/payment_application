package com.j2ee.paymentapplication.controller;

import com.j2ee.paymentapplication.dto.TransactionDTO;
import com.j2ee.paymentapplication.dto.TransactionRequest;
import com.j2ee.paymentapplication.enums.StatutTransaction;
import com.j2ee.paymentapplication.models.Transaction;
import com.j2ee.paymentapplication.models.Utilisateur;
import com.j2ee.paymentapplication.repository.TransactionRepository;
import com.j2ee.paymentapplication.repository.UtilisateurRepository;
import com.j2ee.paymentapplication.service.NotificationService;
import com.j2ee.paymentapplication.service.TransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService transactionService;

    private final NotificationService notificationService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    public TransactionController(TransactionService transactionService, NotificationService notificationService) {
        this.transactionService = transactionService;
        this.notificationService = notificationService;

    }

    @PostMapping("/transactions")
    @Transactional
    public ResponseEntity<?> createTransaction(@RequestBody TransactionRequest request, Authentication authentication) {
        System.out.println("📥 Received transaction request");

        String senderEmail = authentication.getName();
        System.out.println("🔑 Authenticated sender: " + senderEmail);

        Utilisateur sender = utilisateurRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new RuntimeException("❌ Sender not found"));

        Utilisateur recipient = utilisateurRepository.findByEmail(request.getRecipientEmail())
                .orElseThrow(() -> new RuntimeException("❌ Recipient not found"));

        System.out.println("📦 Creating transaction object");

        Transaction transaction = Transaction.builder()
                .expediteur(sender)
                .destinataire(recipient)
                .montant(request.getAmount())
                .date(LocalDateTime.now())
                .statut(StatutTransaction.COMPLETE)
                .reference(UUID.randomUUID().toString())
                .description("Manual transaction")
                .build();

        try {
            System.out.println("💾 Trying to save transaction...");
            transactionRepository.save(transaction);
            notificationService.createNotification(
                    sender,
                    "💸 Transaction de " + request.getAmount() + " MAD effectuée le " + LocalDateTime.now()
            );
            System.out.println("✅ Transaction saved: " + transaction.getReference());
            return ResponseEntity.ok("✅ Transaction saved");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("❌ Failed to save transaction");
        }
    }




    @GetMapping("/transactions/mine")
    public ResponseEntity<List<TransactionDTO>> getMyTransactions(Authentication authentication) {
        String email = authentication.getName();
        List<Transaction> transactions = transactionService.getTransactionsForsender(email);

        Utilisateur sender = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));


        List<TransactionDTO> dtos = transactions.stream().map(tx -> new TransactionDTO(
                tx.getDestinataire().getEmail(), // ✅ Use actual method name
                tx.getMontant(),
                tx.getDate() // ✅ use correct getter for date field
        )).toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Transaction>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }

    @PutMapping("/{id}/statut")
    public ResponseEntity<Transaction> updateStatus(
            @PathVariable Long id,
            @RequestParam String newStatutTransaction) {
            StatutTransaction statut = StatutTransaction.valueOf(newStatutTransaction.toUpperCase());
            return ResponseEntity.ok(transactionService.updateTransactionStatus(id, statut));
    }


}
