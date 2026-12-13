package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;

public class Producto implements Serializable {
    private final String nombre;
    private final String categoria;
    private final double precio;
    private final String imagenUrl;

    public Producto(String nombre, String categoria, double precio, String imagenUrl) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.imagenUrl = imagenUrl;
    }

    public static String formatearPrecio(double valor) {
        return String.format(new java.util.Locale("es", "AR"), "$ %,.2f", valor);
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }
}
