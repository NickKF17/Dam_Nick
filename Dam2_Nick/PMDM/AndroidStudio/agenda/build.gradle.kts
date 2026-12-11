// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")           // lo que se añade para Room
}