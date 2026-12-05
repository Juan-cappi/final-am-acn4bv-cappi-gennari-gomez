package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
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
import java.util.Locale;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        miCarrito = Carrito.getInstance();

        totalPagar = findViewById(R.id.tvTotalPagar);
        actualizarTotal();

        RecyclerView rvCarrito = findViewById(R.id.rvCarrito);
        rvCarrito.setLayoutManager(new LinearLayoutManager(this));
        rvCarrito.setAdapter(new CarritoAdapter(miCarrito.listaItems, this::actualizarTotal));

        Button btnPagar = findViewById(R.id.btnPagar);
        btnPagar.setOnClickListener(v -> {
            if (miCarrito.listaItems.isEmpty()) {
                Toast.makeText(this, R.string.toast_carrito_vacio, Toast.LENGTH_SHORT).show();
                return;
            }

            double totalAbonado = miCarrito.calcularTotal();
            guardarPedidoEnFirestore(totalAbonado);
            miCarrito.vaciarCarrito();

            Intent intent = new Intent(CarritoActivity.this, CompraActivity.class);
            intent.putExtra("total_pagado", totalAbonado);
            startActivity(intent);
            finish();
        });
    }

    private void guardarPedidoEnFirestore(double totalAbonado) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        ArrayList<Object> productosPedido = new ArrayList<>();
        for (ItemCarrito item : miCarrito.listaItems) {
            HashMap<String, Object> prodMap = new HashMap<>();
            prodMap.put("nombre", item.getProducto().getNombre());
            prodMap.put("cantidad", item.getCantidad());
            prodMap.put("subtotal", item.getSubtotal());
            productosPedido.add(prodMap);
        }

        HashMap<String, Object> pedido = new HashMap<>();
        pedido.put("usuario", user != null ? user.getEmail() : "invitado");
        pedido.put("total", totalAbonado);
        pedido.put("fecha", new Date());
        pedido.put("items", productosPedido);

        db.collection("pedidos")
                .add(pedido)
                .addOnSuccessListener(docRef ->
                        Toast.makeText(getApplicationContext(), R.string.toast_pedido_guardado, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(getApplicationContext(), R.string.toast_pedido_error, Toast.LENGTH_SHORT).show());
    }

    private void actualizarTotal() {
        String totalFormateado = String.format(new Locale("es", "AR"), "$ %,.2f", miCarrito.calcularTotal());
        totalPagar.setText(getString(R.string.total_a_pagar, totalFormateado));
    }
}