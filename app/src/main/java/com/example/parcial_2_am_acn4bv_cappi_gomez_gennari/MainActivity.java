package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;
import com.bumptech.glide.Glide;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.text.Editable;
import android.text.TextWatcher;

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

    private Carrito miCarrito = new Carrito();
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
        cargarProductos();
        mostrarProductos();

        // cree la variable java y la enlace a XML
        ImageView ivCarrito = findViewById(R.id.ivCarrito);
        EditText etBuscar = findViewById(R.id.etBuscar);
        ImageView ivUsuario = findViewById(R.id.ivUsuario);

        Button btnLibrosApi = findViewById(R.id.btnLibrosApi);
        btnLibrosApi.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ApiActivity.class)));

        // le asigno un escuchador de eventos al login
        ivUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        // Le asigno un escuchador de eventos al carrito
        ivCarrito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, getString(R.string.toast_abriendo_carrito), Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, CarritoActivity.class);
                intent.putExtra("paquete_carrito", miCarrito);
                startActivity(intent);
            }
        });

        // Buscador interactivo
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

        // Filtro por categorías en el carrusel
        configurarCategoria(R.id.llCatHerramientas, getString(R.string.categoria_herramientas), etBuscar);
        configurarCategoria(R.id.llCatSanitarios, getString(R.string.categoria_sanitarios), etBuscar);
        configurarCategoria(R.id.llCatConstruccion, getString(R.string.categoria_construccion), etBuscar);
        configurarCategoria(R.id.llCatPintura, getString(R.string.categoria_pintura), etBuscar);
        configurarCategoria(R.id.llCatFijaciones, getString(R.string.categoria_fijaciones), etBuscar);
    }

    private void configurarCategoria(int viewId, String categoria, EditText etBuscar) {
        LinearLayout llCategoria = findViewById(viewId);
        llCategoria.setOnClickListener(v -> {
            if (categoriaSeleccionada.equals(categoria)) {
                categoriaSeleccionada = "";
                etBuscar.setText("");
                filtrarProductos("");
                Toast.makeText(this, "Mostrando todas las categorías", Toast.LENGTH_SHORT).show();
            } else {
                categoriaSeleccionada = categoria;
                etBuscar.setText("");
                filtrarProductos(categoria);
            }
        });
    }

    private void filtrarProductos(String texto) {
        // Limpiamos todo el contenedor
        llProductos.removeAllViews();

        // Volvemos a crear y agregar el título "Productos Destacados"
        TextView tvProductosDestacados = new TextView(this);
        tvProductosDestacados.setText(R.string.productos_destacados);
        tvProductosDestacados.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_size_subtitle));
        tvProductosDestacados.setTypeface(null, android.graphics.Typeface.BOLD);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = getResources().getDimensionPixelSize(R.dimen.padding_screen);
        params.setMargins(0, margin, 0, margin);
        tvProductosDestacados.setLayoutParams(params);

        llProductos.addView(tvProductosDestacados);

        // Filtramos y agregamos solo las tarjetas que coincidan
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                    p.getCategoria().toLowerCase().contains(texto.toLowerCase())) {
                llProductos.addView(crearTarjeta(p));
            }
        }
    }

    // Lista de productos. Para agregar uno, se suma una línea acá.
    private void cargarProductos() {
        productos.add(new Producto(getString(R.string.producto_martillo), getString(R.string.categoria_herramientas), 8500, R.drawable.martillocarp));
        productos.add(new Producto(getString(R.string.producto_taladro), getString(R.string.categoria_herramientas), 68000, R.drawable.taladroperc));
        productos.add(new Producto(getString(R.string.producto_cemento), getString(R.string.categoria_construccion), 9200, R.drawable.cemento));
        productos.add(new Producto(getString(R.string.producto_latex), getString(R.string.categoria_pintura), 54000, R.drawable.latexint));
        productos.add(new Producto(getString(R.string.producto_tornillos), getString(R.string.categoria_fijaciones), 3200, R.drawable.tornillos));
        productos.add(new Producto(getString(R.string.producto_griferia), getString(R.string.categoria_sanitarios), 41000, R.drawable.grifomez));
    }

    // Recorre la lista y agrega una tarjeta por producto (elemento dinámico).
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
        Glide.with(this).load(p.getImagenResId()).into(imageView);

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

        // Evento: click en el botón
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