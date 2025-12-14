package com.j2ee.paymentapplication.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.j2ee.paymentapplication.enums.Role;
import jakarta.persistence.*;
import lombok.*;


import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;



import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "utilisateurs")

public class Utilisateur  implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nom")
    private String Nom;

    // Modifier Email à email (minuscule)
    private String email; // Anciennement "Email"

    @Column(name = "telephone")
    private String Telephone;

    @Column(name = "mot_de_passe")
    private String MotDePasse;

    private Double solde;
    @Column(name = "est_verifie")
    private Boolean EstVerifie;
    @Column(name = "date_creation")
    private LocalDateTime DateCreation;

    @Enumerated(EnumType.STRING)
    private Role role;

        // your existing fields...

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return List.of(() -> role.name()); // or use SimpleGrantedAuthority
        }

        @Override
        public String getUsername() {
            return this.email;
        }

        @Override
        public String getPassword() {
            return this. MotDePasse;
        }

        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return true;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return this.EstVerifie != null && this.EstVerifie;
        }


    @OneToMany(mappedBy = "expediteur")
    private List<Transaction> transactionsEnvoyees;

    // Correction ici - vérifier le nom exact dans l'entité Transaction
    // et remplacer "beneficiaire" par le nom correct
    @OneToMany(mappedBy = "destinataire") // ou le nom correct dans Transaction
    private List<Transaction> transactionsRecues;


    @OneToMany(mappedBy = "utilisateur")
    private List<Notification> notifications;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getDateCreation() {
        return DateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        DateCreation = dateCreation;
    }

    public Boolean getEstVerifie() {
        return EstVerifie;
    }

    public void setEstVerifie(Boolean estVerifie) {
        EstVerifie = estVerifie;
    }

    public Double getSolde() {
        return solde;
    }

    public void setSolde(Double solde) {
        this.solde = solde;
    }

    public String getMotDePasse() {
        return MotDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        MotDePasse = motDePasse;
    }

    public String getTelephone() {
        return Telephone;
    }

    public void setTelephone(String telephone) {
        Telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNom() {
        return Nom;
    }

    public void setNom(String nom) {
        Nom = nom;
    }

    public List<Transaction> getTransactionsEnvoyees() {
        return transactionsEnvoyees;
    }

    public void setTransactionsEnvoyees(List<Transaction> transactionsEnvoyees) {
        this.transactionsEnvoyees = transactionsEnvoyees;
    }

    public List<Transaction> getTransactionsRecues() {
        return transactionsRecues;
    }

    public void setTransactionsRecues(List<Transaction> transactionsRecues) {
        this.transactionsRecues = transactionsRecues;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
    }
}
