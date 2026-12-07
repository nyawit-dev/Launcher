plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "dev.nyawit.core.utils"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Formatting the clock reads the domain's ClockReading.
    implementation(project(":domain"))
    testImplementation(libs.junit)
}
