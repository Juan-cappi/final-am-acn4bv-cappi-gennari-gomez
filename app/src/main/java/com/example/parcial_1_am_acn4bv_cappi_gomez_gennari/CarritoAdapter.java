package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ProductoViewHolder> {

    public interface OnCarritoCambiadoListener {
        void onCarritoCambiado();
    }

    //  Ahora usamos ItemCarrito, que tiene el producto y su cantidad
    private final List<ItemCarrito> listaItems;
    private final OnCarritoCambiadoListener listener;

    public CarritoAdapter(List<ItemCarrito> listaItems, OnCarritoCambiadoListener listener) {
        this.listaItems = listaItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.tarjeta_carrito, parent, false);
        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        // Extraemos el ItemCarrito y el Producto de adentro
        ItemCarrito item = listaItems.get(position);
        Producto p = item.getProducto();

        Glide.with(holder.itemView.getContext()).load(p.getImagenResId()).into(holder.ivFoto);
        holder.tvTitulo.setText(p.getNombre());

        // Muestra el subtotal del ítem (precio x cantidad)
        holder.tvPrecio.setText(String.format(new Locale("es", "AR"), "$ %,.2f", item.getSubtotal()));

        // Muestra la cantidad real que tiene el objeto
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));

        // --- LÓGICA DE BOTONES ---

        // Botón Sumar (+)
        holder.btnSumar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            listaItems.get(pos).sumarCantidad();
            notifyItemChanged(pos);
            listener.onCarritoCambiado();
        });

        // Botón Restar (-)
        holder.btnRestar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            listaItems.get(pos).restarCantidad();
            notifyItemChanged(pos);
            listener.onCarritoCambiado();
        });
        // Botón Eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listaItems.remove(pos);
                notifyItemRemoved(pos);
                listener.onCarritoCambiado();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaItems.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivFoto;
        final TextView tvTitulo;
        final TextView tvPrecio;
        final TextView tvCantidad;
        final Button btnEliminar;

        // 3) CAMBIO: Declaramos los botones nuevos
        final Button btnSumar;
        final Button btnRestar;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.ivFotoProducto);
            tvTitulo = itemView.findViewById(R.id.tvTituloProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);

            // ¡OJO ACÁ! Asegurate de que R.id.btnSumar y R.id.btnRestar
            // sean exactamente los IDs que les pusiste en tarjeta_carrito.xml
            btnSumar = itemView.findViewById(R.id.btnSumar);
            btnRestar = itemView.findViewById(R.id.btnRestar);
        }
    }
}