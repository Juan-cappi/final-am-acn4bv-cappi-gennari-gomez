package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;


import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CarritoActivity extends AppCompatActivity {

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

        Carrito miCarritoRecibidido = (Carrito) mensajero.getSerializableExtra("paquete_carrito");

        // calculamos el total a pagar
        double total = miCarritoRecibidido.calcularTotal();

        // capturamos el textoView del xml
        TextView totalPagar = findViewById(R.id.tvTotalPagar);
        totalPagar.setText("Total a pagar: $" + total);

    }
}