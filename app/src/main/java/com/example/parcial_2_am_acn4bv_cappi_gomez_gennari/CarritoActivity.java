package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarritoActivity extends AppCompatActivity {

    private Carrito miCarrito;
    private TextView totalPagar;
    private Button btnPagar;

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

        miCarrito = Carrito.getInstance();

        totalPagar = findViewById(R.id.tvTotalPagar);
        actualizarTotal();

        RecyclerView rvCarrito = findViewById(R.id.rvCarrito);
        rvCarrito.setLayoutManager(new LinearLayoutManager(this));
        rvCarrito.setAdapter(new CarritoAdapter(miCarrito.listaItems, this::actualizarTotal));

        // Cierra el carrito y vuelve al catálogo sin vaciarlo
        findViewById(R.id.btnSeguirComprando).setOnClickListener(v -> finish());

        btnPagar = findViewById(R.id.btnPagar);
        btnPagar.setOnClickListener(v -> {
            if (miCarrito.listaItems.isEmpty()) {
                Toast.makeText(this, R.string.toast_carrito_vacio, Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser usuarioActual = FirebaseAuth.getInstance().getCurrentUser();
            if (usuarioActual == null) {
                Toast.makeText(this, R.string.toast_login_requerido, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(CarritoActivity.this, LoginActivity.class));
                return;
            }

            double totalAbonado = miCarrito.calcularTotal();
            btnPagar.setEnabled(false);
            guardarPedidoEnFirestore(usuarioActual, totalAbonado);
        });
    }

    private void guardarPedidoEnFirestore(FirebaseUser user, double totalAbonado) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        List< Map<String, Object> > productosPedido = new ArrayList<>();
        for (ItemCarrito item : miCarrito.listaItems) {
            Map<String, Object> prodMap = new HashMap<>();
            prodMap.put("nombre", item.getProducto().getNombre());
            prodMap.put("cantidad", item.getCantidad());
            prodMap.put("subtotal", item.getSubtotal());
            productosPedido.add(prodMap);
        }

        Map<String, Object> pedido = new HashMap<>();
        pedido.put("usuario", user.getEmail());
        pedido.put("total", totalAbonado);
        pedido.put("fecha", new Date());
        pedido.put("items", productosPedido);

        db.collection("pedidos")
                .add(pedido)
                .addOnSuccessListener(documentReference -> {
                    miCarrito.vaciarCarrito();
                    Intent intent = new Intent(CarritoActivity.this, CompraActivity.class);
                    intent.putExtra("total_pagado", totalAbonado);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnPagar.setEnabled(true);
                    Toast.makeText(this, R.string.error_guardar_pedido, Toast.LENGTH_LONG).show();
                });
    }

    private void actualizarTotal() {
        totalPagar.setText(getString(R.string.total_a_pagar,
                Producto.formatearPrecio(miCarrito.calcularTotal())));
        findViewById(R.id.tvCarritoVacio).setVisibility(
                miCarrito.listaItems.isEmpty() ? View.VISIBLE : View.GONE);
    }
}