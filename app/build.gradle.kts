plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services") // ← OBLIGATORIO para Firebase Auth
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}

android {
    namespace = "com.example.scannerapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.scannerapp"
        minSdk = 25
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true // Habilita Jetpack Compose
    }

    // 🔥 NO AGREGUES composeOptions aquí (con Kotlin 2.0+ causa el error del daemon)
    // El compilador de Compose ya se maneja automáticamente con el plugin kotlin.compose

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // ========== CORE ANDROID ==========
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.2")

    // ========== JETPACK COMPOSE ==========
    implementation(platform("androidx.compose:compose-bom:2024.08.00")) // BOM para versiones compatibles
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.7") // Navegación Compose (misma versión que funciona en tu otra app)

    // ========== FIREBASE + GOOGLE SIGN-IN ==========
    implementation(platform("com.google.firebase:firebase-bom:33.5.1")) // BOM Firebase (evita conflictos)
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // ========== CÁMERA Y ESCANEO QR ==========
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")
    implementation("com.google.mlkit:barcode-scanning:17.3.0") // ML Kit para QR

    // ========== PERMISOS EN COMPOSE ==========
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    // ========== JSON (para Web App) ==========
    implementation("org.json:json:20231013")

    // ========== COROUTINES (para operaciones async) ==========
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ========== TESTING ==========
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.08.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // Opcional (si agregas imágenes o Glide/Coil más adelante)
    // implementation("io.coil-kt:coil-compose:2.4.0")
}