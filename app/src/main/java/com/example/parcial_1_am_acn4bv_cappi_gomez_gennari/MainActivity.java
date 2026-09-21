package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

    private Carrito miCarrito = new Carrito();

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

        //cree la variable java y la enlace a XML
        ImageView ivCarrito = findViewById(R.id.ivCarrito);

        // Le asigno un escuchado de eventos al carrito

        ivCarrito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Con el metodo onClick, cuando hace click en el carrito dispara esta accion de mostrar el mensaje mediante el Toast Make
                Toast.makeText(MainActivity.this, "Abriendo carrito de JSJ ", Toast.LENGTH_SHORT).show();

                // esta es la instancia para navegar a la vista del carrito cuando hace click en el carrito de la pantalla principal.
                Intent intent = new Intent(MainActivity.this, CarritoActivity.class);
                // el put lleva la lista de productos a la nueva vista.
                intent.putExtra("paquete_carrito",miCarrito);
                startActivity(intent);
            }
        });
    }

    // Lista de productos. Para agregar uno, se suma una línea acá.
    private void cargarProductos() {
        productos.add(new Producto("Martillo carpintero", "Herramientas", 8500, R.drawable.martillocarp));
        productos.add(new Producto("Taladro percutor 750W", "Herramientas", 68000, R.drawable.taladroperc));
        productos.add(new Producto("Cemento 50 kg", "Construcción", 9200, R.drawable.cemento));
        productos.add(new Producto("Látex interior 20 L", "Pintura", 54000, R.drawable.latexint));
        productos.add(new Producto("Caja de tornillos x100", "Fijaciones", 3200, R.drawable.tornillos));
        productos.add(new Producto("Grifería mezcladora", "Sanitarios", 41000, R.drawable.grifomez));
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
        imageView.setImageResource(p.getImagenResId());

        int imageSize = (int) (100 * getResources().getDisplayMetrics().density);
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
        tvNombre.setTextSize(16);
        tvNombre.setTextColor(ContextCompat.getColor(this, R.color.negro));

        TextView tvCategoria = new TextView(this);
        tvCategoria.setText(p.getCategoria());
        tvCategoria.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));

        TextView tvPrecio = new TextView(this);
        tvPrecio.setText(String.format(new Locale("es", "AR"), "$ %,.2f", p.getPrecio()));
        tvPrecio.setTextSize(18);
        tvPrecio.setTextColor(ContextCompat.getColor(this, R.color.rojo_principal));
        tvPrecio.setTypeface(null, android.graphics.Typeface.BOLD);


        Button btnAgregar = new Button(this);
        btnAgregar.setText("Agregar");
        btnAgregar.setTextColor(ContextCompat.getColor(this, R.color.blanco));
        btnAgregar.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.rojo_principal)));

        // Evento: click en el botón
        btnAgregar.setOnClickListener(v ->{

            // agregue el metodo de agregar al carrito para que cuando aprete el boton el producto viaje hasta el carritoActivity

                    miCarrito.agregarProducto(p);
                    Toast.makeText(this, p.getNombre() + " agregado al carrito", Toast.LENGTH_SHORT).show();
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