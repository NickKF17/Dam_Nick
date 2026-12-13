# Decisiones técnicas y su justificación

Proyecto: Agenda de contactos (Kotlin · Vistas XML · Room)

> Explica **qué decidí, por qué, y qué se pierde con cada decisión**. Sirve de apoyo para la defensa oral.

---

## 0. Cambio de rumbo: de Jetpack Compose a vistas XML

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **Pasar de Compose a vistas XML + RecyclerView** | Tu proyecto se creó con la plantilla *Empty Views Activity* (sin Compose). Convertirlo habría exigido casar versiones de Kotlin, del compilador de Compose y de KSP con AGP 9, que es lo que más falla. XML evita ese riesgo y es más directo para un principiante. | Más archivos (layouts y adaptador). El enunciado admite `RecyclerView` o `LazyColumn`, así que no pierde puntos. |
| **Reutilizar entidades, DAO y base de datos sin cambios** | Room no depende de la interfaz. | — |

---

## 1. Base de datos (Room)

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **4 tablas** (contactos, telefonos, correos, direcciones) | El enunciado exige 3FN y varias vías de comunicación por contacto. Una lista dentro de una columna rompe la 1FN. | Más tablas y más código. |
| **Relación 1:N** con `contactoId` | Un contacto tiene muchos teléfonos/correos/direcciones; cada uno pertenece a un solo contacto. | — |
| **`ForeignKey.CASCADE`** | Lo pide el enunciado. Al borrar un contacto se borran solos sus datos dependientes. | Borrar es irreversible (por eso hay diálogo de confirmación). |
| **`@Index("contactoId")`** | Room avisa con un warning si falta; además acelera consultas. | Algo más de espacio (despreciable). |
| **`@Relation` + `ContactoCompleto`** | Recupera un contacto con todas sus listas de una vez, como pide el enunciado. | Requiere `@Transaction` en las consultas. |
| **Teléfono y código postal como `String`** | Pueden llevar `+`, espacios o un 0 inicial; no se calcula con ellos. | No se valida el formato. |
| **`etiqueta` como texto libre** | Más simple que una tabla de etiquetas. | Menos normalización estricta. |
| **`exportSchema = false`** | Evita configurar la exportación del esquema. | En un proyecto real con migraciones convendría activarlo. |
| **`version = 1`, sin migraciones** | Es la primera versión. | Si cambias las tablas, sube la versión y migra (o desinstala la app del emulador). |

---

## 2. DAO

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **`abstract class` en vez de `interface`** | Necesitaba una función con código (`guardarContactoCompleto`). | La guía usa interfaces; es una variante válida. |
| **`guardarContactoCompleto` con `@Transaction`** | Guarda contacto y listas como un bloque: todo o nada. | — |
| **Editar = borrar listas antiguas y reinsertar** | Estrategia más simple: el usuario puede añadir, cambiar o quitar filas y todo queda sincronizado. | Los `id` de teléfonos/correos/direcciones cambian en cada edición (nada más los referencia). |
| **`Flow` en lecturas, `suspend` en escrituras** | La guía lo recomienda: la pantalla se actualiza sola y no se bloquea la interfaz. | Hay que entender un poco de corrutinas. |
| **`COLLATE NOCASE` al ordenar** | "ana" y "Ana" se ordenan juntas. | — |

---

## 3. Arquitectura

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **UI → ViewModel → DAO → Room** | Arquitectura recomendada por Android; las pantallas no conocen Room. | — |
| **`AndroidViewModel`** | Necesito el contexto de la app para crear la base de datos, sin añadir Hilt. | Algo menos testeable. |
| **Sin capa de repositorio** | En un proyecto de este tamaño sería una capa más sin beneficio claro. | En una app mayor sí la añadiría. |
| **`LiveData` (con `asLiveData()`) en el ViewModel** | La Activity solo hace `observe(this) { ... }` y Android gestiona el ciclo de vida. Es lo más sencillo en vistas XML. | Mezclo `Flow` (en el DAO) y `LiveData` (en el ViewModel). |
| **Una `Activity` por pantalla, navegando con `Intent`** | Es lo más simple y lo que suele verse en clase; evita Fragments y Navigation Component. | Si la app creciera, usaría Fragments + Navigation. |
| **Cada Activity tiene su propio ViewModel** (`by viewModels()`) | No hay que compartir estado: los datos viven en la base de datos y cada pantalla los observa. | Se pierde el texto de búsqueda al salir de la app (aceptable). |
| **Callback `alTerminar` en `guardar` y `eliminar`** | Si la Activity se cerrase antes de acabar, el ViewModel se destruiría y podría cancelar el guardado a medias. | Un parámetro más en las funciones. |
| **Singleton de la base de datos** | Abrir varias instancias es caro y da problemas. | Un poco más de código (`@Volatile` + `synchronized`). |
| **Todo en un único paquete** | Menos carpetas, más fácil de seguir. | En un proyecto real separaría en `data` y `ui`. |

---

## 4. Interfaz

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **ViewBinding** en lugar de `findViewById` | Acceso a las vistas por nombre, con comprobación al compilar (menos errores). | Hay que activarlo en `build.gradle.kts`. |
| **`RecyclerView` + adaptador con `notifyDataSetChanged()`** | Lista eficiente (lo pide el enunciado) y el adaptador más sencillo de entender. | `DiffUtil` sería más fino y con animaciones; lo descarté por complejidad. |
| **Formulario único para alta y edición** | Sin id → nuevo; con id → edición. Evita duplicar código. | — |
| **Filas dinámicas con layouts propios** (`fila_telefono.xml`...) | Se inflan y se añaden al contenedor al pulsar "Añadir". Es la forma clásica de hacer formularios dinámicos en XML. | Hay que guardar cada fila en una lista para leerla al guardar. |
| **`AlertDialog` de confirmación al borrar** | Lo pide el enunciado. | Un toque más para el usuario. |
| **Validación mínima: solo el nombre es obligatorio** | Un contacto sin nombre no tiene sentido. | No se valida el formato del correo ni del teléfono. |
| **Descartar filas vacías al guardar** | Si el usuario añade una fila y no la rellena, no se guarda basura. | — |
| **`MaterialToolbar` como vista normal (sin `setSupportActionBar`)** | Funciona con temas con o sin ActionBar, sin crashes. | Si el tema trajese ActionBar, habría dos barras (solo es estético). |
| **Textos escritos directamente en los layouts** | Más fácil de leer para un principiante. | Android Studio avisará con warnings; lo correcto sería usar `strings.xml`. |
| **Iconos del sistema (`@android:drawable/...`)** | No hay que crear ni importar recursos. | Menos personalizables. |
| **`fitsSystemWindows="true"` en cada layout** | Evita que el contenido quede bajo la barra de estado en Android recientes. | Es una solución simple; lo moderno sería gestionar los *insets* a mano. |

---

## 5. Mejoras elegidas (3 puntos)

| Mejora | Por qué la elegí | Detalle clave |
|---|---|---|
| **Búsqueda y filtrado dinámico** | Fácil de explicar, aprovecha el `Flow` existente y muestra el papel del ViewModel. | Filtra por nombre, apellidos, número, etiqueta y correo. |
| **Intents implícitos** (llamar, correo, mapa) | Aporta valor real al usuario y es corto de implementar. | `ACTION_DIAL` y **no** `ACTION_CALL`: no necesita permisos. `try/catch` por si no hay app. |
| **Preferencias de usuario (SharedPreferences): ordenar por nombre o apellido** | Aparece expresamente en el enunciado y es código propio, no depende de la plantilla. Es corto y fácil de explicar. | Guarda solo un ajuste; no se ha hecho la vista compacta/detallada. |
| **Tema Material claro/oscuro** | Casi no requiere código: se apoya en `Theme.Material3.DayNight` de la plantilla. | **Hay que comprobar** que tu `themes.xml` use un tema DayNight y hacer la captura en modo oscuro. Si la defiendes, explica que lo aportan los temas de Material, no código propio. |

**Mejoras que NO hice:**
- **Foto de contacto:** requiere permisos, cámara o galería y guardar rutas de imagen; muchos puntos de fallo para un principiante.
- **DataStore:** usé `SharedPreferences`, que es más simple y también está admitido en el enunciado. DataStore es más moderno (asíncrono, basado en corrutinas) pero exige más configuración.
- Preferí tres mejoras sólidas antes que cinco a medias.

---

## 6. Comentarios y documentación

| Decisión | Por qué |
|---|---|
| **Comentarios abundantes** explicando el qué y el porqué | Lo pediste expresamente; además te ayudan a defenderlo. |
| **Lenguaje de principiante** | Para que puedas explicarlo con tus palabras. |
| **Memoria en Markdown** | Lo pediste así. |
| **Diagrama E-R en Mermaid y en texto** | Algunos visores no pintan Mermaid. |
| **Capturas y nombre como huecos a rellenar** | No puedo ejecutar la app. |
| **Guía de Gradle y manifest aparte** | Son cambios en tu proyecto, no parte de la app. |

---

## 7. Limitaciones y cosas a verificar

- **El código no se ha compilado ni ejecutado** (no tengo Android Studio aquí). He comprobado que los layouts son XML válido y que cada id que usa el código existe, pero pueden quedar errores pequeños.
- **Versiones de Gradle:** KSP 2.3.13 y Room 2.8.5 son las últimas estables que encontré; las demás (lifecycle, recyclerview) son versiones conocidas y válidas, y Studio puede sugerirte otras más nuevas. No he visto tu `app/build.gradle.kts`.
- **Paquete:** uso `com.example.agenda`; cámbialo por el tuyo si es otro.
- **Giro de pantalla en el formulario:** si lo giras con filas dinámicas añadidas, se recargan desde la base de datos y pierdes lo que no hayas guardado.
- **Guía de Room de Android:** seguí sus patrones (Entity, DAO, Database, `@Relation`, Flow), pero no la consulté durante esta sesión. Compárala por si tu profesor exige algo concreto.

---

## 8. Posibles preguntas de defensa sobre estas decisiones

- **¿Por qué XML y no Compose?** Tu proyecto es de vistas; XML es más directo para empezar y el enunciado admite `RecyclerView`.
- **¿Por qué 4 tablas?** Para cumplir 3FN y permitir varias vías de comunicación.
- **¿Por qué `CASCADE`?** Para no dejar registros huérfanos al borrar.
- **¿Por qué `LiveData` si el DAO devuelve `Flow`?** `asLiveData()` adapta el flujo para que la Activity lo observe respetando su ciclo de vida.
- **¿Por qué `alTerminar`?** Para no cerrar la pantalla antes de que termine el guardado.
- **¿Por qué `ACTION_DIAL` y no `ACTION_CALL`?** No necesita permisos y el usuario confirma la llamada.
- **¿Por qué `SharedPreferences` y no DataStore?** Por simplicidad: es un solo ajuste. DataStore sería mejor en una app mayor, porque es asíncrono y seguro con corrutinas.
- **¿Por qué ordenas en el ViewModel y no con `ORDER BY` en el DAO?** Porque la lista ya se filtra en el ViewModel; ordenar ahí permite combinar búsqueda y orden sin duplicar consultas.
- **¿Qué mejorarías?** Repositorio, validación de formato, migraciones, `DiffUtil`, foto de contacto y pasar las preferencias a DataStore.
