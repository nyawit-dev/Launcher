plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// The version lives in gradle.properties, so a release bumps it in one place.
val launcherVersionCode = providers.gradleProperty("launcher.versionCode").getOrElse("1").toInt()
val launcherVersionName = providers.gradleProperty("launcher.versionName").getOrElse("1.0")

android {
    namespace = "dev.nyawit.launcher"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.nyawit.launchertv"
        minSdk = 24
        targetSdk = 37
        versionCode = launcherVersionCode
        versionName = launcherVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("RELEASE_KEYSTORE_PATH")
                ?: providers.gradleProperty("launcher.keystorePath").orNull
            val storePasswordValue = System.getenv("RELEASE_STORE_PASSWORD")
                ?: providers.gradleProperty("launcher.storePassword").orNull
            val keyAliasValue = System.getenv("RELEASE_KEY_ALIAS")
                ?: providers.gradleProperty("launcher.keyAlias").orNull
            val keyPasswordValue = System.getenv("RELEASE_KEY_PASSWORD")
                ?: providers.gradleProperty("launcher.keyPassword").orNull

            if (!keystorePath.isNullOrBlank() &&
                !storePasswordValue.isNullOrBlank() &&
                !keyAliasValue.isNullOrBlank() &&
                !keyPasswordValue.isNullOrBlank()
            ) {
                storeFile = file(keystorePath)
                storePassword = storePasswordValue
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        release {
            val releaseConfig = signingConfigs.getByName("release")
            val releaseStoreFile = releaseConfig.storeFile
            val hasReleaseKeystore = releaseStoreFile != null && releaseStoreFile.exists()
            signingConfig = if (hasReleaseKeystore) {
                releaseConfig
            } else {
                if (System.getenv("RELEASE_REQUIRE_KEYSTORE") == "true") {
                    throw org.gradle.api.GradleException(
                        "Release keystore is required (RELEASE_REQUIRE_KEYSTORE=true) but missing or incomplete. " +
                            "Provide RELEASE_KEYSTORE_PATH, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, and RELEASE_KEY_PASSWORD.",
                    )
                }
                logger.warn(
                    "Release signing keystore is not configured or missing; falling back to debug signing config.",
                )
                signingConfigs.getByName("debug")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":platform"))
    implementation(project(":core:ui"))
    implementation(project(":feature:home"))
    implementation(project(":feature:settings"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.koin.android)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}