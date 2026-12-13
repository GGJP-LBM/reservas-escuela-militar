plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.reservas"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.reservas"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("reservas.jks")
            storePassword = "reservas123"
            keyAlias = "reservas"
            keyPassword = "reservas123"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
        compose = true
    }
}

dependencies {
    // Compose (las versiones las controla el BOM)
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Base de Android
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // Navegación entre pantallas
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Room (base de datos SQLite local)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Cargar imágenes (foto de perfil)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Retrofit: hacer peticiones HTTP a la API externa y a los microservicios
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    // Convierte el JSON que llega en objetos Kotlin (y al revés)
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Muestra en Logcat cada petición y respuesta (muy útil para depurar)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Huella dactilar: BiometricPrompt (diálogo del sistema para leer la huella)
    implementation("androidx.biometric:biometric:1.1.0")
    // BiometricPrompt necesita FragmentActivity; fijamos una versión compatible con activity-compose
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    // Pruebas unitarias
    // JUnit: ejecuta los tests (@Test) y las comprobaciones (assertEquals, assertTrue)
    testImplementation("junit:junit:4.13.2")
    // MockK: crea objetos falsos (mocks) para no usar internet ni la base real
    testImplementation("io.mockk:mockk:1.13.13")
    // Coroutines test: permite probar funciones suspend y viewModelScope
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}