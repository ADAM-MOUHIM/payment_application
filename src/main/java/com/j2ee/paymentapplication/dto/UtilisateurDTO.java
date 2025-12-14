package com.j2ee.paymentapplication.dto;

import com.j2ee.paymentapplication.enums.Role;
import java.time.LocalDateTime;

public class UtilisateurDTO {
    private Long id;
    private String nom;
    private String email;
    private Double solde;
    private LocalDateTime dateCreation;
    private Role role;

    // ✅ Constructors
    public UtilisateurDTO() {}

    public UtilisateurDTO(Long id, String nom, String email, Double solde, LocalDateTime dateCreation, Role role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.role = role;
    }

    // ✅ Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Double getSolde() { return solde; }
    public void setSolde(Double solde) { this.solde = solde; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
