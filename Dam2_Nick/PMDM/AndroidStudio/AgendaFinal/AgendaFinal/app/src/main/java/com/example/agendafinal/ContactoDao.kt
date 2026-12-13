package com.example.agendafinal

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/*
 * ============================================================
 *  DAO (Data Access Object)
 * ============================================================
 * Según la guía de Room, el DAO es donde escribimos las operaciones
 * que se pueden hacer sobre la base de datos (insertar, borrar,
 * consultar...). Room genera el código real por nosotros.
 *
 * Reglas importantes para principiantes:
 *  - Las funciones "suspend" se ejecutan fuera del hilo principal
 *    (con corrutinas), así la app no se queda congelada.
 *  - Las funciones que devuelven "Flow" se QUEDAN OBSERVANDO la base de
 *    datos: cada vez que cambia algo, el Flow emite la lista nueva y la
 *    pantalla se actualiza sola.
 *
 * Lo hemos hecho una clase abstracta (en vez de interface) porque así
 * podemos escribir una función con código dentro (guardarContactoCompleto).
 */
@Dao
abstract class ContactoDao {

    // ---------------------------------------------------------
    //  CONTACTOS
    // ---------------------------------------------------------

    // Inserta un contacto nuevo y DEVUELVE el id que Room le ha puesto.
    @Insert
    abstract suspend fun insertarContacto(contacto: Contacto): Long

    // Actualiza un contacto que ya existe (lo busca por su id).
    @Update
    abstract suspend fun actualizarContacto(contacto: Contacto)

    // Borra un contacto. Gracias a ForeignKey.CASCADE, también se
    // borran sus teléfonos, correos y direcciones.
    @Delete
    abstract suspend fun eliminarContacto(contacto: Contacto)

    // ---------------------------------------------------------
    //  TELÉFONOS / CORREOS / DIRECCIONES (inserciones y borrados)
    // ---------------------------------------------------------

    @Insert
    abstract suspend fun insertarTelefonos(telefonos: List<Telefono>)

    @Insert
    abstract suspend fun insertarCorreos(correos: List<Correo>)

    @Insert
    abstract suspend fun insertarDirecciones(direcciones: List<Direccion>)

    // Consultas con @Query: escribimos SQL. ":id" es un parámetro de la función.
    @Query("DELETE FROM telefonos WHERE contactoId = :contactoId")
    abstract suspend fun borrarTelefonosDe(contactoId: Long)

    @Query("DELETE FROM correos WHERE contactoId = :contactoId")
    abstract suspend fun borrarCorreosDe(contactoId: Long)

    @Query("DELETE FROM direcciones WHERE contactoId = :contactoId")
    abstract suspend fun borrarDireccionesDe(contactoId: Long)

    // ---------------------------------------------------------
    //  CONSULTAS (lectura)
    // ---------------------------------------------------------

    // Devuelve TODOS los contactos con sus listas, ordenados por nombre.
    // @Transaction es obligatorio cuando usamos @Relation: Room hace
    // varias consultas internas y así asegura que son coherentes.
    // COLLATE NOCASE = ordena sin distinguir mayúsculas de minúsculas.
    @Transaction
    @Query("SELECT * FROM contactos ORDER BY nombre COLLATE NOCASE ASC")
    abstract fun observarTodos(): Flow<List<ContactoCompleto>>

    // Devuelve UN contacto concreto (o null si no existe, por eso el "?").
    @Transaction
    @Query("SELECT * FROM contactos WHERE id = :id")
    abstract fun observarPorId(id: Long): Flow<ContactoCompleto?>

    // ---------------------------------------------------------
    //  OPERACIÓN COMPUESTA: guardar contacto + sus listas
    // ---------------------------------------------------------

    /*
     * Guarda (crea o edita) un contacto junto con todos sus teléfonos,
     * correos y direcciones.
     *
     * @Transaction hace que TODO se ejecute como un bloque: o se guarda
     * todo bien, o no se guarda nada (así nunca quedan datos a medias).
     *
     * Estrategia sencilla para editar: borramos las listas antiguas del
     * contacto y volvemos a insertar las nuevas. Así el usuario puede
     * añadir, modificar o eliminar filas en el formulario y todo queda
     * sincronizado.
     */
    @Transaction
    open suspend fun guardarContactoCompleto(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ): Long {
        // Si el id es 0 es un contacto NUEVO -> insertamos.
        // Si no, ya existía -> actualizamos y mantenemos su id.
        val id = if (contacto.id == 0L) {
            insertarContacto(contacto)
        } else {
            actualizarContacto(contacto)
            contacto.id
        }

        // Limpiamos las listas antiguas de este contacto...
        borrarTelefonosDe(id)
        borrarCorreosDe(id)
        borrarDireccionesDe(id)

        // ...y guardamos las nuevas, asignándoles el id del contacto.
        // "copy" crea una copia del objeto cambiando solo lo que indicamos.
        insertarTelefonos(telefonos.map { it.copy(id = 0, contactoId = id) })
        insertarCorreos(correos.map { it.copy(id = 0, contactoId = id) })
        insertarDirecciones(direcciones.map { it.copy(id = 0, contactoId = id) })

        return id
    }
}
