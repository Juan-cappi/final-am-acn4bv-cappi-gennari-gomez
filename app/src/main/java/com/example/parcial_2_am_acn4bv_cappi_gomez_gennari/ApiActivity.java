package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ApiActivity extends AppCompatActivity {

    private TextView tvResultadoApi;
    private ImageView ivPortada;
    private Button btnConsultarApi;
    private GoogleBooksApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_api);

        int espacio = getResources().getDimensionPixelSize(R.dimen.padding_api);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    barras.left + espacio,
                    barras.top + espacio,
                    barras.right + espacio,
                    barras.bottom + espacio);
            return insets;
        });

        tvResultadoApi = findViewById(R.id.tvResultadoApi);
        ivPortada = findViewById(R.id.ivPortada);
        btnConsultarApi = findViewById(R.id.btnConsultarApi);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://openlibrary.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(GoogleBooksApi.class);

        btnConsultarApi.setOnClickListener(v -> consultar());
    }

    private void consultar() {
        if (!hayConexionRed()) {
            tvResultadoApi.setText(R.string.api_sin_conexion);
            return;
        }
        tvResultadoApi.setText(R.string.api_consultando);

        api.buscarLibros("carpintería", 10).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.e("ApiActivity", "Codigo HTTP: " + response.code());
                    tvResultadoApi.setText(R.string.api_error);
                    return;
                }
                tvResultadoApi.setText(armarTexto(response.body()));
                mostrarPortada(response.body());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e("ApiActivity", "Fallo de red", t);
                tvResultadoApi.setText(R.string.api_error);
            }
        });
    }

    private void mostrarPortada(JsonObject body) {
        ivPortada.setVisibility(View.GONE);
        if (!body.has("docs") || !body.get("docs").isJsonArray()) return;
        for (JsonElement el : body.getAsJsonArray("docs")) {
            JsonObject libro = el.getAsJsonObject();
            if (libro.has("cover_i")) {
                String url = "https://covers.openlibrary.org/b/id/"
                        + libro.get("cover_i").getAsInt() + "-M.jpg";
                ivPortada.setVisibility(View.VISIBLE);
                Glide.with(this).load(url).into(ivPortada);
                return;
            }
        }
    }

    private String armarTexto(JsonObject body) {
        if (!body.has("docs") || !body.get("docs").isJsonArray()) {
            return getString(R.string.api_sin_resultados);
        }
        JsonArray docs = body.getAsJsonArray("docs");
        StringBuilder sb = new StringBuilder();
        for (JsonElement el : docs) {
            JsonObject libro = el.getAsJsonObject();
            String titulo = libro.has("title") ? libro.get("title").getAsString() : "-";
            String autores = "";
            if (libro.has("author_name") && libro.get("author_name").isJsonArray()) {
                for (JsonElement a : libro.getAsJsonArray("author_name")) {
                    if (autores.length() > 0) autores += ", ";
                    autores += a.getAsString();
                }
            }
            sb.append("• ").append(titulo);
            if (!autores.isEmpty()) sb.append(" (").append(autores).append(")");
            sb.append("\n\n");
        }
        return sb.length() == 0 ? getString(R.string.api_sin_resultados) : sb.toString();
    }

    private boolean hayConexionRed() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
}