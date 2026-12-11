package com.example.agenda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/*
 * ============================================================
 *  MAIN ACTIVITY (punto de entrada de la app)
 * ============================================================
 * Una app Compose normalmente tiene UNA sola Activity y dentro de ella
 * cambiamos de "pantalla" (funciones @Composable) con la navegación.
 */
class MainActivity : ComponentActivity() {

    // onCreate se ejecuta al abrir la app.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent define qué se dibuja en pantalla.
        setContent {
            // Nuestro tema (claro/oscuro automático) envuelve toda la app.
            AgendaTheme {
                AgendaApp()
            }
        }
    }
}

/*
 * Define las pantallas y cómo se navega entre ellas.
 *
 * Rutas:
 *   "lista"            -> listado de contactos (pantalla inicial)
 *   "detalle/{id}"     -> detalle del contacto con ese id
 *   "formulario/{id}"  -> alta (id = 0) o edición (id = el del contacto)
 */
@Composable
fun AgendaApp() {
    // El NavController es quien "cambia de pantalla".
    val navController = rememberNavController()

    // viewModel() nos da el ViewModel. Al crearlo aquí, TODAS las pantallas
    // comparten el mismo y los datos están siempre sincronizados.
    val viewModel: AgendaViewModel = viewModel()

    // NavHost = contenedor donde se muestra la pantalla actual.
    NavHost(navController = navController, startDestination = "lista") {

        // ---- Pantalla 1: lista ----
        composable("lista") {
            PantallaLista(
                viewModel = viewModel,
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onNuevoContacto = { navController.navigate("formulario/0") } // 0 = contacto nuevo
            )
        }

        // ---- Pantalla 2: detalle ----
        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            // Leemos el argumento "id" de la ruta (si faltara, usamos 0).
            val id = entrada.arguments?.getLong("id") ?: 0L
            PantallaDetalle(
                contactoId = id,
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }, // Vuelve a la pantalla anterior
                onEditar = { navController.navigate("formulario/$it") }
            )
        }

        // ---- Pantalla 3: formulario (alta / edición) ----
        composable(
            route = "formulario/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            val id = entrada.arguments?.getLong("id") ?: 0L
            PantallaFormulario(
                contactoId = id,
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
