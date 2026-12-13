package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etEmail;
    private EditText etPassword;
    private Button btnIngresar;
    private TextView tvOlvidastePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        tvOlvidastePassword = findViewById(R.id.tvOlvidastePassword);
        TextView tvRegistrate = findViewById(R.id.tvRegistrate);

        tvRegistrate.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });

        btnIngresar.setOnClickListener(v -> intentarLogin());
        tvOlvidastePassword.setOnClickListener(v -> recuperarContrasena());
    }

    private void intentarLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!validarCamposLogin(email, password)) {
            return;
        }

        btnIngresar.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnIngresar.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this,
                                getString(R.string.login_exitoso, email),
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String mensajeError = obtenerMensajeErrorFirebase(task.getException(), false);
                        Toast.makeText(LoginActivity.this, mensajeError, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void recuperarContrasena() {
        String email = etEmail.getText().toString().trim();

        if (!validarEmail(email)) {
            return;
        }

        tvOlvidastePassword.setEnabled(false);

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    tvOlvidastePassword.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this,
                                getString(R.string.reset_password_enviado, email),
                                Toast.LENGTH_LONG).show();
                    } else {
                        String mensajeError = obtenerMensajeErrorFirebase(task.getException(), true);
                        Toast.makeText(LoginActivity.this, mensajeError, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validarEmail(String email) {
        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.error_email_vacio));
            etEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email_invalido));
            etEmail.requestFocus();
            return false;
        }
        return true;
    }

    private boolean validarCamposLogin(String email, String password) {
        if (!validarEmail(email)) {
            return false;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_password_vacia));
            etPassword.requestFocus();
            return false;
        }
        return true;
    }

    private String obtenerMensajeErrorFirebase(Exception e, boolean esReset) {
        if (e instanceof FirebaseAuthInvalidUserException) {
            return getString(R.string.error_firebase_usuario_no_existe);
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return getString(R.string.error_firebase_credenciales);
        }
        if (e instanceof FirebaseNetworkException) {
            return getString(R.string.error_firebase_red);
        }
        String detalle = (e != null && e.getMessage() != null) ? e.getMessage() : "";
        return esReset
                ? getString(R.string.error_reset_password, detalle)
                : getString(R.string.error_login, detalle);
    }
}