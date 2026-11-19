package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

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
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class RegistroActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnRegistrarse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmailRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        etConfirmPassword = findViewById(R.id.etConfirmPasswordRegistro);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);
        TextView tvIrALogin = findViewById(R.id.tvIrALogin);

        tvIrALogin.setOnClickListener(v -> finish());
        btnRegistrarse.setOnClickListener(v -> intentarRegistro());
    }

    private void intentarRegistro() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (!validarCampos(email, password, confirmPassword)) {
            return;
        }

        btnRegistrarse.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnRegistrarse.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(RegistroActivity.this,
                                R.string.registro_exitoso,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String mensajeError = obtenerMensajeErrorFirebase(task.getException());
                        Toast.makeText(RegistroActivity.this, mensajeError, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validarCampos(String email, String password, String confirmPassword) {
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
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_password_vacia));
            etPassword.requestFocus();
            return false;
        }
        if (password.contains(" ")) {
            etPassword.setError(getString(R.string.error_password_espacios));
            etPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_corta));
            etPassword.requestFocus();
            return false;
        }
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError(getString(R.string.error_confirmar_password_vacia));
            etConfirmPassword.requestFocus();
            return false;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError(getString(R.string.error_passwords_no_coinciden));
            etConfirmPassword.requestFocus();
            return false;
        }
        return true;
    }

    private String obtenerMensajeErrorFirebase(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) {
            return getString(R.string.error_firebase_email_en_uso);
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return getString(R.string.error_password_corta);
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return getString(R.string.error_email_invalido);
        }
        if (e instanceof FirebaseNetworkException) {
            return getString(R.string.error_firebase_red);
        }
        String detalle = (e != null && e.getMessage() != null) ? e.getMessage() : "";
        return getString(R.string.error_registro, detalle);
    }
}