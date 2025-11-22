package com.example.app_products.services;

import com.example.app_products.models.LoginRequest;
import com.example.app_products.models.Products;
import com.example.app_products.models.RegisterDTO;
import com.example.app_products.models.TokenDTO;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface ProductServices {

    // ----------- AUTHENTICATION -----------

    @POST("auth/login")
    Call<TokenDTO> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<Boolean> register(@Body RegisterDTO request);

    @POST("auth/logout")
    Call<Void> logout(@Header("Authorization") String token);

    // ----------- CRUD PRODUCTOS -----------

    @GET("products")
    Call<List<Products>> getProductos(
            @Header("Authorization") String token
    );

    @POST("products")
    Call<Products> createProduct(
            @Header("Authorization") String token,
            @Body Products newProduct
    );

    @PUT("products")
    Call<Products> updateProduct(
            @Header("Authorization") String token,
            @Body Products updatedProduct
    );

    @DELETE("products/{code}")
    Call<Void> deleteProduct(
            @Header("Authorization") String token,
            @Path("code") Integer code
    );
}
