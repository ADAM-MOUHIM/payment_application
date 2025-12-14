package com.j2ee.paymentapplication.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompteBancaireDTO {
    private Long Id;
    private String iban;
    private String bic;
    private String nomBanque;
    private String titulaire;
}
