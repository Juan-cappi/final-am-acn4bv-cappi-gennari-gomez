package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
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

        Intent mensajero = getIntent();
        miCarrito = (Carrito) mensajero.getSerializableExtra("paquete_carrito");

        totalPagar = findViewById(R.id.tvTotalPagar);
        actualizarTotal();

        RecyclerView rvCarrito = findViewById(R.id.rvCarrito);
        rvCarrito.setLayoutManager(new LinearLayoutManager(this));

        // ACA ESTÁ EL ARREGLO: Pasamos listaItems al adaptador
        rvCarrito.setAdapter(new CarritoAdapter(miCarrito.listaItems, this::actualizarTotal));

        Button btnPagar = findViewById(R.id.btnPagar);
        btnPagar.setOnClickListener(v -> {
            // ACA TAMBIÉN: Revisamos si listaItems está vacía
            if (miCarrito.listaItems.isEmpty()) {
                Toast.makeText(this, R.string.toast_carrito_vacio, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(CarritoActivity.this, CompraActivity.class);
            intent.putExtra("total_pagado", miCarrito.calcularTotal());
            startActivity(intent);
            finish();
        });
    }

    private void actualizarTotal() {
        totalPagar.setText("Total a pagar: $ " + miCarrito.calcularTotal());
    }
}