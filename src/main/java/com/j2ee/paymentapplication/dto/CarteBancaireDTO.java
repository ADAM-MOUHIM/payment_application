package com.j2ee.paymentapplication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CarteBancaireDTO {
    private String numero;
    private String dateExpiration;
    private String cvv;
    // + getters/setters
}