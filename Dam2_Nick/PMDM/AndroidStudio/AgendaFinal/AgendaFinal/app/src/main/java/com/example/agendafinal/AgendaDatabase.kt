package com.example.agendafinal

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/*
 * ============================================================
 *  BASE DE DATOS DE ROOM
 * ============================================================
 * Esta es la clase "principal" de Room (la tercera pieza de la guía:
 * Entity + DAO + Database).
 *
 *  - entities: lista de TODAS las tablas de la base de datos.
 *  - version: número de versión. Si algún día cambiamos las tablas,
 *    hay que subirlo (y escribir una migración).
 *  - exportSchema = false: no exportamos el esquema a un archivo JSON
 *    (para un proyecto sencillo no hace falta).
 */
@Database(
    entities = [Contacto::class, Telefono::class, Correo::class, Direccion::class],
    version = 1,
    exportSchema = false
)
abstract class AgendaDatabase : RoomDatabase() {

    // Room implementa esta función por nosotros y nos da el DAO.
    abstract fun contactoDao(): ContactoDao

    // "companion object" = cosas que pertenecen a la clase, no a cada objeto.
    // Lo usamos para aplicar el patrón SINGLETON: que solo exista UNA
    // instancia de la base de datos en toda la app (abrir varias es caro
    // y puede dar problemas).
    companion object {

        // @Volatile: los cambios en esta variable se ven al instante
        // desde todos los hilos.
        @Volatile
        private var instancia: AgendaDatabase? = null

        // Devuelve la base de datos; si todavía no existe, la crea.
        fun obtener(context: Context): AgendaDatabase {
            // Si ya existe, la devolvemos directamente.
            return instancia ?: synchronized(this) {
                // synchronized evita que dos hilos la creen a la vez.
                // Volvemos a comprobar por si otro hilo la creó mientras esperábamos.
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,   // Contexto de la app (no de una pantalla)
                    AgendaDatabase::class.java,   // Nuestra clase de base de datos
                    "agenda_db"                   // Nombre del archivo en el móvil
                ).build().also { instancia = it } // Guardamos la instancia creada
            }
        }
    }
}
