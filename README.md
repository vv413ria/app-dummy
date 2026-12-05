# AppDummy v3 — G-APPDUMMY-V3
Valeria Marín Ferrándiz · 10640502

## Qué hace
Catálogo de libros con base de datos local. Se añaden libros buscando por título en
Open Library (con portada), se guardan en Room y la app funciona sin conexión: muestra un
aviso, deja marcar favoritos/leídos y sincroniza al volver la red o con pull-to-refresh.
Listado con búsqueda y filtro por autor, detalle, favoritos y permiso de cámara.

## Arquitectura
UI (@Composable) → ViewModel → LibrosRepository → LocalDataSource (Room) / RemoteDataSource (Retrofit)

- `LocalDataSource`: única clase que conoce `LibrosDao`.
- `RemoteDataSource`: los DTO no salen de aquí; devuelve `Libro` mediante `toLibro()`.
- `LibrosRepository`: la UI siempre lee de Room (fuente de verdad); la red solo escribe en Room.
  Las llamadas de red devuelven `Result<T>` con un único `llamadaSegura`.
- `AppContainer`: inyección manual con `by lazy`; los ViewModel reciben el repositorio
  (nunca un `Context`) mediante Factory.
- `ObservadorConectividad`: `callbackFlow` con `awaitClose`; alimenta `BannerSinConexion`.

## Dependencias añadidas
Room 2.8.4 (runtime, ktx, compiler con KSP) · Retrofit 3.0.0 + converter-gson · Gson 2.14.0 ·
OkHttp 5.4.0 + logging-interceptor · Coil 3.3.0 (compose + network-okhttp, comparte el
OkHttpClient de Retrofit). Sin Hilt ni Koin.

## Permisos declarados
- `INTERNET`: consultar Open Library y cargar portadas.
- `ACCESS_NETWORK_STATE`: detectar si hay conexión para el banner y la sincronización.
- `CAMERA`: pantalla de gestión de permisos (de la v2).

## Base de datos
Tabla `libros`: id (PK, `OL…W`), titulo, autor, year, isbn, cover, es_favorito, leido,
actualizado_en. Esquema exportado en `app/schemas/` (versiones 1 y 2).
**Cambio de versión 1 → 2:** añadir `actualizado_en` cambia el esquema. Uso
`fallbackToDestructiveMigration(dropAllTables = true)`: al actualizar se borra y recrea la
base de datos, sin migración manual. Es aceptable porque los datos se recuperan de la API,
pero se perderían favoritos o libros añadidos a mano.

## Decisiones propias
1. `observarAutores()` es un Flow desde SQL (`SELECT DISTINCT autor`): los chips de filtro
   se actualizan solos al añadir libros, sin calcularlos en memoria.
2. El id de Open Library se recorta a `OL…W` (`substringAfterLast('/')`) para usarlo como
   clave primaria limpia.
3. La búsqueda por título y autor se resuelve en SQL (`observarPorTitulo`) con
   `debounce` y `flatMapLatest`, sin filtrar listas en memoria.

## Limitaciones conocidas
- Sin migraciones reales: cada cambio de esquema borra los datos locales.
- Solo se sincroniza por ISBN: un libro sin ISBN o no encontrado queda sin refrescar.
- Caducidad fija de 24 h y 300 ms de pausa entre peticiones; sin reintentos automáticos.
- Un libro añadido a mano usa un id `manual-<isbn>`, distinto del `OL…W` de la API.