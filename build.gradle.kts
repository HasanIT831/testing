// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Tambahan untuk Kotlin Serialization (dibutuhkan Supabase & Ktor)
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.0" apply false
}

// Tidak perlu repositories lagi di sini
// Semua repository dipindahkan ke settings.gradle.kts

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
