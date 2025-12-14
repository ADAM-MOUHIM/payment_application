package com.j2ee.paymentapplication.models;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.j2ee.paymentapplication.enums.TypeMoyenPaiement;
import jakarta.persistence.*;

import java.time.LocalDateTime;


@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CarteBancaire.class, name = "CARTE_BANCAIRE"),
        @JsonSubTypes.Type(value = CompteBancaire.class, name = "COMPTE_BANCAIRE")
})



@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "moyenpaiement")

public abstract class MoyenPaiement {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private TypeMoyenPaiement type;

        private Boolean Principal;
        private LocalDateTime dateAjout;

        @ManyToOne
        @JoinColumn(name = "utilisateur_id")
        private Utilisateur utilisateur;

        public Long getId() {
                return id;
        }

        public void setId(Long id) {
                this.id = id;
        }

        public TypeMoyenPaiement getType() {
                return type;
        }

        public void setType(TypeMoyenPaiement type) {
                this.type = type;
        }

        public Boolean getEstPrincipal() {
                return Principal;
        }

        public void setEstPrincipal(Boolean estPrincipal) {
                this.Principal = estPrincipal;
        }

        public LocalDateTime getDateAjout() {
                return dateAjout;
        }

        public void setDateAjout(LocalDateTime dateAjout) {
                this.dateAjout = dateAjout;
        }

        public Utilisateur getUtilisateur() {
                return utilisateur;
        }

        public void setUtilisateur(Utilisateur utilisateur) {
                this.utilisateur = utilisateur;
        }
}



