# 6. El prompt completo — Entrega (DAM)

**Objetivo:** Aplicar los cinco principios de Prompt Engineering a una tarea real.
**Tarea:** `RecyclerView.Adapter` en Android para una lista de objetos `Tarea` (id, titulo, descripcion, completada, fechaCreacion).

---

## 1. Prompt anotado con etiquetas

```
[CONTEXTO] Actúa como desarrollador Android senior que enseña buenas prácticas a un alumno de ciclo formativo DAM. El proyecto usa Kotlin, minSdk 24, ViewBinding activado y Material Components. Ya existe un RecyclerView en activity_main.xml con id rvTareas. Necesito la lista de tareas de una app de gestión de tareas personales.

Tarea: implementar un adaptador de RecyclerView que muestre una lista de objetos Tarea (campos: id, titulo, descripcion, completada, fechaCreacion). El adaptador debe marcar tareas como completadas al hacer clic, cambiar el color de fondo según el estado (completada: verde suave / pendiente: blanco) y usar DiffUtil para gestionar actualizaciones de la lista con animaciones eficientes.

[FORMATO] Devuelve exactamente cuatro bloques de código Kotlin/XML, cada uno precedido por el nombre del archivo en negrita, en este orden: (1) Tarea.kt, (2) item_tarea.xml, (3) TareaAdapter.kt, (4) fragmento de MainActivity.kt que configure el adaptador y lo pruebe con 3 tareas de ejemplo. Después del código, añade una sección "Explicación" de máximo 5 líneas. Sin texto introductorio.

[RESTRICCIONES]
- Extiende ListAdapter<Tarea, TareaViewHolder> (subclase de RecyclerView.Adapter) con un DiffUtil.ItemCallback; prohibido usar notifyDataSetChanged().
- Usa ViewBinding; prohibido findViewById.
- Tarea es una data class inmutable (val); para marcarla como completada se crea una copia con copy() y se envía con submitList().
- El clic se comunica mediante una lambda (Tarea) -> Unit recibida por constructor; el adaptador no modifica datos por sí mismo.
- Los colores van en colors.xml (verde_completada, blanco_pendiente), no hardcodeados.
- Sin librerías externas. Código completo, sin "..." ni comentarios del tipo "resto del código".

[CHAIN-OF-THOUGHT] Antes de escribir el código, razona paso a paso en una sección "Razonamiento" (máx. 6 líneas): 1) qué identifica a una tarea como "la misma" en areItemsTheSame, 2) qué debe comparar areContentsTheSame, 3) quién es el dueño de la lista y cómo fluye el cambio de estado tras el clic, 4) cómo se evita el reciclaje incorrecto de colores en onBindViewHolder. Luego escribe el código.

[FEW-SHOT] Sigue este estilo de código (ejemplo de otro adaptador):

Entrada: "Adaptador para objetos Usuario(id, nombre)"
Salida esperada:
class UsuarioDiff : DiffUtil.ItemCallback<Usuario>() {
    override fun areItemsTheSame(a: Usuario, b: Usuario) = a.id == b.id
    override fun areContentsTheSame(a: Usuario, b: Usuario) = a == b
}
class UsuarioAdapter(private val onClick: (Usuario) -> Unit) :
    ListAdapter<Usuario, UsuarioAdapter.VH>(UsuarioDiff()) {
    inner class VH(val b: ItemUsuarioBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemUsuarioBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        val u = getItem(pos)
        h.b.tvNombre.text = u.nombre
        h.b.root.setOnClickListener { onClick(u) }
    }
}
```

**Mapa de principios:**

| Etiqueta | Principio | Dónde se aplica |
|---|---|---|
| `[CONTEXTO]` | 1 | Rol, stack (Kotlin, minSdk 24, ViewBinding) y situación del proyecto |
| `[FORMATO]` | 2 | 4 archivos en orden fijo + sección "Explicación" de máx. 5 líneas |
| `[RESTRICCIONES]` | 3 | Prohibido `notifyDataSetChanged`/`findViewById`, inmutabilidad, lambda, colores en XML |
| `[CHAIN-OF-THOUGHT]` | 4 | Sección "Razonamiento" previa al código con 4 puntos guiados |
| `[FEW-SHOT]` | 5 | Ejemplo de adaptador `Usuario` para fijar el estilo del código |

---

## 2. Respuesta del modelo

### Razonamiento
1. `areItemsTheSame` compara por `id`, que es la identidad estable de la tarea.
2. `areContentsTheSame` compara toda la data class (`==`), así un cambio en `completada` provoca el rebind animado.
3. La lista la posee la Activity. El clic llama a la lambda, la Activity crea una copia con `copy(completada = !completada)` y llama a `submitList()`.
4. En `onBindViewHolder` se asigna siempre el color (verde o blanco), nunca solo uno de los dos, para evitar colores heredados por reciclaje.

### Tarea.kt
```kotlin
data class Tarea(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val completada: Boolean,
    val fechaCreacion: Long
)
```

### item_tarea.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/tvTitulo"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="18sp"
        android:textStyle="bold" />

    <TextView
        android:id="@+id/tvDescripcion"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textSize="14sp" />
</LinearLayout>
```

### colors.xml (añadir)
```xml
<color name="verde_completada">#C8E6C9</color>
<color name="blanco_pendiente">#FFFFFF</color>
```

### TareaAdapter.kt
```kotlin
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tareas.databinding.ItemTareaBinding

class TareaDiffCallback : DiffUtil.ItemCallback<Tarea>() {
    override fun areItemsTheSame(oldItem: Tarea, newItem: Tarea) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Tarea, newItem: Tarea) = oldItem == newItem
}

class TareaAdapter(
    private val onTareaClick: (Tarea) -> Unit
) : ListAdapter<Tarea, TareaAdapter.TareaViewHolder>(TareaDiffCallback()) {

    inner class TareaViewHolder(val binding: ItemTareaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val binding = ItemTareaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TareaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = getItem(position)
        with(holder.binding) {
            tvTitulo.text = tarea.titulo
            tvDescripcion.text = tarea.descripcion
            val colorRes = if (tarea.completada) R.color.verde_completada else R.color.blanco_pendiente
            root.setBackgroundColor(ContextCompat.getColor(root.context, colorRes))
            root.setOnClickListener { onTareaClick(tarea) }
        }
    }
}
```

### MainActivity.kt (fragmento)
```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var tareas = listOf(
        Tarea(1, "Comprar pan", "Integral", false, System.currentTimeMillis()),
        Tarea(2, "Estudiar DAM", "Tema RecyclerView", false, System.currentTimeMillis()),
        Tarea(3, "Llamar al médico", "Pedir cita", true, System.currentTimeMillis())
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = TareaAdapter { tarea ->
            tareas = tareas.map {
                if (it.id == tarea.id) it.copy(completada = !it.completada) else it
            }
            (binding.rvTareas.adapter as TareaAdapter).submitList(tareas)
        }
        binding.rvTareas.layoutManager = LinearLayoutManager(this)
        binding.rvTareas.adapter = adapter
        adapter.submitList(tareas)
    }
}
```

### Explicación
El adaptador es "tonto": solo pinta y avisa del clic. La Activity genera una lista nueva y `DiffUtil` calcula la diferencia, así que solo se animan las filas cambiadas.

---

## 3. Evaluación crítica

### ¿Compilaría sin modificaciones?

- Faltan los imports en `MainActivity.kt` (`ActivityMainBinding`, `LinearLayoutManager`, `Bundle`, `AppCompatActivity`).
- `R` e `ItemTareaBinding` dependen de que el paquete sea `com.example.tareas`; hay que cambiarlo por el del proyecto real.
- Hay que activar `buildFeatures { viewBinding = true }` en el `build.gradle` del módulo.

### ¿Respetó todas las restricciones?
| Restricción | ¿Cumplida? |
|---|---|
| `ListAdapter` + `DiffUtil.ItemCallback` | Sí |
| Sin `notifyDataSetChanged()` | Sí |
| ViewBinding, sin `findViewById` | Sí |
| `Tarea` data class inmutable, cambio con `copy()` + `submitList()` | Sí |
| Clic mediante lambda `(Tarea) -> Unit` por constructor | Sí |
| Colores en `colors.xml` | Sí |
| Sin librerías externas, código completo | Sí |

**Matiz:** el enunciado pide un `RecyclerView.Adapter` y el modelo usó `ListAdapter`, que es una subclase de aquel; cumple el requisito y además simplifica el uso de `DiffUtil`. Además, `fechaCreacion` se guarda pero no se muestra en el item.

### Valoración de los principios
- **[CONTEXTO]:** fijó Kotlin, ViewBinding y nivel del alumno, evitando respuestas en Java o con `findViewById`.
- **[FORMATO]:** produjo una salida ordenada por archivos y sin texto de relleno.
- **[RESTRICCIONES]:** impidió los errores típicos (`notifyDataSetChanged`, mutar el objeto dentro del adaptador, colores hardcodeados).
- **[CHAIN-OF-THOUGHT]:** el razonamiento previo explicitó el flujo del estado (clic → lambda → `copy()` → `submitList`) antes de programar.
- **[FEW-SHOT]:** el ejemplo de `Usuario` fijó el estilo compacto del código (`inner class`, binding en el ViewHolder, lambda de clic).
