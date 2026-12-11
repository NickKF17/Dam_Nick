package com.example.agenda

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/*
 * ============================================================
 *  PANTALLA DE DETALLE DE UN CONTACTO
 * ============================================================
 * Muestra toda la información del contacto y permite:
 *   - Editarlo (botón lápiz).
 *   - Borrarlo (botón papelera, con diálogo de confirmación).
 *   - Llamar, enviar correo o abrir el mapa pulsando sobre los datos
 *     (MEJORA: intents implícitos).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    contactoId: Long,
    viewModel: AgendaViewModel,
    onVolver: () -> Unit,
    onEditar: (Long) -> Unit
) {
    // Observamos el contacto concreto. Empieza en null hasta que Room lo devuelve.
    val completo by viewModel.obtenerContacto(contactoId).collectAsState(initial = null)

    // Estado para saber si hay que mostrar el diálogo de "¿seguro que quieres borrar?".
    // "remember" hace que el valor se conserve entre redibujados.
    var mostrarDialogo by remember { mutableStateOf(false) }

    // El contexto de Android lo necesitamos para lanzar intents y mostrar Toasts.
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { onEditar(contactoId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { mostrarDialogo = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            )
        }
    ) { padding ->

        // "?.let" = ejecuta el bloque solo si "completo" no es null.
        val datos = completo
        if (datos == null) {
            // Todavía cargando (o contacto ya borrado)
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("Cargando...") }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()) // Permite hacer scroll si no cabe
            ) {
                // ---- Datos básicos ----
                Text(
                    text = "${datos.contacto.nombre} ${datos.contacto.apellidos}".trim(),
                    style = MaterialTheme.typography.headlineMedium
                )
                if (datos.contacto.empresa.isNotBlank()) {
                    Text("Empresa: ${datos.contacto.empresa}")
                }
                if (datos.contacto.notas.isNotBlank()) {
                    Text("Notas: ${datos.contacto.notas}")
                }

                // ---- Teléfonos: al pulsar, abre el marcador ----
                if (datos.telefonos.isNotEmpty()) {
                    Titulo("Teléfonos")
                    datos.telefonos.forEach { tel ->
                        FilaDato(
                            icono = { Icon(Icons.Default.Phone, null) },
                            texto = "${tel.numero} (${tel.etiqueta})",
                            onClick = {
                                // ACTION_DIAL abre el marcador con el número ya escrito
                                // (no necesita permiso de llamadas).
                                abrirIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tel.numero}")))
                            }
                        )
                    }
                }

                // ---- Correos: al pulsar, abre el cliente de correo ----
                if (datos.correos.isNotEmpty()) {
                    Titulo("Correos electrónicos")
                    datos.correos.forEach { correo ->
                        FilaDato(
                            icono = { Icon(Icons.Default.Email, null) },
                            texto = "${correo.direccion} (${correo.etiqueta})",
                            onClick = {
                                // ACTION_SENDTO con "mailto:" abre solo apps de correo.
                                abrirIntent(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${correo.direccion}")))
                            }
                        )
                    }
                }

                // ---- Direcciones: al pulsar, abre la app de mapas ----
                if (datos.direcciones.isNotEmpty()) {
                    Titulo("Direcciones")
                    datos.direcciones.forEach { dir ->
                        val textoDireccion = "${dir.calle}, ${dir.codigoPostal} ${dir.ciudad}"
                        FilaDato(
                            icono = { Icon(Icons.Default.Home, null) },
                            texto = "$textoDireccion (${dir.etiqueta})",
                            onClick = {
                                // "geo:0,0?q=..." le dice al mapa que busque esa dirección.
                                // Uri.encode convierte espacios y símbolos a un formato válido.
                                abrirIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(textoDireccion)}")))
                            }
                        )
                    }
                }
            }
        }
    }

    // ---- Diálogo de confirmación antes de borrar ----
    // Solo se dibuja si mostrarDialogo es true.
    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false }, // Tocar fuera = cancelar
            title = { Text("Eliminar contacto") },
            text = { Text("¿Seguro que quieres eliminar este contacto? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    completo?.let { viewModel.eliminar(it.contacto) } // Borramos de la BD
                    mostrarDialogo = false
                    onVolver()                                         // Volvemos a la lista
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}

// Título pequeño de sección (Teléfonos, Correos...).
@Composable
private fun Titulo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

// Fila reutilizable: icono + texto, pulsable.
// "icono" es un @Composable que recibimos como parámetro (así reutilizamos la fila).
@Composable
private fun FilaDato(icono: @Composable () -> Unit, texto: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icono()
        Text(text = texto, modifier = Modifier.padding(start = 12.dp))
    }
}

/*
 * Lanza un Intent implícito: le pedimos a Android "abre algo que sepa
 * hacer esto" (marcador, correo, mapas...). Si el móvil no tiene ninguna
 * app capaz, salta ActivityNotFoundException y mostramos un aviso en vez
 * de que la app se cierre.
 */
private fun abrirIntent(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay ninguna app para realizar esta acción", Toast.LENGTH_SHORT).show()
    }
}
