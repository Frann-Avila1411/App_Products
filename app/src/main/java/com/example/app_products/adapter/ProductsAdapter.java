package com.example.app_products.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_products.R;
import com.example.app_products.models.Products;

import java.util.List;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductsViewHolder> {

    // Interfaz para manejar clics de la Activity
    public interface OnItemActionListener {
        void onEditClick(Products producto);
        void onDeleteClick(Integer code);
    }
    private final OnItemActionListener listener;
    private List<Products> listaProductos;

    public ProductsAdapter(List<Products> listaProductos, OnItemActionListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_products, parent, false);
        return new ProductsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductsViewHolder holder, int position) {
        Products producto = listaProductos.get(position);
        holder.tvNombre.setText(producto.getName());
        holder.tvCodigo.setText("Código: " + producto.getCode());
        holder.tvEstado.setText("Estado: " + (producto.isStatus() ? "Activo" : "Inactivo"));

        // Asignar listeners a los botones dentro del ítem
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(producto.getCode()));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(producto));
    }

    @Override
    public int getItemCount() { return listaProductos.size(); }

    // Método para actualizar la lista
    public void updateList(List<Products> newList) {
        this.listaProductos = newList;
        notifyDataSetChanged();
    }

    public static class ProductsViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCodigo, tvEstado;
        ImageButton btnEdit, btnDelete;

        public ProductsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre_producto);
            tvCodigo = itemView.findViewById(R.id.tv_codigo_producto);
            tvEstado = itemView.findViewById(R.id.tv_estado_producto);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
