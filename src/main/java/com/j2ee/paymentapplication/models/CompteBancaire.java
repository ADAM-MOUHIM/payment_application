package com.j2ee.paymentapplication.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "comptebancaire")
public class CompteBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String iban;
    private String bic;
    private String nomBanque;
    private String titulaire;

    private boolean principal;

    private LocalDateTime dateAjout;
    @Transient
    private Long utilisateurId;
    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
}
