package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;

public class ItemCarrito implements Serializable {

    private Producto producto;
    private int cantidad;

    // Constructor
    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    // --- ACÁ ESTÁ LA MAGIA DEL CARRITO ---

    // Calcula el total de este ítem (precio unitario * cantidad)
    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    // Método  para usar con el botón "+"
    public void sumarCantidad() {
        this.cantidad++;
    }

    // Método  para usar con el botón "-" (evita que baje de 1)
    public void restarCantidad() {
        if (this.cantidad > 1) {
            this.cantidad--;
        }
    }
}