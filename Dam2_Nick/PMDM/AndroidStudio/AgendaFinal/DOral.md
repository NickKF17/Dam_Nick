## 9. Anexo: guía rápida para la defensa oral (10 minutos)

- **¿Qué es una `@Entity`?** Una clase que representa una tabla; cada propiedad es una columna.
- **¿Qué hace el DAO?** Define las operaciones sobre la base de datos; Room genera el código.
- **¿Por qué `Flow` en el DAO y `LiveData` en el ViewModel?** El `Flow` observa la base de datos; `asLiveData()` lo adapta para que la Activity lo observe respetando su ciclo de vida.
- **¿Por qué `suspend`?** Para ejecutar la operación en segundo plano con corrutinas sin congelar la interfaz.
- **¿Qué hace `ForeignKey.CASCADE`?** Al borrar un contacto, borra sus teléfonos, correos y direcciones.
- **¿Para qué sirve `@Relation`?** Para traer un contacto con sus listas en un solo objeto.
- **¿Por qué `@Transaction`?** Para que varias operaciones se guarden como un bloque: o todo o nada.
- **¿Para qué sirve el ViewModel?** Guarda el estado y la lógica y sobrevive a los giros de pantalla.
- **¿Qué hace el adaptador del RecyclerView?** Dice cuántas filas hay (`getItemCount`), cómo se crea cada una (`onCreateViewHolder`) y qué datos lleva (`onBindViewHolder`).
- **¿Qué es ViewBinding?** Una clase generada a partir del XML que da acceso a las vistas por su nombre, sin `findViewById`.
- **¿Qué es un intent implícito?** Pedirle a Android que abra "alguna app" capaz de hacer algo (llamar, correo, mapa).
- **¿Por qué `alTerminar` al guardar?** Para cerrar la pantalla solo cuando el guardado ha terminado.
- **¿Qué es `SharedPreferences`?** Un archivo XML privado de la app donde se guardan pares clave-valor; lo uso para recordar el criterio de ordenación entre ejecuciones.
- **¿Por qué `MODE_PRIVATE`?** Porque solo esta app debe poder leer ese archivo.
- **¿Qué diferencia hay entre `apply()` y `commit()`?** `apply()` guarda en segundo plano y no devuelve nada; `commit()` guarda de forma síncrona y devuelve si ha ido bien. Uso `apply()` para no bloquear la interfaz.
- **¿Cómo se reordena la lista al cambiar la preferencia?** `cambiarOrden` guarda el valor y actualiza un `MutableStateFlow`; como el `combine` lo observa, se recalcula la lista y la Activity recibe la nueva por `LiveData`.
