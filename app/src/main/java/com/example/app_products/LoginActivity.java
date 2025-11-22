package com.example.app_products;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_products.models.LoginRequest;
import com.example.app_products.models.TokenDTO;
import com.example.app_products.services.ProductServices;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText etUser, etPassword;
    private TextView tvRegister;
    private Button btnLogin;

    // Nombre del archivo de SharedPreferences
    private static final String PREFS_NAME = "AUTH_PREFS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar vistas
        etUser = findViewById(R.id.et_user);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);

        btnLogin.setOnClickListener(v -> iniciarSesion());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void iniciarSesion() {
        String user = etUser.getText().toString();
        String password = etPassword.getText().toString();

        LoginRequest request = new LoginRequest(user, password);
        ProductServices service = RetrofitClient.getProductoService();

        service.login(request).enqueue(new Callback<TokenDTO>() {
            @Override
            public void onResponse(Call<TokenDTO> call, Response<TokenDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TokenDTO tokenDTO = response.body();

                    if (tokenDTO.getToken() != null) {
                        // SUCESO: Guardar el token y navegar
                        guardarToken(tokenDTO.getToken());
                        Toast.makeText(LoginActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LoginActivity.this, ProductsActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Fallo lógico (ej. msj de la API: "Credenciales incorrectas")
                        Toast.makeText(LoginActivity.this, tokenDTO.getMsj(), Toast.LENGTH_LONG).show();
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(LoginActivity.this, "Credenciales incorrectas (401)", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Error de servidor: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<TokenDTO> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void guardarToken(String token) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString("AUTH_TOKEN", token).apply();
    }
}