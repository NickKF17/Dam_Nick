# Memoria técnica: Agenda de contactos con Room

**Asignatura:** PMDM (Programación multimedia y dispositivos móviles)
**Autor/a:** Nick Constante


---

## 1. Introducción y objetivo

El objetivo es desarrollar una aplicación Android nativa para gestionar una **agenda de contactos personales**. Los datos se guardan de forma **local** con **Room**, la librería de Android que facilita trabajar con SQLite. Para su uso he seguido la guía oficial de Room de Android Developers (https://developer.android.com/training/data-storage/room).

Un mismo contacto puede tener **varios teléfonos, correos y direcciones**, por lo que la base de datos está diseñada de forma **normalizada (hasta 3FN)**.

---

## 2. ¿Qué hace la aplicación?

1. Al abrirla se muestra la **lista de contactos** ordenada por nombre, con una **barra de búsqueda** arriba y un botón **"+"** abajo a la derecha.
2. Con **"+"** se abre un **formulario**. Con los botones "Añadir teléfono / correo / dirección" se añaden tantas filas como se quiera. Al pulsar **Guardar** todo se guarda en la base de datos.
3. Al pulsar un contacto se abre su **detalle**. Desde ahí:
   - Pulsar un **teléfono** abre el marcador.
   - Pulsar un **correo** abre la app de correo.
   - Pulsar una **dirección** abre el mapa.
   - **Editar** abre el formulario relleno, donde se puede cambiar todo y añadir o quitar filas.
   - **Eliminar** pide **confirmación** y borra el contacto.
4. Todo se conserva en el móvil aunque se cierre la app.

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

- **1FN:** todas las columnas tienen valores simples. No guardo listas dentro de una columna: cada teléfono es una fila en su tabla.
- **2FN:** todas las tablas tienen clave primaria de una sola columna (`id`), así que ningún atributo depende solo de una parte de la clave.
- **3FN:** en cada tabla los atributos dependen **solo de la clave primaria**. Los datos de la persona están solo en `contactos` y no se repiten en las demás.

### 3.4 Integridad referencial

Cada tabla hija define una `@ForeignKey` hacia `contactos` con `onDelete = ForeignKey.CASCADE`: al borrar un contacto, Room borra sus teléfonos, correos y direcciones y no quedan registros huérfanos. Cada clave foránea lleva un `@Index` (Room lo recomienda y acelera las consultas).

Para recuperar un contacto con todas sus listas uso `@Relation` en `ContactoCompleto`:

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

### 4.1 Estructura de archivos

```
app/src/main
├── java/.../agenda
│   ├── Entidades.kt          -> @Entity (Contacto, Telefono, Correo, Direccion) y @Relation (ContactoCompleto)
│   ├── ContactoDao.kt        -> @Dao: operaciones sobre la base de datos
│   ├── AgendaDatabase.kt     -> @Database: base de datos de Room (singleton)
│   ├── AgendaViewModel.kt    -> ViewModel: estado y lógica (LiveData)
│   ├── Preferencias.kt       -> SharedPreferences: guarda el criterio de ordenación
│   ├── ContactoAdapter.kt    -> adaptador del RecyclerView
│   ├── MainActivity.kt       -> pantalla de listado + búsqueda + botón de ordenar
│   ├── DetalleActivity.kt    -> pantalla de detalle + intents + diálogo de borrado
│   └── FormularioActivity.kt -> pantalla de alta y edición
└── res/layout
    ├── activity_main.xml, item_contacto.xml
    ├── activity_detalle.xml, item_dato.xml
    └── activity_formulario.xml, fila_telefono.xml, fila_correo.xml, fila_direccion.xml
```

### 4.2 Capas y flujo de datos

```
 [ Activities + layouts XML ] --llaman a--> [ AgendaViewModel ] --llama a--> [ ContactoDao ] --> [ Room / SQLite ]
            ^                                      |                                                  |
            '------- observan LiveData <-----------'---------- Flow<List<ContactoCompleto>> <---------'
```

Arquitectura sencilla **UI → ViewModel → DAO → Base de datos**, la recomendada por Android:

- **Las Activities** muestran datos y avisan al ViewModel de lo que hace el usuario. No conocen Room.
- **El ViewModel** guarda el estado (lista filtrada, texto de búsqueda), sobrevive a los giros de pantalla y lanza las escrituras en corrutinas (`viewModelScope.launch`).
- **El DAO** define las operaciones. Las consultas devuelven `Flow`; el ViewModel las convierte a `LiveData` con `asLiveData()`, y así la lista se actualiza sola cuando cambia la base de datos.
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

### 4.4 Gestión de estado (ViewModel)

- `contactos: LiveData<List<ContactoCompleto>>` → resultado de combinar (`combine`) la lista de la base de datos, el texto de búsqueda y el criterio de orden: primero se filtra y después se ordena.
- `cambiarBusqueda(texto)` → actualiza el texto de búsqueda.
- `cambiarOrden(criterio)` y `ordenActual()` → guardan y consultan el criterio de ordenación (nombre o apellido), que se persiste con `SharedPreferences`.
- `obtenerContacto(id)` → `LiveData` de un contacto para detalle y edición.
- `guardar(...)` y `eliminar(...)` → escrituras en segundo plano; reciben una función `alTerminar` que cierra la pantalla **después** de que la operación acabe (si se cerrase antes, el ViewModel se destruiría y podría cancelarse el guardado).

Las Activities se suscriben con `observe(this) { ... }` y redibujan la pantalla en cada cambio.

### 4.5 Navegación

Cada pantalla es una `Activity`. Se navega con `Intent` y el id del contacto viaja como `extra`:

| Desde | Hacia | Qué se envía |
|---|---|---|
| `MainActivity` | `DetalleActivity` | id del contacto pulsado |
| `MainActivity` (botón +) | `FormularioActivity` | nada (contacto nuevo) |
| `DetalleActivity` (Editar) | `FormularioActivity` | id del contacto |

---

## 5. Requisitos base: cómo se han cumplido


### 5.1 Operaciones CRUD

| Operación | Dónde se hace |
|---|---|
| **Alta** | `FormularioActivity` sin id. Formulario dinámico: filas añadibles y eliminables de teléfonos, correos y direcciones. |
| **Listado y consulta** | `MainActivity` con `RecyclerView` + `ContactoAdapter`; `DetalleActivity` con toda la información. |
| **Actualización** | `FormularioActivity` con el id del contacto: se rellena con sus datos y se pueden cambiar, añadir o quitar filas. |
| **Eliminación** | Botón "Eliminar" en `DetalleActivity` + `AlertDialog` de confirmación. |

---

## 6. Mejoras implementadas y justificación técnica

### Mejora 1: Búsqueda y filtrado dinámico
- **Qué hace:** la barra de búsqueda filtra la lista mientras se escribe, por nombre, apellidos, número, etiqueta de teléfono o correo.
- **Cómo:** `doAfterTextChanged` envía el texto al ViewModel, que lo combina (`combine`) con la lista de la base de datos y filtra en `filtrar()`.
- **Por qué:** la lista se actualiza al instante y la lógica queda en el ViewModel, no en la pantalla.

### Mejora 2: Integración con el sistema (intents implícitos)
- **Qué hace:** en el detalle, un teléfono abre el marcador (`ACTION_DIAL`), un correo abre el cliente de correo (`ACTION_SENDTO` con `mailto:`) y una dirección abre el mapa (`ACTION_VIEW` con `geo:0,0?q=`).
- **Cómo:** función `abrirIntent` con `try/catch`; si no hay app capaz, se muestra un `Toast` en lugar de cerrarse la app.
- **Por qué:** `ACTION_DIAL` abre el marcador sin llamar por sí solo, por lo que **no necesita permisos**.

### Mejora 3: Temas de Material Design (modo claro y oscuro)
- **Qué hace:** la app se adapta al modo claro u oscuro del móvil.
- **Cómo:** usa un tema `Theme.Material3.DayNight` (`res/values/themes.xml`), con colores propios para el modo oscuro en `res/values-night`.
- **Por qué:** mejora la experiencia de usuario y la accesibilidad siguiendo Material Design.

> _Antes de entregar: comprueba que tu `themes.xml` usa un tema DayNight (ver `INSTRUCCIONES_Gradle_y_Manifest.md`, apartado 6) y haz la captura en modo oscuro._

### Mejora 4: Preferencias de usuario (SharedPreferences)
- **Qué hace:** un botón **Ordenar** en la pantalla principal abre un diálogo para elegir si la lista se ordena **por nombre** o **por apellido**. La elección se mantiene aunque se cierre la app.
- **Cómo:**
  - La clase `Preferencias` abre un archivo de `SharedPreferences` (`ajustes_agenda`, modo privado) y ofrece `obtenerOrden()` y `guardarOrden()`.
  - `AgendaViewModel` arranca con el criterio guardado y lo mantiene en un `MutableStateFlow`. El `combine` de la lista ahora junta **tres** flujos (base de datos, búsqueda y orden), así que cualquier cambio recalcula la lista: se filtra y después se ordena.
  - Al ordenar por apellido, los contactos sin apellido se colocan al final y se desempata por nombre. La comparación ignora mayúsculas.
  - `MainActivity` muestra un `AlertDialog` con `setSingleChoiceItems`, con la opción actual marcada.
- **Por qué:** `SharedPreferences` es la opción más sencilla para guardar ajustes pequeños de tipo clave-valor, y encaja con la línea "Preferencias de usuario" del enunciado. Ordenar en el ViewModel, y no en la consulta SQL, permite combinarlo con el filtro de búsqueda sin añadir más consultas al DAO.

---

## 7. Capturas de pantalla


| Flujo | Captura |
|---|---|
| Lista de contactos | ![alt text](image.png) |
| Búsqueda filtrando | ![alt text](image-1.png) |
| Formulario de alta | ![alt text](image-2.png) |
| Formulario de edición | ![alt text](image-3.png) |
| Detalle del contacto | ![alt text](image-4.png) |
| Diálogo de confirmación de borrado | ![alt text](image-5.png) |
| Modo oscuro | ![alt text](image-6.png) |
| Diálogo de ordenar (por nombre / por apellido) | ![alt text](image-7.png) |

---

## 8. Conclusiones

He aprendido a diseñar una base de datos relacional normalizada, a implementarla con Room (entidades, DAO y base de datos), a conectarla con la interfaz mediante ViewModel y LiveData, y a construir una interfaz con vistas XML y RecyclerView. Como ampliaciones futuras quedarían la foto de contacto desde cámara o galería y guardar preferencias de ordenación con DataStore.

---