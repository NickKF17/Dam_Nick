package com.example.agendafinal

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.agendafinal.databinding.ActivityDetalleBinding
import com.example.agendafinal.databinding.ItemDatoBinding

/*
 * ============================================================
 *  PANTALLA DE DETALLE DE UN CONTACTO
 * ============================================================
 * Muestra toda la información del contacto y permite:
 *   - Editarlo (botón "Editar").
 *   - Borrarlo (botón "Eliminar", con diálogo de confirmación).
 *   - Llamar, enviar correo o abrir el mapa pulsando sobre los datos
 *     (MEJORA: intents implícitos).
 */
class DetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleBinding
    private val viewModel: AgendaViewModel by viewModels()

    // El contacto que se está mostrando (lo necesitamos para poder borrarlo).
    private var contactoActual: ContactoCompleto? = null

    // "companion object" = cosas que pertenecen a la clase y no a un objeto concreto.
    // Aquí guardamos el nombre de la clave con la que viaja el id entre pantallas.
    companion object {
        const val EXTRA_ID = "contacto_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Leemos el id que nos mandó la pantalla anterior (0 si no llegó ninguno).
        val id = intent.getLongExtra(EXTRA_ID, 0L)

        // Flecha de "volver" de la barra superior: cierra esta pantalla.
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Observamos el contacto: se rellena al abrir y se actualiza si se edita.
        viewModel.obtenerContacto(id).observe(this) { completo ->
            // Si es null (todavía cargando o ya borrado) no hacemos nada.
            if (completo != null) {
                contactoActual = completo
                mostrar(completo)
            }
        }

        // Botón "Editar": abre el formulario enviándole el id del contacto.
        binding.btnEditar.setOnClickListener {
            val intent = Intent(this, FormularioActivity::class.java)
            intent.putExtra(EXTRA_ID, id)
            startActivity(intent)
        }

        // Botón "Eliminar": pide confirmación antes de borrar.
        binding.btnEliminar.setOnClickListener { confirmarBorrado() }
    }

    // Dibuja en pantalla todos los datos del contacto.
    private fun mostrar(datos: ContactoCompleto) {
        val c = datos.contacto

        binding.tvNombre.text = "${c.nombre} ${c.apellidos}".trim()

        // Empresa y notas solo se muestran si tienen contenido.
        binding.tvEmpresa.text = "Empresa: ${c.empresa}"
        binding.tvEmpresa.visibility = if (c.empresa.isBlank()) View.GONE else View.VISIBLE
        binding.tvNotas.text = "Notas: ${c.notas}"
        binding.tvNotas.visibility = if (c.notas.isBlank()) View.GONE else View.VISIBLE

        // ---- Teléfonos: al pulsar, abre el marcador ----
        // Primero vaciamos el contenedor (por si se redibuja tras una edición).
        binding.llTelefonos.removeAllViews()
        binding.tvTituloTelefonos.visibility =
            if (datos.telefonos.isEmpty()) View.GONE else View.VISIBLE
        for (tel in datos.telefonos) {
            anadirFila(binding.llTelefonos, "${tel.numero} (${tel.etiqueta})") {
                // ACTION_DIAL abre el marcador con el número ya escrito.
                // No llama solo, así que NO necesita permiso de llamadas.
                abrirIntent(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tel.numero}")))
            }
        }

        // ---- Correos: al pulsar, abre el cliente de correo ----
        binding.llCorreos.removeAllViews()
        binding.tvTituloCorreos.visibility =
            if (datos.correos.isEmpty()) View.GONE else View.VISIBLE
        for (correo in datos.correos) {
            anadirFila(binding.llCorreos, "${correo.direccion} (${correo.etiqueta})") {
                // ACTION_SENDTO con "mailto:" abre solo apps de correo.
                abrirIntent(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${correo.direccion}")))
            }
        }

        // ---- Direcciones: al pulsar, abre la app de mapas ----
        binding.llDirecciones.removeAllViews()
        binding.tvTituloDirecciones.visibility =
            if (datos.direcciones.isEmpty()) View.GONE else View.VISIBLE
        for (dir in datos.direcciones) {
            val textoDireccion = "${dir.calle}, ${dir.codigoPostal} ${dir.ciudad}"
            anadirFila(binding.llDirecciones, "$textoDireccion (${dir.etiqueta})") {
                // "geo:0,0?q=..." le dice al mapa que busque esa dirección.
                // Uri.encode convierte espacios y símbolos a un formato válido.
                abrirIntent(
                    Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(textoDireccion)}"))
                )
            }
        }
    }

    // Crea una fila de texto pulsable (item_dato.xml) y la añade al contenedor.
    // "alPulsar" es la acción que se ejecuta al tocar la fila.
    private fun anadirFila(contenedor: ViewGroup, texto: String, alPulsar: () -> Unit) {
        val fila = ItemDatoBinding.inflate(layoutInflater, contenedor, false)
        fila.root.text = texto
        fila.root.setOnClickListener { alPulsar() }
        contenedor.addView(fila.root)
    }

    // Lanza un Intent implícito: le pedimos a Android "abre algo que sepa hacer
    // esto" (marcador, correo, mapas...). Si el móvil no tiene ninguna app capaz,
    // salta ActivityNotFoundException y mostramos un aviso en vez de que la app se cierre.
    private fun abrirIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay ninguna app para realizar esta acción", Toast.LENGTH_SHORT).show()
        }
    }

    // Diálogo de confirmación antes de borrar (evita pérdidas accidentales).
    private fun confirmarBorrado() {
        val contacto = contactoActual ?: return   // Si aún no hay contacto cargado, no hacemos nada

        AlertDialog.Builder(this)
            .setTitle("Eliminar contacto")
            .setMessage("¿Seguro que quieres eliminar este contacto? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                // Borramos y, cuando termine, cerramos la pantalla.
                viewModel.eliminar(contacto.contacto) { finish() }
            }
            .setNegativeButton("Cancelar", null)   // null = solo cierra el diálogo
            .show()
    }
}
