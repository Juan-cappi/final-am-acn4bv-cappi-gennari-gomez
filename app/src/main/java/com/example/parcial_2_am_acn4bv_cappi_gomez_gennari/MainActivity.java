package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private LinearLayout llProductos;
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
        cargarProductosLocales();
        mostrarProductos();
        cargarProductosDesdeFirestore();

        ImageView ivCarrito = findViewById(R.id.ivCarrito);
        EditText etBuscar = findViewById(R.id.etBuscar);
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
            intent.putExtra("paquete_carrito", miCarrito);
            startActivity(intent);
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarProductos(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        configurarCategoria(R.id.llCatHerramientas, getString(R.string.categoria_herramientas), etBuscar);
        configurarCategoria(R.id.llCatSanitarios, getString(R.string.categoria_sanitarios), etBuscar);
        configurarCategoria(R.id.llCatConstruccion, getString(R.string.categoria_construccion), etBuscar);
        configurarCategoria(R.id.llCatPintura, getString(R.string.categoria_pintura), etBuscar);
        configurarCategoria(R.id.llCatFijaciones, getString(R.string.categoria_fijaciones), etBuscar);
    }

    private void cargarProductosDesdeFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("productos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        return;
                    }
                    productos.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String nombre = doc.getString("nombre");
                        String categoria = doc.getString("categoria");
                        Double precio = doc.getDouble("precio");
                        String imagenUrl = doc.getString("imagenUrl");

                        if (nombre != null && categoria != null && precio != null) {
                            productos.add(new Producto(
                                    nombre,
                                    categoria,
                                    precio,
                                    imagenUrl != null ? imagenUrl : ""));
                        }
                    }
                    filtrarProductos(categoriaSeleccionada);
                    Toast.makeText(this, R.string.toast_catalogo_firestore, Toast.LENGTH_SHORT).show();
                });
    }

    private void configurarCategoria(int viewId, String categoria, EditText etBuscar) {
        LinearLayout llCategoria = findViewById(viewId);
        llCategoria.setOnClickListener(v -> {
            if (categoriaSeleccionada.equals(categoria)) {
                categoriaSeleccionada = "";
                etBuscar.setText("");
                filtrarProductos("");
                Toast.makeText(this, R.string.toast_todas_categorias, Toast.LENGTH_SHORT).show();
            } else {
                categoriaSeleccionada = categoria;
                etBuscar.setText("");
                filtrarProductos(categoria);
            }
            pintarCategorias();
        });
    }


    private void pintarCategorias() {
        pintarCategoria(R.id.llCatHerramientas, getString(R.string.categoria_herramientas));
        pintarCategoria(R.id.llCatSanitarios, getString(R.string.categoria_sanitarios));
        pintarCategoria(R.id.llCatConstruccion, getString(R.string.categoria_construccion));
        pintarCategoria(R.id.llCatPintura, getString(R.string.categoria_pintura));
        pintarCategoria(R.id.llCatFijaciones, getString(R.string.categoria_fijaciones));
    }

    private void pintarCategoria(int viewId, String categoria) {
        LinearLayout llCategoria = findViewById(viewId);
        ImageView icono = (ImageView) llCategoria.getChildAt(0);

        if (categoriaSeleccionada.equals(categoria)) {
            icono.setBackgroundResource(R.drawable.fondo_categoria_activa);
            icono.setColorFilter(ContextCompat.getColor(this, R.color.blanco));
        } else {
            icono.setBackgroundResource(R.drawable.fondo_categoria);
            icono.clearColorFilter();
        }
    }
    private void filtrarProductos(String texto) {
        llProductos.removeViews(2, llProductos.getChildCount() - 2);

        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                    p.getCategoria().toLowerCase().contains(texto.toLowerCase())) {
                llProductos.addView(crearTarjeta(p));
            }
        }
    }

    private void cargarProductosLocales() {
        productos.add(new Producto(
                getString(R.string.producto_martillo),
                getString(R.string.categoria_herramientas),
                8500,
                "https://media.falabella.com/sodimacAR/3323080_01/w=1160"));
        productos.add(new Producto(
                getString(R.string.producto_taladro),
                getString(R.string.categoria_herramientas),
                68000,
                "https://acdn-us.mitiendanube.com/stores/005/852/900/products/diseno-sin-titulo-2025-02-27t192836-574-d3b1c0869cc31303a417406953211865-1024-1024.webp"));
        productos.add(new Producto(
                getString(R.string.producto_cemento),
                getString(R.string.categoria_construccion),
                9200,
                "https://construnortar.vtexassets.com/unsafe/1440x0/center/middle/https%3A%2F%2Fconstrunortar.vtexassets.com%2Farquivos%2Fids%2F156595%2FCemento-Loma-negra-25kg.webp%3Fv%3D638900086575270000"));
        productos.add(new Producto(
                getString(R.string.producto_latex),
                getString(R.string.categoria_pintura),
                54000,
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR7WRWEFfVqouw1RwQaeVm8gEp0ceObKzmmFx22aJBe5g&s=10"));
        productos.add(new Producto(
                getString(R.string.producto_tornillos),
                getString(R.string.categoria_fijaciones),
                3200,
                "https://http2.mlstatic.com/D_NQ_NP_848665-MLU72636833719_112023-O.webp"));
        productos.add(new Producto(
                getString(R.string.producto_griferia),
                getString(R.string.categoria_sanitarios),
                41000,
                "https://static.bidcom.com.ar/publicacionesML/productos/GRIFI11N/1000x1000-GRIFI11N.jpg"));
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
        tarjeta.setPadding(espacio, espacio, espacio, espacio);
        tarjeta.setBackground(ContextCompat.getDrawable(this, R.drawable.fondo_tarjeta));
        tarjeta.setElevation(6f);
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

        Button btnAgregar = new Button(this);
        btnAgregar.setText(R.string.btn_agregar);
        btnAgregar.setTextColor(ContextCompat.getColor(this, R.color.blanco));
        btnAgregar.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.rojo_principal)));

        btnAgregar.setOnClickListener(v -> {
            miCarrito.agregarProducto(p);
            Toast.makeText(this, getString(R.string.toast_producto_agregado, p.getNombre()), Toast.LENGTH_SHORT).show();
        });

        contenedorTextos.addView(tvNombre);
        contenedorTextos.addView(tvCategoria);
        contenedorTextos.addView(tvPrecio);
        contenedorTextos.addView(btnAgregar);

        tarjeta.addView(imageView);
        tarjeta.addView(contenedorTextos);

        return tarjeta;
    }
}