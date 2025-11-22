package com.example.app_products.models;

public class LoginRequest {
    private String user; // 'user' en LoginDTO.java de la API
    private String pass; // 'pass' en LoginDTO.java de la API

    public LoginRequest(String user, String pass) {
        this.user = user;
        this.pass = pass;
    }
}
