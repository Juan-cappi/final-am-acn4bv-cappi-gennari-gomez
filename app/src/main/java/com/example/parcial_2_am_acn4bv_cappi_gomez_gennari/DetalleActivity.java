package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCTO = "producto";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibimos el producto que manda el catálogo (por Intent)
        Producto producto = (Producto) getIntent().getSerializableExtra(EXTRA_PRODUCTO);
        if (producto == null) {
            finish();
            return;
        }

        ImageView ivFoto = findViewById(R.id.ivDetalleFoto);
        Glide.with(this)
                .load(producto.getImagenUrl())
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(ivFoto);

        TextView tvNombre = findViewById(R.id.tvDetalleNombre);
        TextView tvCategoria = findViewById(R.id.tvDetalleCategoria);
        TextView tvPrecio = findViewById(R.id.tvDetallePrecio);
        tvNombre.setText(producto.getNombre());
        tvCategoria.setText(producto.getCategoria());
        tvPrecio.setText(Producto.formatearPrecio(producto.getPrecio()));

        Button btnAgregar = findViewById(R.id.btnDetalleAgregar);
        btnAgregar.setOnClickListener(v -> {
            Carrito.getInstance().agregarProducto(producto);
            Toast.makeText(this, getString(R.string.toast_producto_agregado, producto.getNombre()),
                    Toast.LENGTH_SHORT).show();
        });

        Button btnVolver = findViewById(R.id.btnDetalleVolver);
        btnVolver.setOnClickListener(v -> finish());
    }
}
