package com.example.app_products;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Importar Toolbar
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_products.adapter.ProductsAdapter;
import com.example.app_products.models.Products;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsActivity extends AppCompatActivity implements ProductsAdapter.OnItemActionListener {

    private RecyclerView recyclerView;
    private ProductsAdapter adapter;
    private static final String PREFS_NAME = "AUTH_PREFS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        //Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recycler_productos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProductsAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_product);
        fab.setOnClickListener(v -> showProductDialog(null));

        consultarProductos();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.products_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> realizarLogout())
                .setNegativeButton("No", null)
                .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String obtenerToken() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString("AUTH_TOKEN", null);
        return token != null ? "Bearer " + token : null;
    }

    private void consultarProductos() {
        String token = obtenerToken();
        if (token == null) {
            limpiarSesionYRedirigir();
            return;
        }

        RetrofitClient.getProductoService().getProductos(token)
                .enqueue(new Callback<List<Products>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Products>> call, @NonNull Response<List<Products>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().isEmpty()) {
                                Toast.makeText(ProductsActivity.this, "No hay productos para mostrar", Toast.LENGTH_SHORT).show();
                            }
                            adapter.updateList(response.body());
                        } else if (response.code() == 401 || response.code() == 403) {
                            Toast.makeText(ProductsActivity.this, "Sesión inválida. Inicie sesión de nuevo.", Toast.LENGTH_LONG).show();
                            limpiarSesionYRedirigir();
                        } else {
                            Toast.makeText(ProductsActivity.this, "Error al obtener los productos. Código: " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Products>> call, @NonNull Throwable t) {
                        Toast.makeText(ProductsActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void realizarLogout() {
        String token = obtenerToken();
        if (token == null) {
            limpiarSesionYRedirigir();
            return;
        }

        RetrofitClient.getProductoService().logout(token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                Toast.makeText(ProductsActivity.this, "Cerrando sesión...", Toast.LENGTH_SHORT).show();
                limpiarSesionYRedirigir();
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de red, cerrando sesión localmente.", Toast.LENGTH_SHORT).show();
                limpiarSesionYRedirigir();
            }
        });
    }

    private void limpiarSesionYRedirigir() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().remove("AUTH_TOKEN").apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showProductDialog(Products producto) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_product_crud, null);
        builder.setView(dialogView);

        final TextView tvDialogTitle = dialogView.findViewById(R.id.tv_dialog_title);
        final EditText etProductName = dialogView.findViewById(R.id.et_product_name);
        final RadioGroup rgStatus = dialogView.findViewById(R.id.rg_product_status);
        final RadioButton rbActive = dialogView.findViewById(R.id.rb_active);
        final RadioButton rbInactive = dialogView.findViewById(R.id.rb_inactive);

        boolean isEditing = producto != null;

        tvDialogTitle.setText(isEditing ? "Editar Producto" : "Nuevo Producto");
        if (isEditing) {
            etProductName.setText(producto.getName());
            if (producto.isStatus()) {
                rbActive.setChecked(true);
            } else {
                rbInactive.setChecked(true);
            }
        }

        builder.setPositiveButton(isEditing ? "Guardar" : "Crear", (dialog, which) -> {
            String name = etProductName.getText().toString().trim();
            boolean status = rbActive.isChecked();

            if (name.isEmpty()) {
                Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show();
                return;
            }
            Products productToSave = new Products();
            productToSave.setName(name);
            productToSave.setStatus(status);

            if (isEditing) {
                productToSave.setCode(producto.getCode());
                actualizarProducto(productToSave);
            } else {
                crearProducto(productToSave);
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void crearProducto(Products newProduct) {
        String token = obtenerToken();
        if (token == null) { limpiarSesionYRedirigir(); return; }

        RetrofitClient.getProductoService().createProduct(token, newProduct).enqueue(new Callback<Products>() {
            @Override
            public void onResponse(@NonNull Call<Products> call, @NonNull Response<Products> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductsActivity.this, "Producto creado", Toast.LENGTH_SHORT).show();
                    consultarProductos();
                } else {
                    Toast.makeText(ProductsActivity.this, "Error al crear", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Products> call, @NonNull Throwable t) {
                 Toast.makeText(ProductsActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarProducto(Products updatedProduct) {
        String token = obtenerToken();
        if (token == null) { limpiarSesionYRedirigir(); return; }

        RetrofitClient.getProductoService().updateProduct(token, updatedProduct).enqueue(new Callback<Products>() {
             @Override
            public void onResponse(@NonNull Call<Products> call, @NonNull Response<Products> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductsActivity.this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                    consultarProductos();
                } else {
                    Toast.makeText(ProductsActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Products> call, @NonNull Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(Products producto) {
        showProductDialog(producto);
    }

    @Override
    public void onDeleteClick(Integer code) {
        new AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar este producto?")
            .setPositiveButton("Eliminar", (dialog, which) -> eliminarProducto(code))
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void eliminarProducto(Integer code) {
        String token = obtenerToken();
        if (token == null) { limpiarSesionYRedirigir(); return; }

        RetrofitClient.getProductoService().deleteProduct(token, code).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductsActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                    consultarProductos();
                } else {
                     Toast.makeText(ProductsActivity.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
