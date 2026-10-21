package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiActivity extends AppCompatActivity {

    private TextView tvResultado;
    private Button btnConsultarApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_api);

        tvResultado = findViewById(R.id.tvResultadoApi);
        btnConsultarApi = findViewById(R.id.btnConsultarApi);

        btnConsultarApi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ejecutarConsulta();
            }
        });
    }

    private boolean hayConexionRed() {
        ConnectivityManager connMgr = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = null;
        if (connMgr != null) {
            networkInfo = connMgr.getActiveNetworkInfo();
        }
        return networkInfo != null && networkInfo.isConnected();
    }

    private void ejecutarConsulta() {
        if (hayConexionRed()) {
            tvResultado.setText("Consultando la API...");
            new FetchBookTask(tvResultado).execute();
        } else {
            // Muestra mensaje en el TextView si no hay conexión
            tvResultado.setText("Sin conexión a Internet. Por favor, verifica tu red.");
        }
    }

    private static class FetchBookTask extends AsyncTask<Void, Void, String> {

        private final WeakReference<TextView> mTextViewRef;

        FetchBookTask(TextView textView) {
            this.mTextViewRef = new WeakReference<>(textView);
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection urlConnection = null;
            InputStream inputStream = null;
            String jsonString = null;

            try {

                Uri builtUri = Uri.parse("https://www.googleapis.com/books/v1/volumes").buildUpon()
                        .appendQueryParameter("q", "pride+prejudice")
                        .appendQueryParameter("maxResults", "10")
                        .appendQueryParameter("printType", "books")
                        .build();

                URL requestUrl = new URL(builtUri.toString());

                urlConnection = (HttpURLConnection) requestUrl.openConnection();
                urlConnection.setReadTimeout(10000);
                urlConnection.setConnectTimeout(15000);
                urlConnection.setRequestMethod("GET");
                urlConnection.setDoInput(true);
                urlConnection.connect();

                inputStream = urlConnection.getInputStream();
                InputStreamReader reader = new InputStreamReader(inputStream);

                char[] buffer = new char[1024];
                StringBuilder builder = new StringBuilder();
                int numCharsRead;

                while ((numCharsRead = reader.read(buffer)) != -1) {
                    builder.append(buffer, 0, numCharsRead);
                }

                jsonString = builder.toString();

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            return jsonString;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            TextView textView = mTextViewRef.get();
            if (textView != null) {
                if (result != null && !result.isEmpty()) {
                    textView.setText(result);
                } else {
                    textView.setText("Error al consultar la API.");
                }
            }
        }
    }
}