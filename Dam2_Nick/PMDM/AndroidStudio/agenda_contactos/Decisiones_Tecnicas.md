# Decisiones técnicas y su justificación

Proyecto: Agenda de contactos (Kotlin · Jetpack Compose · Room)

> Este documento explica **qué decidí, por qué, y qué se pierde con cada decisión**.
> Es útil como apoyo para la defensa oral y para el apartado de justificación técnica de la memoria.

---

## 1. Base de datos (Room)

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **4 tablas** (contactos, telefonos, correos, direcciones) en vez de una sola | El enunciado exige 3FN y varias vías de comunicación por contacto. Meter una lista en una columna rompe la 1FN. | Más tablas y más código. |
| **Relación 1:N** con `contactoId` como clave foránea | Un contacto tiene muchos teléfonos/correos/direcciones; cada uno pertenece a un solo contacto. | — |
| **`ForeignKey.CASCADE`** en `onDelete` | Lo pide el enunciado. Al borrar un contacto se borran solos sus datos dependientes: no hay registros huérfanos y no hay que escribir código de limpieza. | Borrar es irreversible (por eso hay diálogo de confirmación). |
| **`@Index("contactoId")`** | Room avisa con un warning si falta en una clave foránea; además acelera las consultas. | Ocupa un poco más de espacio (despreciable aquí). |
| **`@Relation` + `ContactoCompleto`** | Recupera un contacto con todas sus listas de una vez, como pide el enunciado. | Hay que usar `@Transaction` en las consultas que lo devuelven. |
| **Teléfono y código postal como `String`** | Pueden llevar `+`, espacios, guiones o un 0 inicial; no se hacen cálculos con ellos. | No se valida el formato. |
| **`etiqueta` como texto libre** | Más simple que una tabla de etiquetas; el enunciado pide una "etiqueta descriptiva". | Menos normalización estricta (pueden escribirse etiquetas distintas para lo mismo). |
| **`exportSchema = false`** | Evita configurar la exportación del esquema; no hace falta en un proyecto pequeño. | En un proyecto real con migraciones convendría activarlo. |
| **`version = 1`, sin migraciones** | Es la primera versión de la base de datos. | Si cambias las tablas, hay que subir la versión y escribir migración (o reinstalar la app en el emulador). |

---

## 2. DAO

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **`abstract class` en vez de `interface`** | Necesitaba una función con código dentro (`guardarContactoCompleto`). Con clase abstracta se mezclan funciones abstractas y normales. | La guía de Room usa interfaces; es una variante válida pero algo menos habitual. |
| **`guardarContactoCompleto` con `@Transaction`** | Guarda el contacto y todas sus listas como un bloque: o todo o nada. | — |
| **Editar = borrar las listas antiguas y reinsertar las nuevas** | Es la estrategia más simple: el usuario puede añadir, cambiar o quitar filas y todo queda sincronizado. | Los `id` de teléfonos/correos/direcciones cambian en cada edición. No importa porque nada más los referencia. Un diseño más fino compararía y actualizaría solo lo modificado. |
| **`Flow` en las consultas de lectura** | Observa la base de datos: si algo cambia, la pantalla se actualiza sola sin refrescar a mano. | Hay que entender un poco de corrutinas/flujos. |
| **`suspend` en las escrituras** | Se ejecutan fuera del hilo principal: la interfaz no se congela. | — |
| **`COLLATE NOCASE` al ordenar por nombre** | "ana" y "Ana" se ordenan juntas, sin distinguir mayúsculas. | — |

---

## 3. Arquitectura

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **UI → ViewModel → DAO → Room** | Es la arquitectura que recomienda Android. Las pantallas no conocen Room y el ViewModel sobrevive a los giros de pantalla. | — |
| **`AndroidViewModel`** | Necesito el contexto de la aplicación para crear la base de datos, y así no hace falta añadir Hilt. | Algo menos testeable. |
| **Sin capa de repositorio** | En un proyecto de este tamaño sería una capa más sin beneficio claro. | En una app mayor sí la añadiría. |
| **Un único ViewModel compartido por las 3 pantallas** | Más fácil de entender; los datos están siempre sincronizados. | En una app grande sería mejor uno por pantalla. |
| **`combine` + `stateIn`** para la lista | Junta la lista de la base de datos con el texto de búsqueda y se recalcula sola cuando cambia cualquiera de los dos. | — |
| **Patrón singleton en `AgendaDatabase`** | Abrir varias instancias de la base de datos es caro y puede dar problemas. | Un poco más de código (`@Volatile` + `synchronized`). |
| **Todo en un único paquete** (`com.example.agenda`) | Menos carpetas, más fácil de seguir para un principiante. | En un proyecto real separaría en `data`, `ui`, etc. |

---

## 4. Interfaz

| Decisión | Por qué | Contrapartida |
|---|---|---|
| **Jetpack Compose** en vez de XML + `RecyclerView` | Es lo que usa hoy la plantilla de Android Studio; el enunciado admite `LazyColumn`; hay menos archivos y menos código. | Si tu asignatura trabajó con XML, el estilo es distinto. |
| **Navigation Compose con 3 rutas** (`lista`, `detalle/{id}`, `formulario/{id}`) | Es la forma estándar de moverse entre pantallas en Compose. | — |
| **Un único formulario para alta y edición** (`id == 0` → nuevo) | Evita duplicar código. | — |
| **Reutilizar las entidades de Room en el estado del formulario** | Es más corto que crear clases aparte. | Mezcla modelo de datos y estado de pantalla; en un proyecto grande los separaría. |
| **`mutableStateListOf`** para las listas dinámicas | Compose detecta cuando se añaden o quitan elementos y redibuja. | — |
| **`LazyColumn`** en la lista | Solo dibuja los elementos visibles: eficiente, como pide el enunciado. | — |
| **`AlertDialog` de confirmación** al borrar | Lo pide el enunciado para evitar pérdidas accidentales. | Un toque más para el usuario. |
| **Validación mínima: solo el nombre es obligatorio** | Un contacto sin nombre no tiene sentido en una agenda. | No se valida el formato del correo ni del teléfono. |
| **Descartar filas vacías al guardar** | Si el usuario pulsa "añadir teléfono" y no escribe nada, no se guarda una fila vacía. | — |

---

## 5. Mejoras elegidas (3 puntos)

| Mejora | Por qué la elegí | Detalle clave |
|---|---|---|
| **Búsqueda y filtrado dinámico** | Es fácil de explicar, aprovecha el `Flow` que ya existía y muestra bien el papel del ViewModel. | Filtra por nombre, apellidos, número, etiqueta de teléfono y correo. |
| **Intents implícitos** (llamar, correo, mapa) | Aporta valor real al usuario y es corto de implementar. | Uso `ACTION_DIAL` y **no** `ACTION_CALL`: abre el marcador sin llamar solo, y **no necesita permisos**. Va dentro de `try/catch` por si no hay app para esa acción. |
| **Tema claro/oscuro (Material 3)** | Es muy corto y se adapta solo al sistema. | Usa colores dinámicos en Android 12 o superior. |

**Mejoras que NO hice:**

- **Foto de contacto (cámara/galería):** requiere permisos, gestionar archivos y guardar rutas de imagen. Hay muchos puntos de fallo para un principiante.
- **Preferencias con DataStore/SharedPreferences:** se pueden añadir después.
- Preferí entregar tres mejoras sólidas antes que cinco a medias.

---

## 6. Comentarios y documentación

| Decisión | Por qué |
|---|---|
| **Comentarios abundantes** en todo el código, explicando el qué y el porqué | Lo pediste expresamente; además te sirven para defenderlo. |
| **Lenguaje de principiante** en los comentarios | Para que puedas explicarlo con tus palabras. |
| **Memoria en Markdown** | Lo pediste así. |
| **Diagrama E-R en Mermaid y también en texto** | Algunos visores de Markdown no pintan Mermaid. |
| **Capturas y nombre como huecos a rellenar** | No puedo ejecutar la app ni hacer capturas reales. |

---

## 7. Limitaciones y cosas a verificar

- **El código no se ha compilado ni ejecutado.** Puede haber algún error pequeño de importación o de versión.
- **Las versiones de Gradle son orientativas.** La versión de KSP debe encajar con tu versión de Kotlin.
- **La guía de Room de Android:** seguí sus patrones (Entity, DAO, Database, `@Relation`, Flow), pero no la consulté en la web durante esta sesión. Compárala con tu código por si tu profesor exige algo concreto.
- **`build_gradle_app_fragmentos.md` no es un archivo de la app:** es una guía de configuración. Sus fragmentos hay que copiarlos a los `build.gradle.kts` de tu proyecto.

---

## 8. Posibles preguntas de defensa sobre estas decisiones

- **¿Por qué 4 tablas?** Para cumplir 3FN y permitir varias vías de comunicación por contacto.
- **¿Por qué `CASCADE`?** Para no dejar registros huérfanos al borrar un contacto.
- **¿Por qué una clase abstracta en el DAO?** Para poder escribir una función con lógica (`guardarContactoCompleto`) dentro del DAO.
- **¿Por qué borrar y reinsertar las listas al editar?** Es la estrategia más simple y mantiene sincronizado el formulario con la base de datos; la contrapartida es que cambian los ids.
- **¿Por qué `ACTION_DIAL` y no `ACTION_CALL`?** No necesita permisos y el usuario confirma la llamada.
- **¿Por qué un solo ViewModel?** Simplicidad y datos sincronizados entre pantallas.
- **¿Qué mejorarías?** Añadiría repositorio, validación de formato, migraciones, foto de contacto y preferencias con DataStore.
