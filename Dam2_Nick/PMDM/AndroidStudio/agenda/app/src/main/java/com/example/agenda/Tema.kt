package com.example.agenda

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/*
 * ============================================================
 *  TEMA DE LA APP (MEJORA: modo claro y oscuro con Material Design)
 * ============================================================
 * Si Android Studio creó una carpeta "ui/theme" con su propio tema, puedes
 * borrarla y usar este archivo (así hay un único tema, más fácil de entender).
 *
 * La app se adapta SOLA al modo del sistema: si el móvil está en modo oscuro,
 * la app usa colores oscuros; si no, claros.
 */
@Composable
fun AgendaTheme(content: @Composable () -> Unit) {
    // ¿Tiene el usuario activado el modo oscuro en el móvil?
    val oscuro = isSystemInDarkTheme()
    val context = LocalContext.current

    val colores = when {
        // Android 12+ (API 31) permite "colores dinámicos" basados en el fondo de pantalla.
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        // En Android más antiguo usamos los colores por defecto de Material.
        oscuro -> darkColorScheme()
        else -> lightColorScheme()
    }

    // MaterialTheme aplica los colores a todos los componentes que contiene.
    MaterialTheme(colorScheme = colores, content = content)
}
