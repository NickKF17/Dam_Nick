package com.example.agenda

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/*
 * ============================================================
 *  PANTALLA DE FORMULARIO (ALTA Y EDICIÓN)
 * ============================================================
 * Sirve para dos cosas:
 *   - contactoId == 0  -> crear un contacto NUEVO.
 *   - contactoId != 0  -> EDITAR un contacto existente (se rellena el formulario).
 *
 * Es "dinámico": se pueden añadir y quitar filas de teléfonos, correos
 * y direcciones con los botones "+" y "X".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    contactoId: Long,
    viewModel: AgendaViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    // ---- Estado de los campos de texto ----
    // "mutableStateOf" crea un valor que, al cambiar, redibuja la pantalla.
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var empresa by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    // ---- Listas dinámicas ----
    // mutableStateListOf es una lista "observable": si añadimos o quitamos
    // elementos, Compose lo detecta y redibuja. Reutilizamos las entidades de
    // Room (con contactoId = 0 porque aún no sabemos el id definitivo).
    val telefonos = remember { mutableStateListOf<Telefono>() }
    val correos = remember { mutableStateListOf<Correo>() }
    val direcciones = remember { mutableStateListOf<Direccion>() }

    // ---- Carga de datos al EDITAR ----
    // Si es un contacto nuevo (id 0) no hay nada que cargar.
    var cargado by remember { mutableStateOf(contactoId == 0L) }
    val existente by viewModel.obtenerContacto(contactoId).collectAsState(initial = null)

    // LaunchedEffect ejecuta código cuando "existente" cambia.
    // Lo usamos para rellenar el formulario UNA sola vez cuando llegan los datos.
    LaunchedEffect(existente) {
        val datos = existente
        if (!cargado && datos != null) {
            nombre = datos.contacto.nombre
            apellidos = datos.contacto.apellidos
            empresa = datos.contacto.empresa
            notas = datos.contacto.notas
            telefonos.addAll(datos.telefonos)
            correos.addAll(datos.correos)
            direcciones.addAll(datos.direcciones)
            cargado = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contactoId == 0L) "Nuevo contacto" else "Editar contacto") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp) // Separación entre elementos
        ) {

            // ---------- Datos básicos ----------
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre *") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = apellidos, onValueChange = { apellidos = it },
                label = { Text("Apellidos") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = empresa, onValueChange = { empresa = it },
                label = { Text("Empresa") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notas, onValueChange = { notas = it },
                label = { Text("Notas") },
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- Teléfonos ----------
            Text("Teléfonos", style = MaterialTheme.typography.titleMedium)
            telefonos.forEachIndexed { indice, tel ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = tel.numero,
                        // Para modificar un elemento de la lista lo reemplazamos por una copia cambiada.
                        onValueChange = { telefonos[indice] = tel.copy(numero = it) },
                        label = { Text("Número") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), // Teclado numérico
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tel.etiqueta,
                        onValueChange = { telefonos[indice] = tel.copy(etiqueta = it) },
                        label = { Text("Etiqueta") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )
                    IconButton(onClick = { telefonos.removeAt(indice) }) {
                        Icon(Icons.Default.Close, contentDescription = "Quitar teléfono")
                    }
                }
            }
            OutlinedButton(onClick = { telefonos.add(Telefono(contactoId = 0, numero = "", etiqueta = "Móvil")) }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Añadir teléfono")
            }

            // ---------- Correos ----------
            Text("Correos electrónicos", style = MaterialTheme.typography.titleMedium)
            correos.forEachIndexed { indice, correo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = correo.direccion,
                        onValueChange = { correos[indice] = correo.copy(direccion = it) },
                        label = { Text("E-mail") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = correo.etiqueta,
                        onValueChange = { correos[indice] = correo.copy(etiqueta = it) },
                        label = { Text("Etiqueta") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )
                    IconButton(onClick = { correos.removeAt(indice) }) {
                        Icon(Icons.Default.Close, contentDescription = "Quitar correo")
                    }
                }
            }
            OutlinedButton(onClick = { correos.add(Correo(contactoId = 0, direccion = "", etiqueta = "Personal")) }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Añadir correo")
            }

            // ---------- Direcciones ----------
            Text("Direcciones postales", style = MaterialTheme.typography.titleMedium)
            direcciones.forEachIndexed { indice, dir ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = dir.calle,
                            onValueChange = { direcciones[indice] = dir.copy(calle = it) },
                            label = { Text("Calle / vía") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { direcciones.removeAt(indice) }) {
                            Icon(Icons.Default.Close, contentDescription = "Quitar dirección")
                        }
                    }
                    Row {
                        OutlinedTextField(
                            value = dir.ciudad,
                            onValueChange = { direcciones[indice] = dir.copy(ciudad = it) },
                            label = { Text("Ciudad") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dir.codigoPostal,
                            onValueChange = { direcciones[indice] = dir.copy(codigoPostal = it) },
                            label = { Text("C. postal") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                        OutlinedTextField(
                            value = dir.etiqueta,
                            onValueChange = { direcciones[indice] = dir.copy(etiqueta = it) },
                            label = { Text("Etiqueta") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                    }
                }
            }
            OutlinedButton(onClick = {
                direcciones.add(Direccion(contactoId = 0, calle = "", ciudad = "", codigoPostal = "", etiqueta = "Casa"))
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Añadir dirección")
            }

            // ---------- Botón guardar ----------
            Button(
                onClick = {
                    // Validación sencilla: el nombre es obligatorio.
                    if (nombre.isBlank()) {
                        Toast.makeText(context, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.guardar(
                            // Si editamos, usamos el id existente; si es nuevo, 0.
                            contacto = Contacto(
                                id = contactoId,
                                nombre = nombre.trim(),
                                apellidos = apellidos.trim(),
                                empresa = empresa.trim(),
                                notas = notas.trim()
                            ),
                            // Descartamos filas vacías (por si el usuario añadió una y no la rellenó).
                            telefonos = telefonos.filter { it.numero.isNotBlank() },
                            correos = correos.filter { it.direccion.isNotBlank() },
                            direcciones = direcciones.filter { it.calle.isNotBlank() }
                        )
                        onVolver()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar") }
        }
    }
}
