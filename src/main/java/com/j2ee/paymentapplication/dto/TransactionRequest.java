package com.j2ee.paymentapplication.dto;

import lombok.Data;

@Data
public class TransactionRequest {
    private String recipientEmail;
    private Double amount;

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}
