package com.example.agenda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/*
 * ============================================================
 *  PANTALLA PRINCIPAL: LISTADO DE CONTACTOS
 * ============================================================
 * En Jetpack Compose cada pantalla es una función @Composable que
 * "dibuja" la interfaz. Cuando los datos cambian, Compose vuelve a
 * ejecutar la función y la pantalla se actualiza sola.
 *
 * Parámetros:
 *  - viewModel: de donde sacamos los datos.
 *  - onAbrirDetalle: función que se llama al pulsar un contacto (navega).
 *  - onNuevoContacto: función que se llama al pulsar el botón "+".
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar aún es "experimental" en Material 3
@Composable
fun PantallaLista(
    viewModel: AgendaViewModel,
    onAbrirDetalle: (Long) -> Unit,
    onNuevoContacto: () -> Unit
) {
    // collectAsState convierte el StateFlow en un "estado" de Compose.
    // Al usar "by", la variable se actualiza y la pantalla se redibuja sola.
    val contactos by viewModel.contactos.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()

    // Scaffold = esqueleto de pantalla Material (barra superior, botón flotante, contenido).
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi agenda") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevoContacto) {
                Icon(Icons.Default.Add, contentDescription = "Añadir contacto")
            }
        }
    ) { padding -> // "padding" evita que el contenido quede tapado por las barras

        Column(modifier = Modifier.padding(padding)) {

            // ---- Barra de búsqueda dinámica (mejora) ----
            OutlinedTextField(
                value = busqueda,
                onValueChange = { viewModel.cambiarBusqueda(it) }, // Se llama con cada letra
                label = { Text("Buscar por nombre, teléfono o etiqueta") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            if (contactos.isEmpty()) {
                // Si no hay contactos (o la búsqueda no encuentra nada) avisamos.
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay contactos. Pulsa + para añadir uno.")
                }
            } else {
                // LazyColumn = lista eficiente: solo dibuja los elementos visibles
                // (es el equivalente moderno del RecyclerView).
                LazyColumn {
                    // "key" ayuda a Compose a identificar cada fila aunque cambie el orden.
                    items(contactos, key = { it.contacto.id }) { completo ->
                        ItemContacto(
                            completo = completo,
                            onClick = { onAbrirDetalle(completo.contacto.id) }
                        )
                    }
                }
            }
        }
    }
}

/*
 * Una fila de la lista: una tarjeta con el nombre y el primer teléfono.
 * La separamos en su propia función para que el código sea más claro.
 */
@Composable
fun ItemContacto(completo: ContactoCompleto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick() } // Toda la tarjeta es pulsable
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Nombre + apellidos (trim() quita espacios sobrantes si no hay apellidos)
            Text(
                text = "${completo.contacto.nombre} ${completo.contacto.apellidos}".trim(),
                style = MaterialTheme.typography.titleMedium
            )
            // Mostramos el primer teléfono si tiene alguno
            completo.telefonos.firstOrNull()?.let {
                Text(
                    text = "${it.numero} (${it.etiqueta})",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
