package com.example.app_products.models;


public class RegisterDTO {
    private String name;
    private String lastName;
    private String email;
    private String password;

    public RegisterDTO(String name, String lastName, String email, String password) {
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }
}
