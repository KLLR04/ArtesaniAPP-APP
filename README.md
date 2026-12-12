# ArtesaniApp

Aplicación Android para una tienda de artesanías chilenas, con un panel de
administración y un backend de microservicios que la alimenta por una API REST.

Este repositorio contiene **los dos códigos fuente** de la entrega:

| Carpeta | Qué es |
|---|---|
| `app/` | **Aplicación móvil** (Android, Kotlin + Jetpack Compose). Consume la API. |
| `backend/` | **API backend** (Spring Boot, arquitectura de microservicios). |

---

## Aplicación móvil (`app/`)

Tienda para el cliente (catálogo, búsqueda, carrusel, detalle, carrito, compra,
historial y **lector QR**) y un panel de **administración** (CRUD de artículos y
bloqueo de usuarios). La app ya **consume la API**: el catálogo, el inicio de
sesión, los pedidos y las imágenes vienen del backend.

**Tecnologías**

- Kotlin · Jetpack Compose · Material 3
- Navigation Compose (con animaciones de transición entre pantallas)
- **Room** — base de datos local del dispositivo (datos que no dependen de la API)
- **Retrofit** + Gson + OkHttp — consumo de la API REST
- Lector QR con ML Kit (ZXing de respaldo)
- Fuente propia Poppins, paleta vino `#722F37` / azul `#00008B` / blanco

**Dónde vive el consumo de la API** (carpeta `app/src/main/java/com/example/artesaniapp/`)

- `api/` — interfaces Retrofit (`ArtesaniApi`, `ClienteApi`, `ModelosApi`) y el cliente HTTP con el token JWT
- `repository/TiendaApiRepository.kt` — habla con la API y entrega los datos a la interfaz

**Dirección de la API**

La URL base es la única línea que cambia según dónde corra el backend. Por
defecto apunta a `http://10.0.2.2:8080/` (el PC visto desde el emulador de
Android). Para un teléfono físico, define en `gradle.properties`:

```
artesaniapp.apiUrl=http://IP_DEL_PC:8080/
```

**Correr la app**

Abrir la carpeta `app/` (o la raíz) en Android Studio, usar el JDK de Android
Studio, sincronizar Gradle y ejecutar en un emulador o teléfono con Android 7
(API 24) o superior. Compila con SDK 37.

---

## Backend (`backend/`)

API REST en **Spring Boot** con arquitectura de **microservicios**. Cada
microservicio tiene su propia base de datos (patrón *database-per-service*).

| Servicio | Puerto | Para qué |
|---|---|---|
| `eureka-server` | 8761 | Descubrimiento de servicios (registro) |
| `api-gateway` | 8080 | Puerta de entrada única; la app solo habla con este |
| `ms-usuario` | 8081 | Usuarios, registro, login, JWT, bloqueo (`db_usuarios`) |
| `ms-catalogo` | 8082 | Artículos, categorías, imágenes, stock (`db_catalogo`) |
| `ms-pedidos` | 8083 | Carritos y pedidos (`db_pedidos`) |

**Seguridad**

- Contraseñas cifradas con **BCrypt** (no se guardan en texto plano)
- Autenticación con **JWT** (token que la app envía en cada petición)

**Base de datos**

MySQL/MariaDB en el puerto **3308** (usuario `root`, sin contraseña en
desarrollo). Las bases `db_usuarios`, `db_catalogo` y `db_pedidos` se crean solas
al arrancar.

**Correr el backend** (requiere Java 17 y MySQL en 3308)

Arrancar en este orden, cada uno con `mvnw spring-boot:run` desde su carpeta:

1. `eureka-server` (esperar ~30 s a que registre)
2. `ms-usuario`, `ms-catalogo`, `ms-pedidos`
3. `api-gateway`

> Las variables `JWT_SECRET` e `INTERNAL_API_KEY` tienen un valor por defecto
> solo para desarrollo; en producción deben definirse como variables de entorno.

---

## Cuentas iniciales (para probar)

- **Administrador:** `admin@artesaniapp.cl` / `Admin2026!`
- **Cliente:** `ale@artesaniapp.cl` / `123456`

Crear cuenta desde la app registra únicamente clientes.
