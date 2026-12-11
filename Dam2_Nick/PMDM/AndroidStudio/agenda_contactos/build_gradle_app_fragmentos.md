# Configuración de Gradle necesaria (Room + Compose + Navegación)

Estos son los fragmentos que debes **añadir** a los `build.gradle.kts` que ya genera Android Studio
(proyecto nuevo → plantilla **Empty Activity**, que ya usa Jetpack Compose).

> Las versiones cambian con el tiempo. Si Android Studio te marca una versión en amarillo,
> acepta la sugerencia de actualización. Lo importante es que la versión de **KSP** empiece
> por la misma versión de **Kotlin** que use tu proyecto (ver `libs.versions.toml` o el `build.gradle.kts` raíz).

## 1. `build.gradle.kts` del proyecto (el de la raíz)

```kotlin
plugins {
    // ...los plugins que ya hay...

    // KSP: procesador que genera el código de Room (la guía de Room de Android
    // recomienda KSP en vez de kapt). Cambia la versión según tu versión de Kotlin.
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
```

## 2. `app/build.gradle.kts`

```kotlin
plugins {
    // ...los plugins que ya hay...
    id("com.google.devtools.ksp")   // <- AÑADIR
}

dependencies {
    // ...las dependencias que ya hay (compose, material3, activity-compose...)...

    // --- Room (base de datos local) ---
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")   // soporte de corrutinas y Flow
    ksp("androidx.room:room-compiler:$roomVersion")         // genera el código de Room

    // --- ViewModel para Compose ---
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // --- Navegación entre pantallas en Compose ---
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // --- Iconos básicos de Material (Add, Delete, Edit, Phone...) ---
    implementation("androidx.compose.material:material-icons-core")
}
```

Después pulsa **Sync Now**.

## 3. Dónde poner los archivos

Copia los `.kt` dentro de `app/src/main/java/com/example/agenda/`.
Si tu proyecto tiene otro nombre de paquete, cambia la primera línea `package com.example.agenda`
de cada archivo por el tuyo (y borra el `MainActivity.kt` y la carpeta `ui/theme` que creó la plantilla).
