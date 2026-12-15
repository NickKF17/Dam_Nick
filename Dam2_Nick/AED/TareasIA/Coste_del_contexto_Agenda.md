# 2. El coste del contexto

Uso una clase de la asignatura de Programación en móviles (`AgendaViewModel.kt`) porque las de Ampliación de entornos son muy cortas.

**Objetivo:** Observar cómo el tamaño y la relevancia del contexto afectan a la calidad de las respuestas.

## Preparación

- **Clase usada:** `AgendaViewModel.kt`. Tiene varios métodos: búsqueda, ordenación, filtrado, detalle, guardar y eliminar.
- **Método consultado:** `ordenar` (17 líneas con comentarios). Es la parte "NUEVA" de la clase y la más mejorable.
- **Puntos mejorables del método:** el criterio es un `String` (un valor desconocido cae en silencio en "por nombre"), se usa `lowercase()` en vez de una comparación que respete acentos y la ñ, y el orden por nombre no desempata.
- **Consulta:** "¿Qué hace el método `ordenar` y cómo podrías mejorarlo?"
- Cada variante se envió en una conversación separada, sin historial.

| Variante | Contenido enviado | Tamaño del contexto |
|---|---|---|
| A | Solo el método `ordenar` | 17 líneas (~250 tokens aprox.) |
| B | `AgendaViewModel.kt` completo | 143 líneas (~1.900 tokens aprox.) |
| C | Solo la firma de `ordenar` | 1 línea (~30 tokens aprox.) |



## Tabla comparativa

| | **Variante A** (método) | **Variante B** (clase completa) | **Variante C** (solo firma) |
|---|---|---|---|
| **¿Respondió correctamente?** | Sí. Explicó bien las tres claves en cascada (`isBlank`, apellidos, nombre), que los contactos sin apellido van al final y que no modifica la lista original. | Sí, igual de correcta. Añadió además que la lista llega ya filtrada y que un valor desconocido cae en "por nombre". | Parcialmente. Avisó de que solo veía la firma y habló de lo que "suele" hacer un método así. Su descripción no coincide con el código real. |
| **¿Qué información usó que solo podía saber gracias al contexto?** | El cuerpo: `Preferencias.ORDEN_APELLIDO`, el `compareBy` de tres niveles, el comentario sobre `isBlank` y el `sortedBy` por nombre. | Lo de A, más el resto de la clase: que `ordenar` se llama dentro de `combine(...)` en cada emisión (por eso propone crear los comparadores una sola vez y usar `flowOn(Dispatchers.Default)` y `debounce(300)` en la búsqueda), que `cambiarOrden` guarda en `Preferencias` en el hilo principal (posible `commit()` frente a `apply()`) y que el `contactos` es un `LiveData`. | Solo el nombre `ordenar`, los tipos `List<ContactoCompleto>` y `String`, y que es `private`. |
| **¿Inventó o asumió algo que no aparecía en el código enviado?** | Poco. Mencionó Room y `Flow`/`LiveData` sin que aparecieran en lo enviado (lo dedujo de los nombres y lo presentó como condicional). | Casi nada. Lo único hipotético es `commit()`/`apply()` en las preferencias, que presentó como "si". | Sí, bastante. Supuso criterios `"nombre"`, `"apellido"`, `"fecha"` y `"empresa"` que no existen, un `when` que no está en el código, campos como `it.nombre` (en realidad es `it.contacto.nombre`) y campos nulos. |
| **Tipo de mejoras** | Concretas al código real: `enum` en vez de `String`, `Collator`/`CASE_INSENSITIVE_ORDER`, `trim()`, comparadores como propiedades, desempate por apellido, quitar el comentario "NUEVO". | Las de A, más las que solo se ven con la clase entera: `flowOn`, `debounce` y la alternativa de ordenar en la consulta de Room. | Genéricas, válidas para cualquier método de ordenación (enum, nulos con `nullsLast`, comparadores en el enum, tests). |

## Conclusión

**La variante A ofrece la mejor relación calidad/tokens.**

- **A frente a C:** con unos ~220 tokens más se pasa de consejos genéricos, con criterios y campos inventados, a una revisión del código real que propone las mejoras que importan: `enum`, `Collator` para los acentos y la ñ, comparadores reutilizables y desempate.
- **A frente a B:** las dos acertaron en lo esencial (qué hace y las mejoras principales). B costó unas 7 veces más contexto que A (~1.900 frente a ~250 tokens) y su ventaja fueron mejoras de rendimiento y de diseño que dependen de cómo se llama al método (`flowOn`, `debounce`, orden en Room). Son útiles, pero responden más a "cómo está montado el ViewModel" que a la pregunta sobre el método.
- **C** es la más barata, pero adivina. Las suposiciones erróneas (criterios "fecha" y "empresa", campos que no existen) harían perder tiempo a quien aplicara el consejo sin comprobarlo.
