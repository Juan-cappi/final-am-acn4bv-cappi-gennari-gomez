package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Carrito implements Serializable {

    private static Carrito instancia;
    public List<ItemCarrito> listaItems = new ArrayList<>();

    public Carrito() {
    }

    public static synchronized Carrito getInstance() {
        if (instancia == null) {
            instancia = new Carrito();
        }
        return instancia;
    }

    public void agregarProducto(Producto producto) {
        for (ItemCarrito item : listaItems) {
            if (item.getProducto().getNombre().equals(producto.getNombre())) {
                item.sumarCantidad();
                return;
            }
        }
        listaItems.add(new ItemCarrito(producto, 1));
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemCarrito item : listaItems) {
            total = total + item.getSubtotal();
        }
        return total;
    }

    public int cantidadTotal() {
        int cantidad = 0;
        for (ItemCarrito item : listaItems) {
            cantidad = cantidad + item.getCantidad();
        }
        return cantidad;
    }

    public void vaciarCarrito() {
        listaItems.clear();
    }
}