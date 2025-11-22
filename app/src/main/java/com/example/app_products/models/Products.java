package com.example.app_products.models;

import com.google.gson.annotations.SerializedName;

//para la lista de productos
public class Products {
    // Coincide con ProductsDTO.java de la API
    @SerializedName("code")
    private Integer code;
    @SerializedName("name")
    private String name;
    @SerializedName("status")
    private boolean status;

    // Constructor vacío (necesario para Gson)
    public Products() {}

    // Constructor para CREATE/UPDATE
    public Products(String name, boolean status) {
        this.name = name;
        this.status = status;
    }

    // Getters y Setters
    public Integer getCode() { return code; }
    public String getName() { return name; }
    public boolean isStatus() { return status; }
    public void setCode(Integer code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setStatus(boolean status) { this.status = status; }
}
