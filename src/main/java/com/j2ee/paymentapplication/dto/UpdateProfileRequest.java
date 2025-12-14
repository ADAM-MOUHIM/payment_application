package com.j2ee.paymentapplication.dto;

public class UpdateProfileRequest {
    private String nom;
    private String email;
    // Getters & Setters


    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
