package com.example.agenda

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/*
 * ============================================================
 *  VIEWMODEL
 * ============================================================
 * El ViewModel es el "intermediario" entre las pantallas y la base de
 * datos. Ventajas para un principiante:
 *   - Guarda el estado aunque giremos el móvil (la pantalla se recrea,
 *     el ViewModel NO).
 *   - Las pantallas no hablan con Room directamente: solo llaman a
 *     funciones del ViewModel.
 *
 * Usamos AndroidViewModel porque necesitamos el "Application" (contexto
 * de la app) para crear la base de datos.
 */
class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    // Obtenemos el DAO a partir de la base de datos (singleton).
    private val dao = AgendaDatabase.obtener(application).contactoDao()

    // ---------------------------------------------------------
    //  BÚSQUEDA (mejora)
    // ---------------------------------------------------------

    // MutableStateFlow = una "caja" con el texto de búsqueda que se puede
    // modificar y que avisa a quien la observe cuando cambia.
    private val _busqueda = MutableStateFlow("")

    // Versión de solo lectura para que las pantallas no la cambien directamente.
    val busqueda: StateFlow<String> = _busqueda

    // Esta función la llama la barra de búsqueda cada vez que se escribe algo.
    fun cambiarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    // ---------------------------------------------------------
    //  LISTA DE CONTACTOS
    // ---------------------------------------------------------

    // "combine" junta dos flujos: la lista completa de la base de datos y el
    // texto de búsqueda. Cada vez que cambie CUALQUIERA de los dos, se vuelve
    // a calcular la lista filtrada.
    // stateIn lo convierte en StateFlow para que Compose lo pueda leer fácilmente.
    val contactos: StateFlow<List<ContactoCompleto>> =
        combine(dao.observarTodos(), _busqueda) { lista, texto ->
            filtrar(lista, texto)
        }.stateIn(
            scope = viewModelScope,                         // Vive mientras viva el ViewModel
            started = SharingStarted.WhileSubscribed(5000), // Se pausa 5 s tras dejar de observarse
            initialValue = emptyList()                      // Valor inicial: lista vacía
        )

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

    // ---------------------------------------------------------
    //  DETALLE DE UN CONTACTO
    // ---------------------------------------------------------

    // Devuelve un Flow con un contacto concreto (se actualiza si cambia en la BD).
    fun obtenerContacto(id: Long): Flow<ContactoCompleto?> = dao.observarPorId(id)

    // ---------------------------------------------------------
    //  ESCRITURA (crear / editar / borrar)
    // ---------------------------------------------------------

    // viewModelScope.launch lanza una corrutina: el trabajo de base de datos
    // se hace en segundo plano sin bloquear la interfaz.

    // Guarda un contacto (nuevo o editado) con sus listas.
    fun guardar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        viewModelScope.launch {
            dao.guardarContactoCompleto(contacto, telefonos, correos, direcciones)
        }
    }

    // Borra un contacto (sus teléfonos/correos/direcciones se borran por CASCADE).
    fun eliminar(contacto: Contacto) {
        viewModelScope.launch {
            dao.eliminarContacto(contacto)
        }
    }
}
