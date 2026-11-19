package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// la implementacion de la clase Serializable se usa para que intent deje navegar los datos de la clase.
public class Carrito implements Serializable {

    // 1) CAMBIO: Ahora la lista guarda los "envoltorios" ItemCarrito
    public List<ItemCarrito> listaItems = new ArrayList<>();

    public void agregarProducto(Producto producto) {
        // 2) LÓGICA NUEVA: Buscamos si el producto ya está en el carrito
        for (ItemCarrito item : listaItems) {
            // Comparamos por nombre (o podría ser por ID si tuvieran)
            if (item.getProducto().getNombre().equals(producto.getNombre())) {
                item.sumarCantidad(); // Si ya existe, solo sumamos 1 a su cantidad
                return; // Cortamos la función para que no lo agregue duplicado
            }
        }

        // Si recorrió toda la lista y no lo encontró, lo agrega como nuevo con cantidad 1
        listaItems.add(new ItemCarrito(producto, 1));
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemCarrito item : listaItems) {
            // 3) MATEMÁTICA REAL: Suma el subtotal (precio base * cantidad actual)
            total = total + item.getSubtotal();
        }
        return total;
    }

    public void vaciarCarrito() {
        listaItems.clear();
    }
}