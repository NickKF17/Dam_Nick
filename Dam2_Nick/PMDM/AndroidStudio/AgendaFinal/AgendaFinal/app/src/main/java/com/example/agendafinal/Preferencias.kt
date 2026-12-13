package com.example.agendafinal

import android.content.Context

/*
 * ============================================================
 *  PREFERENCIAS DEL USUARIO (SharedPreferences)
 * ============================================================
 * SharedPreferences guarda pares "clave -> valor" en un pequeño archivo
 * privado de la app. Sirve para recordar ajustes sencillos aunque se cierre
 * la app. Aquí guardamos el criterio con el que se ordena la lista.
 */
class Preferencias(context: Context) {

    // Abrimos (o creamos) el archivo "ajustes_agenda".
    // MODE_PRIVATE = solo esta app puede leerlo.
    private val prefs = context.getSharedPreferences("ajustes_agenda", Context.MODE_PRIVATE)

    // Devuelve el criterio guardado. Si todavía no se ha elegido ninguno,
    // devuelve ORDEN_NOMBRE (el valor por defecto).
    fun obtenerOrden(): String {
        return prefs.getString(CLAVE_ORDEN, ORDEN_NOMBRE) ?: ORDEN_NOMBRE
    }

    // Guarda el criterio elegido. apply() lo escribe en segundo plano.
    fun guardarOrden(orden: String) {
        prefs.edit().putString(CLAVE_ORDEN, orden).apply()
    }

    // Constantes: así evitamos escribir los textos a mano y equivocarnos.
    companion object {
        const val ORDEN_NOMBRE = "nombre"
        const val ORDEN_APELLIDO = "apellido"
        private const val CLAVE_ORDEN = "criterio_orden"
    }
}