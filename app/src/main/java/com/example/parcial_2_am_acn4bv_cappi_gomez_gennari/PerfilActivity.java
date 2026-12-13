package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PerfilActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser usuarioActual = mAuth.getCurrentUser();

        if (usuarioActual == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView tvEmailPerfil = findViewById(R.id.tvEmailPerfil);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        TextView tvVolverCatalogo = findViewById(R.id.tvVolverCatalogoPerfil);

        tvEmailPerfil.setText(usuarioActual.getEmail());

        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, R.string.toast_sesion_cerrada, Toast.LENGTH_SHORT).show();
            finish();
        });

        tvVolverCatalogo.setOnClickListener(v -> finish());

        EditText etNombre = findViewById(R.id.etNombrePerfil);
        EditText etDireccion = findViewById(R.id.etDireccionPerfil);
        Button btnGuardar = findViewById(R.id.btnGuardarDatos);

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();

            if (nombre.isEmpty()) {
                etNombre.setError(getString(R.string.error_nombre_vacio));
                etNombre.requestFocus();
                return;
            }
            if (direccion.isEmpty()) {
                etDireccion.setError(getString(R.string.error_direccion_vacia));
                etDireccion.requestFocus();
                return;
            }

            HashMap<String, Object> datos = new HashMap<>();
            datos.put("nombre", nombre);
            datos.put("direccion", direccion);

            FirebaseFirestore.getInstance()
                    .collection("usuarios")
                    .document(usuarioActual.getUid())
                    .set(datos)
                    .addOnSuccessListener(r ->
                            Toast.makeText(this, R.string.toast_datos_guardados, Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, R.string.toast_datos_error, Toast.LENGTH_SHORT).show());
        });

        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuarioActual.getUid())
                .get()
                .addOnSuccessListener(documento -> {
                    if (documento.exists()) {
                        etNombre.setText(documento.getString("nombre"));
                        etDireccion.setText(documento.getString("direccion"));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("PerfilActivity", "Error al cargar datos del usuario", e);
                    Toast.makeText(this, R.string.toast_cargar_datos_error, Toast.LENGTH_SHORT).show();
                });

        cargarPedidos(usuarioActual.getEmail());
    }

    private void cargarPedidos(String email) {
        LinearLayout llPedidos = findViewById(R.id.llPedidos);

        FirebaseFirestore.getInstance()
                .collection("pedidos")
                .whereEqualTo("usuario", email)
                .get()
                .addOnSuccessListener(resultado -> {
                    List<DocumentSnapshot> pedidos = new ArrayList<>(resultado.getDocuments());

                    if (pedidos.isEmpty()) {
                        llPedidos.addView(crearTexto(getString(R.string.sin_pedidos)));
                        return;
                    }

                    // Ordena por fecha, el más nuevo primero (los que no tienen fecha van al final)
                    Collections.sort(pedidos, (a, b) -> {
                        Date fechaA = a.getDate("fecha");
                        Date fechaB = b.getDate("fecha");
                        if (fechaA == null && fechaB == null) return 0;
                        if (fechaA == null) return 1;
                        if (fechaB == null) return -1;
                        return fechaB.compareTo(fechaA);
                    });

                    for (DocumentSnapshot pedido : pedidos) {
                        llPedidos.addView(crearTexto(describirPedido(pedido)));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("PerfilActivity", "Error al cargar pedidos", e);
                    llPedidos.addView(crearTexto(getString(R.string.pedidos_error)));
                });
    }

    // Fabrica una tarjeta con el texto que recibe
    private TextView crearTexto(String contenido) {
        TextView texto = new TextView(this);
        texto.setText(contenido);
        texto.setTextColor(getColor(R.color.texto_principal));
        texto.setBackgroundResource(R.drawable.fondo_tarjeta);

        int espacio = getResources().getDimensionPixelSize(R.dimen.spacing_medium);
        texto.setPadding(espacio, espacio, espacio, espacio);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = espacio;
        texto.setLayoutParams(params);

        return texto;
    }

    // Arma el texto de un pedido: fecha, productos y total
    private String describirPedido(DocumentSnapshot pedido) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "AR"));
        Date fecha = pedido.getDate("fecha");
        StringBuilder detalle = new StringBuilder(fecha != null ? formato.format(fecha) : "-");

        List<?> items = (List<?>) pedido.get("items");
        if (items != null) {
            for (Object obj : items) {
                Map<?, ?> item = (Map<?, ?>) obj;
                detalle.append("\n")
                        .append(item.get("cantidad"))
                        .append(" x ")
                        .append(item.get("nombre"));
            }
        }

        Double total = pedido.getDouble("total");
        String totalFormateado = String.format(new Locale("es", "AR"), "$ %,.2f", total != null ? total : 0.0);
        detalle.append("\n").append(getString(R.string.total_pedido, totalFormateado));
        return detalle.toString();
    }
}