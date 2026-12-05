package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Locale;


public class CompraActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_compra_realizada);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibimos el total que manda CarritoActivity (por Intent)
        double total = getIntent().getDoubleExtra("total_pagado", 0);

        TextView tvMontoPagado = findViewById(R.id.tvMontoPagado);
        String totalFormateado = String.format(new Locale("es", "AR"), "$ %,.2f", total);
        tvMontoPagado.setText(getString(R.string.monto_pagado, totalFormateado));

        // Volver al catálogo con el carrito vacío
        Button btnVolver = findViewById(R.id.btnVolverCatalogo);
        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(CompraActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}