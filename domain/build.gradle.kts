plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

dependencies {
    // Ports and rules speak in Flow, which is pure Kotlin.
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
}
