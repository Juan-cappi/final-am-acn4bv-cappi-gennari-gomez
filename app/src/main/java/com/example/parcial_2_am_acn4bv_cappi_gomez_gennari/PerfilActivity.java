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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import android.widget.EditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;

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
            HashMap<String, Object> datos = new HashMap<>();
            datos.put("nombre", etNombre.getText().toString().trim());
            datos.put("direccion", etDireccion.getText().toString().trim());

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
                });
    }
}