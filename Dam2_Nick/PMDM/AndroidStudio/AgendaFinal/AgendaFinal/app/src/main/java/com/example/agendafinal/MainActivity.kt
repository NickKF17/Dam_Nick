package com.example.agendafinal

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.agendafinal.databinding.ActivityMainBinding

/*
 * ============================================================
 *  MAIN ACTIVITY: PANTALLA DE LISTADO DE CONTACTOS
 * ============================================================
 * Una Activity es una pantalla de la app. Esta es la primera que se abre.
 * Muestra la lista de contactos, la barra de búsqueda, el botón de ordenar
 * y el botón "+".
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding: clase generada a partir de activity_main.xml que da acceso
    // directo a sus vistas (binding.recycler, binding.fabNuevo...).
    private lateinit var binding: ActivityMainBinding

    // "by viewModels()" nos da el ViewModel (lo crea la primera vez y lo reutiliza).
    private val viewModel: AgendaViewModel by viewModels()

    // onCreate se ejecuta al abrir la pantalla.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cargamos el diseño activity_main.xml en la pantalla.
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ---- Lista (RecyclerView) ----
        // Al pulsar un contacto abrimos la pantalla de detalle.
        val adaptador = ContactoAdapter { completo ->
            abrirDetalle(completo.contacto.id)
        }
        // LinearLayoutManager = las filas se colocan una debajo de otra.
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adaptador

        // ---- Observar los datos ----
        // observe() = "avísame cada vez que la lista cambie".
        viewModel.contactos.observe(this) { lista ->
            adaptador.actualizarLista(lista)
            // Si no hay contactos mostramos un mensaje; si hay, lo ocultamos.
            binding.tvVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        // ---- Barra de búsqueda (mejora) ----
        // doAfterTextChanged se ejecuta cada vez que el usuario escribe o borra una letra.
        binding.etBusqueda.doAfterTextChanged { texto ->
            viewModel.cambiarBusqueda(texto.toString())
        }

        // ---- NUEVO: botón de ordenar (mejora: preferencias) ----
        binding.btnOrdenar.setOnClickListener {
            mostrarDialogoOrden()
        }

        // ---- Botón "+" ----
        // Abre el formulario SIN enviar id: significa contacto nuevo.
        binding.fabNuevo.setOnClickListener {
            startActivity(Intent(this, FormularioActivity::class.java))
        }
    }

    // NUEVO: muestra un diálogo con las dos opciones de orden.
    // La opción que está guardada en las preferencias aparece marcada.
    private fun mostrarDialogoOrden() {
        val opciones = arrayOf("Por nombre", "Por apellido")

        // Posición marcada ahora mismo: 1 si el orden actual es "apellido", 0 si es "nombre".
        val seleccionada = if (viewModel.ordenActual() == Preferencias.ORDEN_APELLIDO) 1 else 0

        AlertDialog.Builder(this)
            .setTitle("Ordenar contactos")
            .setSingleChoiceItems(opciones, seleccionada) { dialogo, indice ->
                // "indice" es la opción pulsada: 0 = nombre, 1 = apellido.
                val nuevo = if (indice == 1) Preferencias.ORDEN_APELLIDO else Preferencias.ORDEN_NOMBRE
                viewModel.cambiarOrden(nuevo)   // Guarda la preferencia y reordena la lista
                dialogo.dismiss()               // Cierra el diálogo
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Abre la pantalla de detalle pasándole el id del contacto.
    // Un Intent es un "mensaje" que le pide a Android abrir otra pantalla;
    // putExtra le añade datos (aquí, el id).
    private fun abrirDetalle(id: Long) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_ID, id)
        startActivity(intent)
    }
}