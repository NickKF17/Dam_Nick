package com.example.agendafinal

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/*
 * ============================================================
 *  ENTIDADES DE ROOM  (las "tablas" de nuestra base de datos)
 * ============================================================
 * En la guía de Room de Android, una @Entity es una clase de Kotlin
 * que representa UNA TABLA. Cada propiedad de la clase es una COLUMNA
 * y cada objeto que creemos será una FILA de esa tabla.
 *
 * Diseño normalizado (3FN):
 *   - Un contacto tiene sus datos propios en la tabla "contactos".
 *   - Un contacto puede tener MUCHOS teléfonos, correos y direcciones
 *     (relación 1:N), así que cada cosa va en SU PROPIA tabla y se
 *     enlaza con el contacto mediante una clave foránea (contactoId).
 *   - Así no repetimos datos ni metemos listas dentro de una columna.
 */

// ------------------------------------------------------------
// TABLA PRINCIPAL: contactos
// ------------------------------------------------------------
@Entity(tableName = "contactos")      // Nombre real de la tabla en SQLite
data class Contacto(
    // @PrimaryKey = identificador único de cada fila.
    // autoGenerate = true -> Room lo inventa solo (1, 2, 3...).
    // Ponemos 0 por defecto: significa "todavía no está guardado".
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val apellidos: String = "",   // Campos opcionales: por defecto vacíos
    val empresa: String = "",
    val notas: String = ""
)

// ------------------------------------------------------------
// TABLA DEPENDIENTE: telefonos (relación 1:N con contactos)
// ------------------------------------------------------------
@Entity(
    tableName = "telefonos",
    // Clave foránea: "contactoId" de esta tabla apunta al "id" de contactos.
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,        // Tabla "padre"
            parentColumns = ["id"],          // Columna en la tabla padre
            childColumns = ["contactoId"],   // Columna en esta tabla
            // CASCADE: si borramos un contacto, se borran AUTOMÁTICAMENTE
            // sus teléfonos. Así no quedan filas "huérfanas".
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Un índice en la clave foránea hace las búsquedas más rápidas
    // (y Room avisa con un warning si nos lo olvidamos).
    indices = [Index("contactoId")]
)
data class Telefono(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,        // A qué contacto pertenece este teléfono
    val numero: String,          // String (no Int) porque puede llevar "+" o espacios
    val etiqueta: String         // Ej: "Móvil", "Trabajo", "Casa"
)

// ------------------------------------------------------------
// TABLA DEPENDIENTE: correos
// ------------------------------------------------------------
@Entity(
    tableName = "correos",
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,
            parentColumns = ["id"],
            childColumns = ["contactoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactoId")]
)
data class Correo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val direccion: String,       // El e-mail en sí
    val etiqueta: String
)

// ------------------------------------------------------------
// TABLA DEPENDIENTE: direcciones postales
// ------------------------------------------------------------
@Entity(
    tableName = "direcciones",
    foreignKeys = [
        ForeignKey(
            entity = Contacto::class,
            parentColumns = ["id"],
            childColumns = ["contactoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactoId")]
)
data class Direccion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val calle: String,
    val ciudad: String,
    val codigoPostal: String,
    val etiqueta: String
)

/*
 * ============================================================
 *  RELACIÓN CON @Relation  (recuperar todo de golpe)
 * ============================================================
 * Esta clase NO es una tabla. Es una clase "contenedor" que le dice a
 * Room: "cuando te pida un contacto, tráeme también sus listas".
 *
 *  - @Embedded: mete los campos de Contacto "dentro" de esta clase.
 *  - @Relation: busca las filas hijas cuyo "contactoId" coincida con
 *               el "id" del contacto (parentColumn = id del padre,
 *               entityColumn = columna de la tabla hija).
 */
data class ContactoCompleto(
    @Embedded val contacto: Contacto,

    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val telefonos: List<Telefono>,

    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val correos: List<Correo>,

    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val direcciones: List<Direccion>
)
