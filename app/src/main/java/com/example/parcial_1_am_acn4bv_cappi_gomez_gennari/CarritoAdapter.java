package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ProductoViewHolder> {

    // Aviso a la pantalla cuando el carrito cambia (para recalcular el total)
    public interface OnCarritoCambiadoListener {
        void onCarritoCambiado();
    }

    private final List<Producto> productos;
    private final OnCarritoCambiadoListener listener;

    public CarritoAdapter(List<Producto> productos, OnCarritoCambiadoListener listener) {
        this.productos = productos;
        this.listener = listener;
    }

    // 1) Crea una tarjeta vacia a partir de tarjeta_carrito.xml
    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.tarjeta_carrito, parent, false);
        return new ProductoViewHolder(vista);
    }

    // 2) Llena la tarjeta con los datos del producto de esa posicion
    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto p = productos.get(position);
        holder.ivFoto.setImageResource(p.getImagenResId());
        holder.tvTitulo.setText(p.getNombre());
        holder.tvPrecio.setText(String.format(new Locale("es", "AR"), "$ %,.2f", p.getPrecio()));
        holder.tvCantidad.setText(String.valueOf(1));

        holder.btnEliminar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                productos.remove(pos);
                notifyItemRemoved(pos);
                listener.onCarritoCambiado();
            }
        });
    }

    // 3) Cuantas tarjetas hay que dibujar
    @Override
    public int getItemCount() {
        return productos.size();
    }

    // ViewHolder: guarda las vistas de UNA tarjeta para no buscarlas cada vez
    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivFoto;
        final TextView tvTitulo;
        final TextView tvPrecio;
        final TextView tvCantidad;
        final Button btnEliminar;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.ivFotoProducto);
            tvTitulo = itemView.findViewById(R.id.tvTituloProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}