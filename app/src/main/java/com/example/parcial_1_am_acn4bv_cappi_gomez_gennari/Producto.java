package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;

public class Producto implements Serializable {
    private final String nombre;
    private final String categoria;
    private final double precio;

    public Producto(String nombre, String categoria, double precio) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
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



}
