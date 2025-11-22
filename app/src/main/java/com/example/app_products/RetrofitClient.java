package com.example.app_products;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.example.app_products.services.ProductServices;

public class RetrofitClient {

    // context-path de application.properties en el proyecto spring.
    private static final String BASE_URL = "http://10.50.17.102:8085/api/v1/demoapirestdam235/";
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ProductServices getProductoService() {
        return getRetrofitInstance().create(ProductServices.class);
    }
}
