package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CarritoActivity extends AppCompatActivity {

    private Carrito miCarrito;
    private TextView totalPagar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_carrito);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibimos el carrito que viene de MainActivity (por Intent)
        Intent mensajero = getIntent();
        miCarrito = (Carrito) mensajero.getSerializableExtra("paquete_carrito");

        // Mostramos el total
        totalPagar = findViewById(R.id.tvTotalPagar);
        actualizarTotal();

        // Armamos la lista de tarjetas
        RecyclerView rvCarrito = findViewById(R.id.rvCarrito);
        rvCarrito.setLayoutManager(new LinearLayoutManager(this));
        rvCarrito.setAdapter(new CarritoAdapter(miCarrito.listaProducto, this::actualizarTotal));
    }

    // Recalcula y muestra el total (se llama al abrir y al eliminar un producto)
    private void actualizarTotal() {
        totalPagar.setText(getString(R.string.total_a_pagar, miCarrito.calcularTotal()));
    }
}