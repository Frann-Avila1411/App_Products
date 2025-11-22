package com.example.app_products.models;

public class TokenDTO {
    private String token; // Contiene el JWT
    private String expireIn;
    private String msj;

    //Getters y setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMsj() { return msj; }
    public void setMsj(String msj) { this.msj = msj; }

    public String getExpireIn() {
        return expireIn;
    }
    public void setExpireIn(String expireIn) {
        this.expireIn = expireIn;
    }
}