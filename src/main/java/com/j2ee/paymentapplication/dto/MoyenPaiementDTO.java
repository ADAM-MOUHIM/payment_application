package com.j2ee.paymentapplication.dto;

import com.j2ee.paymentapplication.enums.TypeMoyenPaiement;
import lombok.Data;

@Data
public class MoyenPaiementDTO {
    private Long utilisateurId;
    private TypeMoyenPaiement type;
    private boolean principal;


    // Fields for Carte
    private String numero;
    private String cvv;
    private String dateExpiration;

    // Fields for Compte
    private String iban;
    private String bic;
    private String nomBanque;
    private String titulaire;
    public boolean isPrincipal() {
        return principal;
    }

    public void setPrincipal(boolean principal) {
        this.principal = principal;
    }
}
