# JSJ Ferretería

**Informe de la aplicación móvil Android (Java, Android Studio)**  
*APLICACIONES MÓVILES • COMISIÓN ACN4BV • FINAL*

| Dato | Detalle |
|---|---|
| **Materia** | Aplicaciones Móviles – Comisión ACN4BV |
| **Profesor** | Sergio Medina |
| **Integrantes** | Cappi, Juan Manuel · Gennari, Jonathan Marcelo · Gomez Pereyra, Santiago |
| **Repositorio** | `final-am-acn4bv-cappi-gennari-gomez` |
| **Tecnologías** | Android (Java), Android Studio, Firebase Authentication, Firebase Firestore, Glide, Retrofit |
| **Entrega** | Diciembre 2026 |

---

## 1. De qué trata la app

**JSJ Ferretería** es una tienda online pensada para los clientes de una ferretería de barrio. Elegimos esta temática porque es un caso real, con productos que cualquiera conoce (martillos, cemento, pintura, tornillos) y un flujo de compra claro que nos permitió integrar todos los contenidos de la materia.

La aplicación evolucionó desde un catálogo inicial en una sola pantalla hasta una versión **Final** completa y conectada a servicios en la nube:

- Catálogo dinámico conectado a Cloud Firestore (con respaldo local), buscador en tiempo real y filtro por categoría.
- Pantalla de detalle al tocar un producto y contador de unidades sobre el ícono del carrito.
- Formato de precios unificado en formato argentino (`$ 8.500,00`) en catálogo, carrito, comprobante de compra e historial de pedidos.
- Carrito compartido mediante patrón Singleton con cantidades, subtotales, total y diseño alineado al mock.
- Pantalla de compra realizada con comprobante del monto abonado.
- Login, registro y recuperación de contraseña con Firebase Authentication.
- Pantalla de perfil con correo del usuario, edición de datos personales con validación de campos vacíos, manejo de errores de carga, historial de pedidos en Firestore y cierre de sesión.
- Pantalla de manuales y guías de bricolaje que consume la API pública de Open Library con Retrofit, accesible desde el catálogo.
- Guardado del pedido en Firebase Firestore al pagar.

---

## 2. Pantallas y flujo de uso

### 2.1 Catálogo (`MainActivity`)

Es la pantalla inicial. Desde acá se llega al carrito, al login o al perfil (según haya o no una sesión iniciada) y a la sección de manuales.

<img src="docs/mock-catalogo.png" alt="Catálogo con buscador, categorías y tarjetas de producto" width="260">

*Figura 1. Catálogo con buscador, categorías y tarjetas de producto.*

| Zona | Contenido | Componentes |
|---|---|---|
| Encabezado | Logo, "JSJ Ferretería", ícono de carrito e ícono de usuario | `LinearLayout` horizontal, `ImageView`, `TextView` |
| Buscador | Campo "Buscar productos, marcas..." que filtra mientras se escribe | `EditText`, `TextWatcher` |
| Categorías | Carrusel horizontal; al tocar una se filtra y al volver a tocarla se quita el filtro | `HorizontalScrollView`, `LinearLayout`, `ImageView`, `TextView` |
| Productos destacados | Lista vertical de tarjetas armadas desde Java con imágenes cargadas desde URL | `ScrollView`, `LinearLayout` vertical |
| Tarjeta de producto | Imagen (Glide), nombre, categoría, precio y botón "Agregar" | `LinearLayout`, `ImageView`, `TextView`, `Button` |

El catálogo en Firestore tiene 15 productos. Sin conexión se muestra este **listado de respaldo**:

| Producto | Categoría | Precio |
|---|---|---|
| Martillo | Herramientas | $ 8.500,00 |
| Taladro | Herramientas | $ 68.000,00 |
| Cemento | Construcción | $ 9.200,00 |
| Pintura Látex | Pintura | $ 54.000,00 |
| Tornillos | Fijaciones | $ 3.200,00 |
| Grifería | Sanitarios | $ 41.000,00 |

**Qué pasa al usarla:**

- Al iniciar, consulta la colección `productos` en **Cloud Firestore** para actualizar el catálogo en vivo (y utiliza un listado local como respaldo si no hay conexión).
- Se puede escribir en el buscador y la lista se filtra por nombre o categoría, mostrando un aviso cuando no hay coincidencias.
- Se puede tocar una categoría del carrusel para ver solo esos productos.
- Al tocar una tarjeta se abre el **detalle del producto** (`DetalleActivity`).
- El ícono del carrito muestra un contador con las unidades agregadas.
- Al tocar **Agregar**, el producto se suma a la instancia única del carrito (`Carrito.getInstance()`) y sale un `Toast` (`"Producto agregado: ..."`).
- Al tocar el carrito se abre `CarritoActivity`.
- Al tocar el ícono de usuario se abre `PerfilActivity` si hay una sesión iniciada, o `LoginActivity` si no la hay.
- El botón **"Manuales y guías de bricolaje"** abre `ApiActivity`.

---

### 2.2 Carrito (`CarritoActivity`)

Muestra los ítems acumulados en `Carrito.getInstance()` dentro de un `RecyclerView` con diseño consistente con el mock.

<img src="docs/mock-carrito.png" alt="Carrito con controles de cantidad, eliminar y total a pagar" width="260">

*Figura 2. Carrito con controles de cantidad (+ / −), eliminar y total a pagar.*

- Si se agrega un producto que ya estaba, se suma la cantidad en lugar de duplicar la tarjeta.
- Los botones `+` y `−` cambian la cantidad (mínimo 1) y recalculan el subtotal y el total al instante en formato argentino (`$ 0.000,00`).
- Cada tarjeta tiene un botón **Eliminar**.
- Si no hay productos se muestra el mensaje **"Tu carrito está vacío"**.
- El botón **Volver al catálogo** cierra el carrito sin vaciarlo.
- Para pagar hay que haber iniciado sesión; si no, la app avisa y abre el login.
- Al tocar **Pagar** se valida que el carrito no esté vacío; si lo está, aparece un `Toast` y no se avanza.
- Si el carrito tiene productos, el pedido (usuario, productos con cantidad y subtotal, total y fecha) se registra en **Firebase Firestore**, en la colección `pedidos`. Recién cuando Firestore confirma el guardado, se vacía el carrito y se navega a la pantalla de compra realizada.

---

### 2.3 Compra realizada (`CompraActivity`)

<img src="docs/mock-compra.png" alt="Confirmación de compra con el monto abonado" width="260">

*Figura 3. Confirmación de compra con el monto abonado.*

Recibe por `Intent` el monto total (`total_pagado`) y lo muestra formateado en pesos argentinos con dos decimales. El botón **Volver al catálogo** limpia el historial de pantallas (`FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`) y regresa al catálogo con el carrito ya vacío.

---

### 2.4 Login y registro (`LoginActivity` y `RegistroActivity`)

Se abren desde el ícono de usuario del catálogo. Usan **Firebase Authentication** con correo y contraseña, con todos sus estilos, colores y dimensiones centralizados en recursos XML.

| <img src="docs/mock-login.png" alt="Inicio de sesión" width="240"> | <img src="docs/mock-register.png" alt="Registro de usuario" width="240"> |
|:-------------------------------------------------------------------:| :---: |
|                    *Figura 4. Inicio de sesión.*                    | *Figura 5. Registro de usuario.* |

- **Registro:** antes de llamar a Firebase se valida que no haya campos vacíos, que la contraseña tenga al menos 6 caracteres y que las dos contraseñas coincidan.
- **Login:** valida campos vacíos y después hace `signInWithEmailAndPassword`.
- **¿Olvidaste tu contraseña?:** valida el correo y envía el mail de restablecimiento con `sendPasswordResetEmail`.
- En ambos casos se informa el resultado con `Toast`, incluyendo el mensaje de error de Firebase si algo falla.

---

### 2.5 Perfil (`PerfilActivity`)

Se abre al tocar el ícono de usuario del catálogo cuando ya hay una sesión iniciada.

<img src="docs/mock-perfil.png" alt="Perfil con el correo del usuario y botón para cerrar sesión" width="260">

*Figura 6. Perfil del usuario.*

- Muestra el correo electrónico de la cuenta de Firebase (`FirebaseAuth.getCurrentUser()`), permite editar y guardar **nombre** y **dirección** en Firestore y consulta el historial de pedidos del usuario.
- **Validaciones y errores:** no permite guardar campos vacíos (muestra aviso con `setError` en el campo correspondiente) e informa con un `Toast` si falla la carga inicial de datos desde Firestore.
- **Estilo unificado:** los campos de texto mantienen el mismo estilo visual que la pantalla de Login dentro de una tarjeta con borde (`fondo_tarjeta`).
- El botón **Cerrar sesión** hace `signOut()`, avisa con un `Toast` y vuelve al catálogo.
- El enlace **Volver al catálogo** cierra la pantalla.
- Si por algún motivo no hay sesión, redirige a `LoginActivity`.

---

### 2.6 Manuales y guías de bricolaje (`ApiActivity`)

Se llega desde el botón **"Manuales y guías de bricolaje"** del catálogo. La pantalla tiene un botón que consulta la API pública de Open Library (`https://openlibrary.org/search.json`) y muestra una lista de libros de carpintería y bricolaje con su autor, pensada como material de consulta para los clientes de la ferretería.

<img src="docs/mock-apy-activity.png" alt="Pantalla de manuales con la portada de un libro y la lista de resultados" width="260">

*Figura 7. Manuales y guías de bricolaje, con la portada del primer resultado.*

- Primero se verifica la conexión con `ConnectivityManager`; si no hay internet se avisa en pantalla.
- La consulta se hace con **Retrofit** (interfaz `GoogleBooksApi`, conversor Gson) de forma asíncrona con `enqueue`, fuera del hilo principal.
- Se informan los estados: consultando, sin conexión, error y sin resultados.
- Si el primer libro con portada tiene `cover_i`, se arma la URL de la imagen en `covers.openlibrary.org` y se muestra con **Glide** cargándola desde internet.
- Nota: la interfaz conserva el nombre `GoogleBooksApi` porque empezamos con Google Books, que limitaba las consultas anónimas (error 429), y pasamos a Open Library, que no requiere clave.

---

### 2.7 Detalle de producto (`DetalleActivity`)

Se abre al tocar una tarjeta del catálogo.

<img src="docs/mock-detalle.png" alt="Detalle de un producto con foto, categoría, precio y botones" width="260">

*Figura 8. Detalle de producto.*

- Recibe el `Producto` (que implementa `Serializable`) por `Intent` con `putExtra` y lo lee con `getSerializableExtra`.
- Muestra la foto (Glide), el nombre, la categoría y el precio en formato argentino.
- **Agregar al carrito** suma el producto y avisa con un `Toast`; **Volver al catálogo** cierra la pantalla.
- Usa un `ConstraintLayout` dentro de un `ScrollView`.

---

## 3. Estructura del código

| Archivo | Qué hace |
|---|---|
| `MainActivity.java` | Catálogo dinámico desde Firestore (con respaldo local), buscador, filtro por categorías, tarjetas con Glide y navegación |
| `Producto.java` | Modelo del producto (nombre, categoría, precio, URL de imagen), `Serializable`, con el formato de precio |
| `DetalleActivity.java` | Detalle del producto recibido por `Intent` y botón para agregarlo al carrito |
| `ItemCarrito.java` | Un producto con su cantidad; suma, resta (mínimo 1) y calcula el subtotal |
| `Carrito.java` | Singleton (`getInstance()`) que mantiene el estado global del carrito: agrupa repetidos, calcula el total y la cantidad de unidades, y vacía ítems (`vaciarCarrito()`) |
| `CarritoActivity.java` | Arma el `RecyclerView`, muestra el total en formato argentino, valida el pago, registra el pedido en Firestore y vacía el carrito al confirmar |
| `CarritoAdapter.java` | Adaptador del `RecyclerView`: imágenes desde URL con Glide y eventos de `+`, `−` y Eliminar |
| `CompraActivity.java` | Comprobante de compra formateado y vuelta al catálogo |
| `LoginActivity.java` | Inicio de sesión con Firebase y recuperación de contraseña |
| `PerfilActivity.java` | Muestra el correo, valida y guarda datos personales en Firestore, maneja errores de carga, lista pedidos y cierra la sesión |
| `RegistroActivity.java` | Alta de usuarios con validaciones y Firebase |
| `ApiActivity.java` | Consulta la API de Open Library con Retrofit y muestra el resultado |
| `GoogleBooksApi.java` | Interfaz de Retrofit con el pedido `GET search.json` |

**Compartición y pasaje de datos entre activities:** el estado del carrito se comparte de forma centralizada entre `MainActivity` y `CarritoActivity` mediante el patrón **Singleton** (`Carrito.getInstance()`), evitando copias desincronizadas al navegar ida y vuelta. Por su parte, `CarritoActivity` envía el monto abonado a `CompraActivity` mediante `Intent` con `putExtra("total_pagado", ...)`, y `MainActivity` envía el producto elegido a `DetalleActivity` como extra `Serializable`.

---

## 4. Librerías

- **Firebase Authentication:** registro, inicio de sesión y recuperación de contraseña (proyecto `jsj-ferreteria`, configurado con `google-services.json`).
- **Firebase Firestore:** lee el catálogo de la colección `productos`, guarda los pedidos en `pedidos` y almacena datos de perfil en `usuarios`.
- **Retrofit `2.9.0` con conversor Gson:** consulta la API de Open Library en `ApiActivity`.
- **Glide `4.16.0`:** carga desde URL las imágenes de los productos en el catálogo y en el carrito (con placeholder y fallback) y la portada de los libros en `ApiActivity`.
- **RecyclerView y ConstraintLayout (AndroidX):** lista del carrito y layouts.

---

## 5. Diseño y recursos

Usamos una paleta roja, negra y blanca, parecida a la de las ferreterías, y dejamos todo centralizado en `res/values/` (evitando valores hardcodeados en los layouts como `activity_login.xml`, `activity_main.xml` y `activity_perfil.xml`):

| Archivo | Contenido |
|---|---|
| `colors.xml` | `rojo_principal` `#C8102E` (botones y precios), `negro` `#1A1A1A` (títulos), `blanco` `#FFFFFF`, `fondo_gris_claro` `#E4E4E4` (inputs y tarjetas), `texto_secundario` `#4A4A4A` (categorías), `fondo_barra` `#F0F0F0` (franja de categorías) |
| `strings.xml` | Todos los textos: nombres de productos, categorías, formularios, validaciones, mensajes `Toast` y formato de precios |
| `dimens.xml` | Márgenes, paddings, tamaños de íconos e imágenes, botones de cantidad y tamaños de texto |

---

## 6. Requisitos de la consigna

### Mínimos

| Requisito | Dónde se cumple |
|---|---|
| Varias pantallas con navegación | Catálogo → Detalle; Catálogo → Carrito → Compra; Catálogo → Login ↔ Registro; Catálogo → Perfil; Catálogo → Manuales |
| Informe por pantalla con flujo de uso y mock | Sección 2 de este informe |
| `ConstraintLayout` | Layouts de las pantallas principales |
| `LinearLayout` vertical y horizontal | Encabezado (horizontal), lista de productos (vertical) y tarjetas |
| `Button` | "Agregar", "Pagar", "Ingresar", "Registrarse", "Guardar datos", "Cerrar sesión", "Volver al catálogo" |
| `TextView` | Títulos, nombres, categorías, precios y totales |
| Contenido real con imágenes | Productos con nombre y precio reales, con foto e íconos de categoría |
| Al menos un evento | `setOnClickListener` en botones e íconos y `TextWatcher` en el buscador |
| Comportamiento dinámico | Se agregan productos al carrito, se modifican cantidades y se filtra la lista en vivo |
| Commits de todos los integrantes | Ver historial del repositorio en GitHub |

### Agregados

| Punto | Dónde |
|---|---|
| Colores, strings y dimens organizados | `colors.xml`, `strings.xml`, `dimens.xml` |
| Más interacciones | Buscador en vivo, filtro por categoría con deselección, `+/−/eliminar`, validación de carrito vacío y de perfil |
| Pasaje de datos y uso de extras | Patrón Singleton (`Carrito.getInstance()`), `Intent` con `total_pagado` y el `Producto` enviado al detalle |
| Imágenes con una biblioteca | Glide (productos en catálogo y carrito, y portadas en Manuales) |
| Imágenes desde una URL | `MainActivity`, `CarritoAdapter` y `ApiActivity` cargan imágenes remotas desde URL con Glide |
| Contenido desde una URL con una librería | `ApiActivity` consulta Open Library con Retrofit |
| Firebase Auth | `LoginActivity`, `RegistroActivity` y `PerfilActivity` (recuperar contraseña y cerrar sesión) |
| Firebase Firestore | `MainActivity` lee `productos`, `CarritoActivity` guarda en `pedidos` y `PerfilActivity` gestiona `usuarios` |
| Convención de commits | Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`) en la mayoría de los commits |

---

## 7. Estado actual

| Funcionalidad | Estado |
|---|---|
| Catálogo dinámico desde Firestore con imágenes desde URL y botón "Agregar" | Implementado |
| Buscador por nombre y categoría + filtro desde carrusel | Implementado |
| Carrito compartido (Singleton) con `RecyclerView`, cantidades, subtotales y eliminar | Implementado |
| Formato de precios argentino unificado en toda la app | Implementado |
| Validación de carrito vacío, guardado de pedido en Firestore y comprobante de compra | Implementado |
| Login, registro y recuperación de contraseña con Firebase Authentication | Implementado |
| Perfil con validación de campos, manejo de errores, datos personales e historial de pedidos | Implementado |
| Consumo de API (Open Library) con Retrofit y portadas con Glide | Implementado |
| Detalle de producto, contador del carrito y mensaje de carrito vacío | Implementado |
