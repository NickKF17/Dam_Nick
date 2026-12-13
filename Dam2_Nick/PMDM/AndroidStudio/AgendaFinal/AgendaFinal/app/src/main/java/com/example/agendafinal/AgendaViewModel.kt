package com.example.agendafinal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/*
 * ============================================================
 *  VIEWMODEL
 * ============================================================
 * Intermediario entre las pantallas (Activities) y la base de datos.
 * Guarda los datos aunque giremos el móvil y expone LiveData para que las
 * pantallas se actualicen solas.
 */
class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    // Obtenemos el DAO a partir de la base de datos (singleton).
    private val dao = AgendaDatabase.obtener(application).contactoDao()

    // NUEVO: acceso a las preferencias guardadas (criterio de ordenación).
    private val preferencias = Preferencias(application)

    // ---------------------------------------------------------
    //  BÚSQUEDA (mejora)
    // ---------------------------------------------------------

    // Una "caja" con el texto de búsqueda actual. Empieza vacía.
    private val busqueda = MutableStateFlow("")

    // La llama la barra de búsqueda cada vez que el usuario escribe algo.
    fun cambiarBusqueda(texto: String) {
        busqueda.value = texto
    }

    // ---------------------------------------------------------
    //  ORDENACIÓN (mejora: preferencias de usuario)  -- NUEVO
    // ---------------------------------------------------------

    // Otra "caja", esta con el criterio de orden. Empieza con el que se guardó
    // la última vez (o "nombre" si nunca se ha elegido).
    private val orden = MutableStateFlow(preferencias.obtenerOrden())

    // Devuelve el criterio actual (la pantalla lo usa para marcar la opción elegida).
    fun ordenActual(): String = orden.value

    // Cambia el criterio: lo GUARDA en las preferencias (para que sobreviva
    // al cerrar la app) y avisa a la lista para que se reordene.
    fun cambiarOrden(nuevo: String) {
        preferencias.guardarOrden(nuevo)
        orden.value = nuevo
    }

    // ---------------------------------------------------------
    //  LISTA DE CONTACTOS
    // ---------------------------------------------------------

    // "combine" junta TRES flujos: la lista de la base de datos, el texto de
    // búsqueda y el criterio de orden. Cuando cambia cualquiera, se recalcula:
    // primero se filtra y después se ordena.
    // asLiveData() lo convierte en LiveData para que la Activity lo observe.
    val contactos: LiveData<List<ContactoCompleto>> =
        combine(dao.observarTodos(), busqueda, orden) { lista, texto, criterio ->
            ordenar(filtrar(lista, texto), criterio)
        }.asLiveData()

    // Devuelve solo los contactos que coinciden con el texto buscado.
    // Busca en nombre, apellidos, teléfonos (número y etiqueta) y correos.
    private fun filtrar(lista: List<ContactoCompleto>, texto: String): List<ContactoCompleto> {
        val t = texto.trim()
        if (t.isEmpty()) return lista   // Sin texto -> mostramos todo

        return lista.filter { c ->
            c.contacto.nombre.contains(t, ignoreCase = true) ||
                    c.contacto.apellidos.contains(t, ignoreCase = true) ||
                    c.telefonos.any {
                        it.numero.contains(t, ignoreCase = true) ||
                                it.etiqueta.contains(t, ignoreCase = true)
                    } ||
                    c.correos.any { it.direccion.contains(t, ignoreCase = true) }
        }
    }

    // NUEVO: ordena la lista según el criterio elegido.
    private fun ordenar(lista: List<ContactoCompleto>, criterio: String): List<ContactoCompleto> {
        return if (criterio == Preferencias.ORDEN_APELLIDO) {
            // Por apellido. Los que NO tienen apellido van al final (isBlank = true
            // se ordena después de false); entre iguales, desempata por nombre.
            lista.sortedWith(
                compareBy(
                    { it.contacto.apellidos.isBlank() },
                    { it.contacto.apellidos.lowercase() },
                    { it.contacto.nombre.lowercase() }
                )
            )
        } else {
            // Por nombre (lowercase para que "ana" y "Ana" cuenten igual).
            lista.sortedBy { it.contacto.nombre.lowercase() }
        }
    }

    // ---------------------------------------------------------
    //  DETALLE DE UN CONTACTO
    // ---------------------------------------------------------

    // LiveData con un contacto concreto (null si no existe, por ejemplo tras borrarlo).
    fun obtenerContacto(id: Long): LiveData<ContactoCompleto?> =
        dao.observarPorId(id).asLiveData()

    // ---------------------------------------------------------
    //  ESCRITURA (crear / editar / borrar)
    // ---------------------------------------------------------

    // "alTerminar" se ejecuta cuando la operación ha acabado. Es importante:
    // la Activity se cierra después, y si se cerrase antes se podría cancelar
    // el guardado a medias.

    // Guarda un contacto (nuevo o editado) con sus listas.
    fun guardar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>,
        alTerminar: () -> Unit
    ) {
        viewModelScope.launch {
            dao.guardarContactoCompleto(contacto, telefonos, correos, direcciones)
            alTerminar()
        }
    }

    // Borra un contacto (sus teléfonos/correos/direcciones se borran por CASCADE).
    fun eliminar(contacto: Contacto, alTerminar: () -> Unit) {
        viewModelScope.launch {
            dao.eliminarContacto(contacto)
            alTerminar()
        }
    }
}