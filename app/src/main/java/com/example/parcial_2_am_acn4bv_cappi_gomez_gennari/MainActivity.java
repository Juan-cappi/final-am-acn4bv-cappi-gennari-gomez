package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private LinearLayout llProductos;
    private EditText etBuscar;
    private final List<Producto> productos = new ArrayList<>();

    private final Carrito miCarrito = Carrito.getInstance();
    private String categoriaSeleccionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        llProductos = findViewById(R.id.llProductos);
        etBuscar = findViewById(R.id.etBuscar);

        cargarProductosLocales();
        mostrarProductos();
        cargarProductosDesdeFirestore();

        ImageView ivCarrito = findViewById(R.id.ivCarrito);
        ImageView ivUsuario = findViewById(R.id.ivUsuario);

        Button btnLibrosApi = findViewById(R.id.btnLibrosApi);
        btnLibrosApi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ApiActivity.class)));

        ivUsuario.setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(MainActivity.this, PerfilActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        ivCarrito.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, getString(R.string.toast_abriendo_carrito), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, CarritoActivity.class);
            startActivity(intent);
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && !categoriaSeleccionada.isEmpty()) {
                    categoriaSeleccionada = "";
                    pintarCategorias();
                }
                filtrarProductos(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        configurarCategoria(R.id.llCatHerramientas, getString(R.string.categoria_herramientas));
        configurarCategoria(R.id.llCatSanitarios, getString(R.string.categoria_sanitarios));
        configurarCategoria(R.id.llCatConstruccion, getString(R.string.categoria_construccion));
        configurarCategoria(R.id.llCatPintura, getString(R.string.categoria_pintura));
        configurarCategoria(R.id.llCatFijaciones, getString(R.string.categoria_fijaciones));
        pintarCategorias();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarContador();
    }

    private void actualizarContador() {
        TextView tvContador = findViewById(R.id.tvContadorCarrito);
        int cantidad = miCarrito.cantidadTotal();
        tvContador.setText(String.valueOf(cantidad));
        tvContador.setVisibility(cantidad > 0 ? View.VISIBLE : View.GONE);
    }

    private void configurarCategoria(int viewId, String categoria) {
        LinearLayout llCategoria = findViewById(viewId);
        llCategoria.setOnClickListener(v -> {
            if (categoriaSeleccionada.equals(categoria)) {
                categoriaSeleccionada = "";
                etBuscar.setText("");
                pintarCategorias();
                filtrarProductos("");
                Toast.makeText(this, R.string.toast_todas_categorias, Toast.LENGTH_SHORT).show();
            } else {
                categoriaSeleccionada = categoria;
                etBuscar.setText("");
                pintarCategorias();
                filtrarProductos(categoria);
            }
        });
    }

    private void pintarCategorias() {
        actualizarEstadoCategoria(R.id.llCatHerramientas, getString(R.string.categoria_herramientas));
        actualizarEstadoCategoria(R.id.llCatSanitarios, getString(R.string.categoria_sanitarios));
        actualizarEstadoCategoria(R.id.llCatConstruccion, getString(R.string.categoria_construccion));
        actualizarEstadoCategoria(R.id.llCatPintura, getString(R.string.categoria_pintura));
        actualizarEstadoCategoria(R.id.llCatFijaciones, getString(R.string.categoria_fijaciones));
    }

    private void actualizarEstadoCategoria(int viewId, String categoria) {
        LinearLayout llCategoria = findViewById(viewId);
        if (categoriaSeleccionada.equals(categoria)) {
            llCategoria.setBackgroundResource(R.drawable.fondo_categoria_elegida);
        } else {
            llCategoria.setBackground(null);
        }
    }

    private void filtrarProductos(String texto) {
        llProductos.removeViews(2, llProductos.getChildCount() - 2);
        int margin = getResources().getDimensionPixelSize(R.dimen.padding_screen);

        int agregados = 0;
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                    p.getCategoria().toLowerCase().contains(texto.toLowerCase())) {
                llProductos.addView(crearTarjeta(p));
                agregados++;
            }
        }

        if (agregados == 0) {
            TextView tvSinResultados = new TextView(this);
            tvSinResultados.setText(R.string.sin_productos_busqueda);
            tvSinResultados.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
            tvSinResultados.setPadding(0, margin, 0, margin);
            llProductos.addView(tvSinResultados);
        }
    }

    private void cargarProductosDesdeFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("productos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) return;

                    List<Producto> listaNube = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String nombre = doc.getString("nombre");
                        String categoria = doc.getString("categoria");
                        Double precio = doc.getDouble("precio");
                        String imagenUrl = doc.getString("imagenUrl");

                        if (nombre != null && categoria != null && precio != null && imagenUrl != null) {
                            // Las fotos se borraron de main: se usa la última versión que las tiene
                            imagenUrl = imagenUrl.replace("TP_FerreteriaJSJ_GrupoJSJ/main/",
                                    "TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/");
                            listaNube.add(new Producto(nombre, categoria, precio, elegirFoto(imagenUrl)));
                        }
                    }

                    if (!listaNube.isEmpty()) {
                        productos.clear();
                        productos.addAll(listaNube);

                        String textoBuscador = etBuscar.getText().toString();
                        String filtroActual = !textoBuscador.isEmpty() ? textoBuscador : categoriaSeleccionada;
                        filtrarProductos(filtroActual);

                        Toast.makeText(this, R.string.toast_catalogo_firestore, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.toast_catalogo_firestore_error, Toast.LENGTH_SHORT).show());
    }

    // Algunos productos usan una foto propia en lugar de la que viene de Firestore
    private String elegirFoto(String urlFirestore) {
        if (urlFirestore.endsWith("/inodoro.png")) {
            return "https://arcencohogareasy.vtexassets.com/arquivos/ids/417190-500-auto?v=639071372493630000&width=500&height=auto&aspect=true";
        }
        if (urlFirestore.endsWith("/tarugos.jpg")) {
            return "https://acdn-us.mitiendanube.com/stores/001/497/739/products/3975-90e0890ed45565268c16243989940870-480-0.webp";
        }
        if (urlFirestore.endsWith("/tirafondos.png")) {
            return "https://http2.mlstatic.com/D_NQ_NP_657506-MLA95737517632_102025-O.webp";
        }
        if (urlFirestore.endsWith("/rodillo.jpg")) {
            return "https://arcencohogareasy.vtexassets.com/arquivos/ids/301286-500-auto?v=637665765744630000&width=500&height=auto&aspect=true";
        }
        if (urlFirestore.endsWith("/ladrillo.jpg")) {
            return "https://cdn.create.vista.com/api/media/small/21824713/stock-photo-red-brick-isolated-on-white-background";
        }
        if (urlFirestore.endsWith("/alicate.jpg")) {
            return "https://us.123rf.com/450wm/elnur/elnur1506/elnur150602321/40903142-alicates-aislados-en-el-blanco.jpg?ver=6";
        }
        if (urlFirestore.endsWith("/carretilla.jpg")) {
            return "https://acdn-us.mitiendanube.com/stores/002/199/725/products/carretilla-3a8558b493f0022a3717275424364991-480-0.webp";
        }
        if (urlFirestore.endsWith("/ducha.jpg")) {
            return "https://arcencohogareasy.vtexassets.com/arquivos/ids/431065-500-auto?v=639258858620800000&width=500&height=auto&aspect=true";
        }
        if (urlFirestore.endsWith("/griferia.png")) {
            return "https://arcencohogareasy.vtexassets.com/arquivos/ids/427622-500-auto?v=639219806180500000&width=500&height=auto&aspect=true";
        }
        return urlFirestore;
    }

    private void cargarProductosLocales() {
        productos.clear();
        productos.add(new Producto(
                getString(R.string.producto_martillo),
                getString(R.string.categoria_herramientas),
                8500,
                "https://raw.githubusercontent.com/Genj32/TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/frontend/public/img/productos/martillo.png"));
        productos.add(new Producto(
                getString(R.string.producto_taladro),
                getString(R.string.categoria_herramientas),
                68000,
                "https://raw.githubusercontent.com/Genj32/TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/frontend/public/img/productos/taladro.png"));
        productos.add(new Producto(
                getString(R.string.producto_cemento),
                getString(R.string.categoria_construccion),
                9200,
                "https://raw.githubusercontent.com/Genj32/TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/frontend/public/img/productos/cemento.png"));
        productos.add(new Producto(
                getString(R.string.producto_latex),
                getString(R.string.categoria_pintura),
                54000,
                "https://raw.githubusercontent.com/Genj32/TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/frontend/public/img/productos/latex.png"));
        productos.add(new Producto(
                getString(R.string.producto_tornillos),
                getString(R.string.categoria_fijaciones),
                3200,
                "https://raw.githubusercontent.com/Genj32/TP_FerreteriaJSJ_GrupoJSJ/099d52dfc848f29acce941013ed8bb8c60ebeb07/frontend/public/img/productos/tornillos.png"));
        productos.add(new Producto(
                getString(R.string.producto_griferia),
                getString(R.string.categoria_sanitarios),
                41000,
                "https://arcencohogareasy.vtexassets.com/arquivos/ids/427622-500-auto?v=639219806180500000&width=500&height=auto&aspect=true"));
    }

    private void mostrarProductos() {
        for (Producto p : productos) {
            llProductos.addView(crearTarjeta(p));
        }
    }

    private LinearLayout crearTarjeta(Producto p) {
        int espacio = getResources().getDimensionPixelSize(R.dimen.spacing_medium);

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.HORIZONTAL);
        tarjeta.setBackgroundColor(ContextCompat.getColor(this, R.color.fondo_gris_claro));
        tarjeta.setPadding(espacio, espacio, espacio, espacio);
        tarjeta.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, espacio);
        tarjeta.setLayoutParams(params);

        ImageView imageView = new ImageView(this);
        Glide.with(this)
                .load(p.getImagenUrl())
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(imageView);

        int imageSize = getResources().getDimensionPixelSize(R.dimen.product_image_size);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(imageSize, imageSize);
        imageParams.setMargins(0, 0, espacio, 0);
        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout contenedorTextos = new LinearLayout(this);
        contenedorTextos.setOrientation(LinearLayout.VERTICAL);
        contenedorTextos.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvNombre = new TextView(this);
        tvNombre.setText(p.getNombre());
        tvNombre.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_size_product_name));
        tvNombre.setTextColor(ContextCompat.getColor(this, R.color.negro));

        TextView tvCategoria = new TextView(this);
        tvCategoria.setText(p.getCategoria());
        tvCategoria.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));

        TextView tvPrecio = new TextView(this);
        tvPrecio.setText(String.format(new Locale("es", "AR"), "$ %,.2f", p.getPrecio()));
        tvPrecio.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_size_product_price));
        tvPrecio.setTextColor(ContextCompat.getColor(this, R.color.rojo_principal));
        tvPrecio.setTypeface(null, android.graphics.Typeface.BOLD);

        MaterialButton btnAgregar = new MaterialButton(this);
        btnAgregar.setCornerRadius(getResources().getDimensionPixelSize(R.dimen.radio_boton));
        btnAgregar.setText(R.string.btn_agregar);
        btnAgregar.setTextColor(ContextCompat.getColor(this, R.color.blanco));
        btnAgregar.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.rojo_principal)));

        btnAgregar.setOnClickListener(v -> {
            miCarrito.agregarProducto(p);
            actualizarContador();
            Toast.makeText(this, getString(R.string.toast_producto_agregado, p.getNombre()), Toast.LENGTH_SHORT).show();
        });

        contenedorTextos.addView(tvNombre);
        contenedorTextos.addView(tvCategoria);
        contenedorTextos.addView(tvPrecio);
        contenedorTextos.addView(btnAgregar);

        tarjeta.addView(imageView);
        tarjeta.addView(contenedorTextos);

        // Al tocar la tarjeta se abre el detalle y se le envía el producto
        tarjeta.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DetalleActivity.class);
            intent.putExtra(DetalleActivity.EXTRA_PRODUCTO, p);
            startActivity(intent);
        });

        return tarjeta;
    }
}