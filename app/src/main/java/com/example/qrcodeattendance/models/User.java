package com.example.qrcodeattendance.models;


public class User {

    public String fullName;
    public String birthDate;
    public String codeUser;
    public String email;
    public String role;

    public User() {
        // obligatoire pour Firestore
    }

    public User(String fullName, String birthDate,
                String codeUser, String email, String role) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.codeUser = codeUser;
        this.email = email;
        this.role = role;
    }
}
