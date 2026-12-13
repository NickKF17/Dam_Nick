package com.example.agendafinal

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.agendafinal.databinding.ActivityFormularioBinding
import com.example.agendafinal.databinding.FilaCorreoBinding
import com.example.agendafinal.databinding.FilaDireccionBinding
import com.example.agendafinal.databinding.FilaTelefonoBinding

/*
 * ============================================================
 *  PANTALLA DE FORMULARIO (ALTA Y EDICIÓN)
 * ============================================================
 * Sirve para dos cosas:
 *   - Sin id (0)  -> crear un contacto NUEVO.
 *   - Con id      -> EDITAR un contacto existente (se rellena el formulario).
 *
 * Es "dinámico": se pueden añadir y quitar filas de teléfonos, correos y
 * direcciones. Cada fila es un pequeño layout (fila_telefono.xml, etc.) que
 * añadimos o quitamos del contenedor desde el código.
 */
class FormularioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormularioBinding
    private val viewModel: AgendaViewModel by viewModels()

    // Id del contacto que editamos (0 = contacto nuevo).
    private var contactoId: Long = 0L

    // Guardamos los "bindings" de cada fila añadida. Así, al pulsar Guardar,
    // podemos recorrer las filas y leer lo que ha escrito el usuario.
    private val filasTelefono = mutableListOf<FilaTelefonoBinding>()
    private val filasCorreo = mutableListOf<FilaCorreoBinding>()
    private val filasDireccion = mutableListOf<FilaDireccionBinding>()

    // Para rellenar el formulario UNA sola vez al editar.
    private var cargado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormularioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Leemos el id (0 si venimos del botón "+").
        contactoId = intent.getLongExtra(DetalleActivity.EXTRA_ID, 0L)

        // Título según el modo, y flecha de volver.
        binding.toolbar.title = if (contactoId == 0L) "Nuevo contacto" else "Editar contacto"
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Si estamos editando, cargamos los datos del contacto.
        if (contactoId != 0L) {
            viewModel.obtenerContacto(contactoId).observe(this) { datos ->
                // "!cargado" evita rellenar dos veces y pisar lo que escriba el usuario.
                if (!cargado && datos != null) {
                    rellenarFormulario(datos)
                    cargado = true
                }
            }
        }

        // Botones "Añadir ...": añaden una fila vacía.
        binding.btnAnadirTelefono.setOnClickListener { anadirFilaTelefono(null) }
        binding.btnAnadirCorreo.setOnClickListener { anadirFilaCorreo(null) }
        binding.btnAnadirDireccion.setOnClickListener { anadirFilaDireccion(null) }

        // Botón Guardar.
        binding.btnGuardar.setOnClickListener { guardar() }
    }

    // ---------------------------------------------------------
    //  AÑADIR FILAS DINÁMICAS
    // ---------------------------------------------------------

    // Añade una fila de teléfono. Si recibe un teléfono (al editar) lo pone
    // en los campos; si recibe null, la fila queda vacía con la etiqueta "Móvil".
    private fun anadirFilaTelefono(tel: Telefono?) {
        val fila = FilaTelefonoBinding.inflate(layoutInflater, binding.llTelefonos, false)
        fila.etNumero.setText(tel?.numero ?: "")
        fila.etEtiqueta.setText(tel?.etiqueta ?: "Móvil")
        // Botón X: quita la fila de la pantalla y de nuestra lista.
        fila.btnQuitar.setOnClickListener {
            binding.llTelefonos.removeView(fila.root)
            filasTelefono.remove(fila)
        }
        binding.llTelefonos.addView(fila.root)
        filasTelefono.add(fila)
    }

    private fun anadirFilaCorreo(correo: Correo?) {
        val fila = FilaCorreoBinding.inflate(layoutInflater, binding.llCorreos, false)
        fila.etDireccion.setText(correo?.direccion ?: "")
        fila.etEtiqueta.setText(correo?.etiqueta ?: "Personal")
        fila.btnQuitar.setOnClickListener {
            binding.llCorreos.removeView(fila.root)
            filasCorreo.remove(fila)
        }
        binding.llCorreos.addView(fila.root)
        filasCorreo.add(fila)
    }

    private fun anadirFilaDireccion(dir: Direccion?) {
        val fila = FilaDireccionBinding.inflate(layoutInflater, binding.llDirecciones, false)
        fila.etCalle.setText(dir?.calle ?: "")
        fila.etCiudad.setText(dir?.ciudad ?: "")
        fila.etCodigoPostal.setText(dir?.codigoPostal ?: "")
        fila.etEtiqueta.setText(dir?.etiqueta ?: "Casa")
        fila.btnQuitar.setOnClickListener {
            binding.llDirecciones.removeView(fila.root)
            filasDireccion.remove(fila)
        }
        binding.llDirecciones.addView(fila.root)
        filasDireccion.add(fila)
    }

    // ---------------------------------------------------------
    //  CARGAR DATOS (modo edición)
    // ---------------------------------------------------------

    // Pone en el formulario los datos del contacto que vamos a editar.
    private fun rellenarFormulario(datos: ContactoCompleto) {
        binding.etNombre.setText(datos.contacto.nombre)
        binding.etApellidos.setText(datos.contacto.apellidos)
        binding.etEmpresa.setText(datos.contacto.empresa)
        binding.etNotas.setText(datos.contacto.notas)

        // Una fila por cada teléfono, correo y dirección que ya tenía.
        datos.telefonos.forEach { anadirFilaTelefono(it) }
        datos.correos.forEach { anadirFilaCorreo(it) }
        datos.direcciones.forEach { anadirFilaDireccion(it) }
    }

    // ---------------------------------------------------------
    //  GUARDAR
    // ---------------------------------------------------------

    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()

        // Validación sencilla: el nombre es obligatorio.
        if (nombre.isBlank()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
            return   // "return" sale de la función sin guardar
        }

        // Montamos el contacto con lo escrito. Si editamos usamos el id existente; si no, 0.
        val contacto = Contacto(
            id = contactoId,
            nombre = nombre,
            apellidos = binding.etApellidos.text.toString().trim(),
            empresa = binding.etEmpresa.text.toString().trim(),
            notas = binding.etNotas.text.toString().trim()
        )

        // Recorremos las filas y creamos los objetos. contactoId = 0 porque el DAO
        // les pondrá el id definitivo. Descartamos las filas vacías.
        val telefonos = filasTelefono
            .map {
                Telefono(
                    contactoId = 0,
                    numero = it.etNumero.text.toString().trim(),
                    etiqueta = it.etEtiqueta.text.toString().trim()
                )
            }
            .filter { it.numero.isNotBlank() }

        val correos = filasCorreo
            .map {
                Correo(
                    contactoId = 0,
                    direccion = it.etDireccion.text.toString().trim(),
                    etiqueta = it.etEtiqueta.text.toString().trim()
                )
            }
            .filter { it.direccion.isNotBlank() }

        val direcciones = filasDireccion
            .map {
                Direccion(
                    contactoId = 0,
                    calle = it.etCalle.text.toString().trim(),
                    ciudad = it.etCiudad.text.toString().trim(),
                    codigoPostal = it.etCodigoPostal.text.toString().trim(),
                    etiqueta = it.etEtiqueta.text.toString().trim()
                )
            }
            .filter { it.calle.isNotBlank() }

        // Guardamos y, cuando termine, cerramos el formulario.
        viewModel.guardar(contacto, telefonos, correos, direcciones) { finish() }
    }
}
