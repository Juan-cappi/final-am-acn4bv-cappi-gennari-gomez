package com.example.parcial_1_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// la implementacion de la clase Serializable se usa para que intent deje navegar los datos de la clase.
public class Carrito implements Serializable {
    List <Producto> listaProducto = new ArrayList<>();

    public void agregarProducto(Producto producto){
        listaProducto.add(producto);
    }

    public double calcularTotal(){
        double total = 0;
        for (Producto p : listaProducto) {
            total = total + p.getPrecio();
        }
        return total;
    }

    public void vaciarCarrito(){
        listaProducto.clear();
    }
}
