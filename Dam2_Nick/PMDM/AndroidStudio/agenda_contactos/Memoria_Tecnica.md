# Memoria técnica: Agenda de contactos con Room

**Asignatura:** Desarrollo de aplicaciones móviles (Android)
**Autor/a:** _(escribe aquí tu nombre)_
**Tecnologías:** Kotlin · Jetpack Compose · Room · ViewModel · Navigation Compose · Material Design 3

---

## 1. Introducción y objetivo

El objetivo de este proyecto es desarrollar una aplicación Android nativa para gestionar una **agenda de contactos personales**. La app guarda los datos de forma **local** en el móvil usando **Room**, la librería de Android que facilita trabajar con SQLite. Para su uso he seguido la guía oficial de Room de la web de Android Developers (https://developer.android.com/training/data-storage/room).

Un mismo contacto puede tener **varios teléfonos, varios correos y varias direcciones**, por lo que la base de datos está diseñada de forma **normalizada (hasta 3FN)**.

---

## 2. ¿Qué hace la aplicación? (explicación general)

Dicho de forma sencilla, la app funciona así:

1. Al abrirla se muestra una **lista de contactos** ordenada por nombre. Arriba hay una **barra de búsqueda** y abajo a la derecha un botón **"+"**.
2. Con el botón **"+"** se abre un **formulario**. Ahí se escriben los datos del contacto y, con los botones "Añadir teléfono / correo / dirección", se pueden añadir tantas filas como se quiera. Al pulsar **Guardar**, todo se guarda en la base de datos.
3. Al pulsar un contacto de la lista se abre su **detalle**, con toda su información. Desde ahí:
   - Pulsando un **teléfono** se abre el marcador del móvil.
   - Pulsando un **correo** se abre la app de correo.
   - Pulsando una **dirección** se abre la app de mapas.
   - El icono del **lápiz** abre el formulario para **editar** (se pueden cambiar datos y añadir, modificar o quitar teléfonos, correos y direcciones).
   - El icono de la **papelera** pide **confirmación** y borra el contacto.
4. Todo lo que se guarda se queda en el móvil aunque se cierre la app.

---

## 3. Modelo de datos (Room)

### 3.1 Diagrama Entidad-Relación

```mermaid
erDiagram
    CONTACTOS ||--o{ TELEFONOS : "tiene"
    CONTACTOS ||--o{ CORREOS : "tiene"
    CONTACTOS ||--o{ DIRECCIONES : "tiene"

    CONTACTOS {
        long id PK
        string nombre
        string apellidos
        string empresa
        string notas
    }
    TELEFONOS {
        long id PK
        long contactoId FK
        string numero
        string etiqueta
    }
    CORREOS {
        long id PK
        long contactoId FK
        string direccion
        string etiqueta
    }
    DIRECCIONES {
        long id PK
        long contactoId FK
        string calle
        string ciudad
        string codigoPostal
        string etiqueta
    }
```

Versión en texto (por si el visor de Markdown no pinta Mermaid):

```
             +-------------+
             |  contactos  |
             |-------------|
             | id (PK)     |
             | nombre      |
             | apellidos   |
             | empresa     |
             | notas       |
             +------+------+
                    | 1
        +-----------+------------+
        | N         | N          | N
+-------+-----+ +---+--------+ +-+-------------+
|  telefonos  | |  correos   | | direcciones   |
|-------------| |------------| |---------------|
| id (PK)     | | id (PK)    | | id (PK)       |
| contactoId  | | contactoId | | contactoId    |
|   (FK)      | |   (FK)     | |   (FK)        |
| numero      | | direccion  | | calle         |
| etiqueta    | | etiqueta   | | ciudad        |
+-------------+ +------------+ | codigoPostal  |
                               | etiqueta      |
                               +---------------+
```

### 3.2 Esquema de tablas

**contactos**

| Columna | Tipo | Notas |
|---|---|---|
| id | INTEGER | Clave primaria, autogenerada |
| nombre | TEXT | Obligatorio |
| apellidos | TEXT | Opcional |
| empresa | TEXT | Opcional |
| notas | TEXT | Opcional |

**telefonos**

| Columna | Tipo | Notas |
|---|---|---|
| id | INTEGER | Clave primaria, autogenerada |
| contactoId | INTEGER | Clave foránea → `contactos.id` (`ON DELETE CASCADE`) |
| numero | TEXT | Texto, porque puede llevar `+` o espacios |
| etiqueta | TEXT | Móvil, Trabajo, Casa... |

**correos**

| Columna | Tipo | Notas |
|---|---|---|
| id | INTEGER | Clave primaria, autogenerada |
| contactoId | INTEGER | Clave foránea → `contactos.id` (`ON DELETE CASCADE`) |
| direccion | TEXT | Dirección de e-mail |
| etiqueta | TEXT | Personal, Trabajo... |

**direcciones**

| Columna | Tipo | Notas |
|---|---|---|
| id | INTEGER | Clave primaria, autogenerada |
| contactoId | INTEGER | Clave foránea → `contactos.id` (`ON DELETE CASCADE`) |
| calle | TEXT | Calle / vía |
| ciudad | TEXT | |
| codigoPostal | TEXT | Texto (puede empezar por 0) |
| etiqueta | TEXT | Casa, Trabajo... |

### 3.3 Justificación de la normalización

- **1FN:** todas las columnas contienen valores simples. No guardo listas de teléfonos dentro de una columna del contacto: cada teléfono es una fila en su tabla.
- **2FN:** todas las tablas tienen clave primaria de una sola columna (`id`), así que ningún atributo puede depender solo de una parte de la clave.
- **3FN:** en cada tabla los atributos dependen **solo de la clave primaria** y no de otros atributos no clave. Por ejemplo, los datos de la persona están únicamente en `contactos` y no se repiten en `telefonos`.

### 3.4 Integridad referencial

Cada tabla hija define una `@ForeignKey` hacia `contactos` con `onDelete = ForeignKey.CASCADE`. Si se borra un contacto, Room borra automáticamente todos sus teléfonos, correos y direcciones, evitando registros huérfanos. Además cada clave foránea tiene un `@Index` para que las consultas sean más rápidas (Room lo recomienda).

Para recuperar un contacto con todas sus listas de una vez uso `@Relation` en la clase `ContactoCompleto`:

```kotlin
data class ContactoCompleto(
    @Embedded val contacto: Contacto,
    @Relation(parentColumn = "id", entityColumn = "contactoId") val telefonos: List<Telefono>,
    @Relation(parentColumn = "id", entityColumn = "contactoId") val correos: List<Correo>,
    @Relation(parentColumn = "id", entityColumn = "contactoId") val direcciones: List<Direccion>
)
```

---

## 4. Arquitectura de la aplicación

### 4.1 Estructura de paquetes y archivos

Todo está en el paquete `com.example.agenda`:

```
com.example.agenda
├── Entidades.kt          -> @Entity (Contacto, Telefono, Correo, Direccion) y @Relation (ContactoCompleto)
├── ContactoDao.kt        -> @Dao: operaciones sobre la base de datos
├── AgendaDatabase.kt     -> @Database: base de datos de Room (singleton)
├── AgendaViewModel.kt    -> ViewModel: estado y lógica entre pantallas y BD
├── MainActivity.kt       -> Activity + navegación entre pantallas
├── PantallaLista.kt      -> pantalla de listado + búsqueda
├── PantallaDetalle.kt    -> pantalla de detalle + intents + diálogo de borrado
├── PantallaFormulario.kt -> pantalla de alta y edición
└── Tema.kt               -> tema claro/oscuro (Material 3)
```

### 4.2 Capas y flujo de datos

```
 [ Pantallas Compose ]  ──llaman a──►  [ AgendaViewModel ]  ──llama a──►  [ ContactoDao ]  ──►  [ Room / SQLite ]
          ▲                                    │                                                       │
          └────────── observan StateFlow ◄─────┴────────────── Flow<List<ContactoCompleto>> ◄──────────┘
```

Es una arquitectura sencilla de tipo **UI → ViewModel → DAO → Base de datos**, la que recomienda Android:

- **Las pantallas (UI)** solo dibujan y avisan al ViewModel de lo que hace el usuario. No conocen Room.
- **El ViewModel** mantiene el estado (lista filtrada, texto de búsqueda), sobrevive a los giros de pantalla y lanza las operaciones de escritura en corrutinas (`viewModelScope.launch`) para no bloquear la interfaz.
- **El DAO** contiene las operaciones de base de datos. Las consultas devuelven `Flow`, de modo que cuando cambia la base de datos la lista se actualiza sola, sin tener que refrescar nada manualmente.
- **La base de datos** (`AgendaDatabase`) se crea una sola vez (patrón *singleton*).

### 4.3 Los DAOs

| Método | Qué hace |
|---|---|
| `insertarContacto` | Inserta un contacto y devuelve su id |
| `actualizarContacto` | Modifica un contacto existente |
| `eliminarContacto` | Borra un contacto (y sus hijos por CASCADE) |
| `insertarTelefonos/Correos/Direcciones` | Insertan las listas de un contacto |
| `borrarTelefonosDe/CorreosDe/DireccionesDe` | Borran las listas de un contacto (`@Query` con `DELETE`) |
| `observarTodos` | `Flow` con todos los contactos y sus listas, ordenados por nombre |
| `observarPorId` | `Flow` con un contacto concreto |
| `guardarContactoCompleto` | `@Transaction`: crea o edita el contacto y reemplaza sus listas |

`guardarContactoCompleto` está marcado con `@Transaction`: todo se guarda como un bloque. Si algo falla, no se guarda nada y la base de datos no queda a medias.

### 4.4 Gestión de estado (ViewModel)

- `contactos: StateFlow<List<ContactoCompleto>>` → resultado de combinar (`combine`) la lista de la base de datos con el texto de búsqueda. Cada vez que cambia uno de los dos, se recalcula.
- `busqueda: StateFlow<String>` → texto escrito en la barra de búsqueda.
- `guardar(...)`, `eliminar(...)` → operaciones de escritura en segundo plano.
- `obtenerContacto(id)` → `Flow` de un contacto para el detalle y la edición.

En las pantallas, el estado se lee con `collectAsState()`, y el estado local de los formularios se guarda con `remember { mutableStateOf(...) }` y `mutableStateListOf(...)`.

### 4.5 Navegación

Se usa `Navigation Compose` con tres rutas:

| Ruta | Pantalla |
|---|---|
| `lista` | Listado (pantalla inicial) |
| `detalle/{id}` | Detalle del contacto |
| `formulario/{id}` | Alta (`id = 0`) o edición |

---

## 5. Requisitos base: cómo se han cumplido

### 5.1 Modelo de datos normalizado
Ver apartado 3: cuatro tablas en 3FN, claves foráneas con `CASCADE` y recuperación con `@Relation`.

### 5.2 Operaciones CRUD

| Operación | Dónde se hace |
|---|---|
| **Alta** | `PantallaFormulario` con `id = 0`. Formulario dinámico con filas añadibles/eliminables de teléfonos, correos y direcciones. |
| **Listado y consulta** | `PantallaLista` con `LazyColumn` (lista eficiente) y `PantallaDetalle` con toda la información del contacto. |
| **Actualización** | `PantallaFormulario` con el `id` del contacto: se rellena con sus datos y se pueden añadir, modificar o eliminar teléfonos, correos y direcciones. |
| **Eliminación** | Icono de papelera en `PantallaDetalle` + `AlertDialog` de confirmación. |

---

## 6. Mejoras implementadas y justificación técnica

### Mejora 1: Búsqueda y filtrado dinámico
- **Qué hace:** una barra de búsqueda en la lista filtra los contactos mientras se escribe, por nombre, apellidos, número de teléfono, etiqueta de teléfono o correo.
- **Cómo:** el texto se guarda en un `MutableStateFlow` del ViewModel y se junta con la lista de la base de datos usando `combine`. El filtrado se hace en la función `filtrar`.
- **Por qué:** así la lista se actualiza al instante y toda la lógica está en el ViewModel, no en la pantalla.

### Mejora 2: Integración con el sistema (intents implícitos)
- **Qué hace:** en el detalle, al pulsar un teléfono se abre el marcador (`ACTION_DIAL`), al pulsar un correo se abre el cliente de correo (`ACTION_SENDTO` con `mailto:`) y al pulsar una dirección se abre la app de mapas (`ACTION_VIEW` con `geo:0,0?q=`).
- **Cómo:** función `abrirIntent` que lanza el `Intent` dentro de un `try/catch`; si el móvil no tiene app capaz, se muestra un `Toast` en vez de cerrarse la app.
- **Por qué:** `ACTION_DIAL` abre el marcador con el número escrito, pero no llama directamente, por lo que **no necesita permisos** y es más seguro para el usuario.

### Mejora 3: Personalización con temas (modo claro y oscuro)
- **Qué hace:** la app se adapta automáticamente al modo claro/oscuro del móvil y, en Android 12 o superior, usa colores dinámicos del fondo de pantalla.
- **Cómo:** `AgendaTheme` en `Tema.kt` usa `isSystemInDarkTheme()` y los esquemas de color de Material 3.
- **Por qué:** mejora la experiencia de usuario y la accesibilidad (menos fatiga visual de noche) siguiendo las guías de Material Design.

---

## 7. Capturas de pantalla

> Ejecuta la app en el emulador, haz las capturas y pégalas aquí (cambia el nombre de los archivos por los tuyos).

| Flujo | Captura |
|---|---|
| Lista de contactos | `![Lista](capturas/lista.png)` |
| Búsqueda filtrando | `![Búsqueda](capturas/busqueda.png)` |
| Formulario de alta | `![Alta](capturas/alta.png)` |
| Formulario de edición | `![Edición](capturas/edicion.png)` |
| Detalle del contacto | `![Detalle](capturas/detalle.png)` |
| Diálogo de confirmación de borrado | `![Borrado](capturas/borrado.png)` |
| Modo oscuro | `![Oscuro](capturas/oscuro.png)` |

---

## 8. Conclusiones

He aprendido a diseñar una base de datos relacional normalizada, a implementarla con Room (entidades, DAO y base de datos), a conectarla con la interfaz mediante ViewModel y Flow, y a construir una interfaz completa con Jetpack Compose. Como posibles ampliaciones futuras quedarían la foto de contacto desde cámara/galería y guardar preferencias de ordenación con DataStore.

---

## 9. Anexo: guía rápida para la defensa oral (10 minutos)

Preguntas típicas y respuestas cortas:

- **¿Qué es una `@Entity`?** Una clase que representa una tabla; cada propiedad es una columna.
- **¿Qué hace el DAO?** Define las operaciones sobre la base de datos; Room genera el código.
- **¿Por qué `Flow`?** Porque observa la base de datos y avisa de cualquier cambio, y la pantalla se actualiza sola.
- **¿Por qué `suspend`?** Para ejecutar la operación en segundo plano con corrutinas sin congelar la interfaz.
- **¿Qué hace `ForeignKey.CASCADE`?** Al borrar un contacto, borra automáticamente sus teléfonos, correos y direcciones.
- **¿Para qué sirve `@Relation`?** Para traer un contacto junto con sus listas en un solo objeto (`ContactoCompleto`).
- **¿Por qué `@Transaction`?** Para que varias operaciones se guarden como un bloque: o todo o nada.
- **¿Para qué sirve el ViewModel?** Para guardar el estado y la lógica; sobrevive a los giros de pantalla.
- **¿Qué es un intent implícito?** Pedirle a Android que abra "alguna app" capaz de hacer algo (llamar, enviar correo, ver mapa).
- **¿Por qué el teléfono es `String`?** Porque puede llevar `+`, espacios o guiones y no se hacen cálculos con él.
