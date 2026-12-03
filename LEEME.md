# ArtesaniAPP · CRUD de administración

Esta versión parte del código fuente del RAR ArtesaniAPP-Entrega-Profesor entregado por el estudiante. Conserva la tienda de esa versión y añade un panel de administración separado.

## Ejecutar

Extraer ArtesaniAPP y abrir la carpeta en Android Studio. Usar el JDK de Android Studio, sincronizar Gradle y ejecutar app en Android API 24 o superior. La compilación utiliza SDK 37.

## Cuentas iniciales

Administrador: admin@artesaniapp.cl / Admin2026!
Cliente: ale@artesaniapp.cl / 123456

Crear cuenta registra únicamente clientes. Los permisos no se eligen en el formulario.

## Administrador

El acceso de administrador abre directamente su panel, sin las barras del cliente.

Artículos: listar, crear, editar y borrar. El formulario permite elegir una imagen desde los archivos de Android, escribir una categoría libre, nombre, precio en pesos chilenos y descripción opcional. Las imágenes se copian al almacenamiento interno para conservarlas aunque se retire el archivo original. Al borrar, el artículo se retira también de los carritos; los pedidos anteriores conservan su resumen.

Usuarios: buscar clientes, bloquearlos y volver a habilitarlos. Una cuenta bloqueada no puede iniciar sesión y una sesión activa pierde el acceso al detectarse el bloqueo.

## Cliente

El cliente mantiene el catálogo, búsqueda, carrusel, detalle, carrito, compra local, historial y navegación de la versión base. No dispone de botones ni acceso a pantallas administrativas. Los artículos del catálogo provienen de Room y reflejan los cambios del administrador.

## Datos

Room conserva usuarios, artículos, categorías, imágenes referenciadas, carritos y pedidos. Los carritos y pedidos se separan por cuenta. Las migraciones conservan los datos de las versiones anteriores. No hay conexión a una API ni sincronización entre instalaciones; las operaciones administrativas y los bloqueos son locales al dispositivo.

## QR y pruebas

Se conserva el lector QR de la versión base. Las pruebas instrumentadas están en app/src/androidTest; su proveedor de imagen de prueba no forma parte del APK de la aplicación.

## Estilo y cuenta del cliente

La interfaz utiliza SansSerif, barras vino, tarjetas blancas y acciones principales azules. Los colores se mantienen al cambiar el tema del teléfono. Las vistas previas utilizan el mismo tema.

El icono Información abre Mi cuenta: avatar, nombre, correo de la sesión y compras recientes con miniatura, fecha y total. Al comprar se guardan el nombre y la referencia de la imagen del artículo para conservarlos en el historial aunque después se edite o elimine del catálogo. La migración a Room 4 conserva los datos anteriores.
