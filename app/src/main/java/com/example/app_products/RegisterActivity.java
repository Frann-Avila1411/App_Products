package com.example.app_products;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_products.models.RegisterDTO;
import com.example.app_products.services.ProductServices;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    // ... declarar EditText para name, lastName, email, password ...
    private EditText etRegisterName, etRegisterLastName, etRegisterEmail, etRegisterPassword;
    private Button btnRegister;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etRegisterName = findViewById(R.id.et_register_name);
        etRegisterLastName = findViewById(R.id.et_register_lastname);
        etRegisterEmail = findViewById(R.id.et_register_email);
        etRegisterPassword = findViewById(R.id.et_register_password);
        btnRegister = findViewById(R.id.btn_register);

        btnRegister.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        // 1. Obtener y validar datos
        String name = etRegisterName.getText().toString();
        // ... obtener otros campos
        String lastName = etRegisterLastName.getText().toString();
        String email = etRegisterEmail.getText().toString();
        String password = etRegisterPassword.getText().toString();

        RegisterDTO request = new RegisterDTO(name, lastName, email, password);
        ProductServices service = RetrofitClient.getProductoService();

        service.register(request).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.code() == 201 && response.body() != null && response.body()) {
                    Toast.makeText(RegisterActivity.this, "Usuario creado. Inicie sesión.", Toast.LENGTH_LONG).show();
                    finish(); // Regresa al login
                } else if (response.code() == 409) {
                    Toast.makeText(RegisterActivity.this, "El email ya está en uso.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(RegisterActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Error de conexión.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
