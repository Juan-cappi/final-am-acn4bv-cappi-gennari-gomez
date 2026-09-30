# JSJ Ferretería – Informe de la pantalla (Parcial 1)

- **Materia:** Aplicaciones Móviles – Comisión ACN4BV
- **Profesor:** Sergio Medina
- **Integrantes:** Cappi Juan Manuel, Gennari Jonathan Marcelo, Gomez Pereyra Santiago
- **Tecnología:** Android (Java), Android Studio

---

## 1. Descripción de la app

**JSJ Ferretería** es una app de compra de productos de ferretería para clientes. Permite ver un catálogo de productos, buscarlos por nombre o categoría y agregarlos a un carrito de compras.

La app está pensada para seguir creciendo: en el futuro tendrá carrito completo con cantidades, inicio de sesión y registro. Para este parcial se eligió **una sola pantalla**, como pide la consigna: el catálogo de productos.

## 2. Pantalla elegida: Catálogo de productos (vista Cliente)

Es la pantalla principal de la app: la primera que ve el cliente al abrirla. Se eligió porque concentra la función central de la app (explorar y elegir productos) y permite usar todos los componentes pedidos en la consigna.

### Mock

<img src="docs/mock-catalogo.png" alt="Mock del catálogo" width="280">

El mock fue diseñado antes de programar la pantalla y sirvió como guía de estructura y estilo.

### Estructura de la pantalla (de arriba hacia abajo)

| Zona | Contenido | Componentes |
|---|---|---|
| Encabezado | Logo, nombre "JSJ Ferretería", ícono de carrito e ícono de usuario | `LinearLayout` horizontal, `ImageView`, `TextView` |
| Buscador | Campo "Buscar productos, marcas..." | `EditText` |
| Categorías | Carrusel horizontal con ícono y nombre de cada categoría | `HorizontalScrollView`, `LinearLayout`, `ImageView`, `TextView` |
| Productos destacados | Título y lista de tarjetas de producto | `ScrollView`, `LinearLayout` vertical, `TextView` |
| Tarjeta de producto | Imagen, nombre, categoría, precio y botón "Agregar" | Creada por código Java: `LinearLayout`, `ImageView`, `TextView`, `Button` |

El contenedor raíz de la pantalla es un `ConstraintLayout`, que ubica el encabezado, el buscador, las categorías y la lista de productos.

### Contenido

Los productos son realistas y tienen imagen propia:

| Producto | Categoría | Precio |
|---|---|---|
| Martillo | Herramientas | $ 8.500,00 |
| Taladro | Herramientas | $ 68.000,00 |
| Cemento | Construcción | $ 9.200,00 |
| Pintura Látex | Pintura | $ 54.000,00 |
| Tornillos | Fijaciones | $ 3.200,00 |
| Grifería | Sanitarios | $ 41.000,00 |

## 3. Funcionalidades y flujo de uso

1. El cliente abre la app y ve el catálogo con el encabezado, el buscador, las categorías y los productos destacados.
2. Puede deslizar horizontalmente las categorías y verticalmente la lista de productos.
3. Puede escribir en el **buscador** y la lista se filtra en tiempo real por nombre o categoría del producto.
4. Al tocar **Agregar** en un producto, este se suma al carrito y aparece un mensaje (`Toast`) que dice `Producto agregado: <nombre>`.
5. Al tocar el **ícono del carrito** del encabezado, aparece un mensaje (`Toast`) y se abre la pantalla del carrito, que recibe los productos agregados y muestra el total a pagar.

### Requisitos del parcial y dónde se cumplen

| Requisito | Dónde |
|---|---|
| ConstraintLayout | Raíz de `activity_main.xml` |
| LinearLayout vertical y horizontal | Encabezado (horizontal) y lista de productos (vertical) en `activity_main.xml`; tarjetas en `MainActivity.java` |
| Button | Botón "Agregar" de cada tarjeta |
| TextView | Título, nombre de app, categorías, nombre, categoría y precio de cada producto |
| Contenido realista con imágenes | Productos con nombre y precio reales, imagen por producto e íconos de categoría |
| Evento | `setOnClickListener` en el botón "Agregar" y en el ícono del carrito; `TextWatcher` en el buscador |
| Elemento dinámico | Las tarjetas de producto se crean por código Java (`crearTarjeta()` en `MainActivity.java`) |
| Comportamiento dinámico | Agregar productos al carrito y filtrar la lista mientras se escribe |

## 4. Diseño y organización de recursos

**Colores:** paleta roja, blanca y negra, definida en `res/values/colors.xml`.

| Nombre | Valor | Uso |
|---|---|---|
| `rojo_principal` | `#C8102E` | Botones y precios |
| `negro` | `#1A1A1A` | Textos principales |
| `blanco` | `#FFFFFF` | Fondo y texto de botones |
| `fondo_gris_claro` | `#F5F5F5` | Buscador y tarjetas |
| `texto_secundario` | `#757575` | Categorías |

**Strings:** todos los textos de la interfaz están en `res/values/strings.xml`.

**Dimensiones:** espaciados, tamaños de íconos, imágenes y textos están en `res/values/dimens.xml`.

## 5. Próximas pantallas

Fuera del alcance de este parcial, la app va a seguir creciendo con:

- **Carrito completo:** lista de productos agregados con cantidades, botón para eliminar, total a pagar y botón "Pagar".

<img src="docs/mock-carrito.png" alt="Mock del carrito" width="280">

- **Inicio de sesión y registro.**

## 6. Estado actual

| Elemento | Estado |
|---|---|
| Catálogo con productos, imágenes y botón "Agregar" | Implementado |
| Envío de productos al carrito | Implementado |
| Buscador por nombre y categoría de producto | Implementado |
| Carrusel de categorías | Solo visual, todavía sin filtrar por categoría |
| Pantalla del carrito | Parcial: muestra el total, falta la lista con cantidades y eliminar |
| Inicio de sesión y registro | Pendientes |