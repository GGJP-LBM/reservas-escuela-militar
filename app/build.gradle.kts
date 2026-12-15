import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    // Cobertura de pruebas unitarias (viene incluido en Gradle, no agrega dependencias a la app)
    jacoco
}

// ---------- Firma del APK ----------
// Las contraseñas no se escriben en este archivo. Se leen de keystore.properties (versionado junto al .jks,
// como pide el Encargo) o, si no existe, de variables de entorno. Ver keystore.properties.example y el README.
val archivoFirma = rootProject.file("keystore.properties")
val propiedadesFirma = Properties().apply {
    if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
}

fun datoFirma(propiedad: String, variableEntorno: String): String? =
    propiedadesFirma.getProperty(propiedad)?.takeIf { it.isNotBlank() }
        ?: System.getenv(variableEntorno)?.takeIf { it.isNotBlank() }

val rutaAlmacen = datoFirma("storeFile", "RESERVAS_STORE_FILE")
val claveAlmacen = datoFirma("storePassword", "RESERVAS_STORE_PASSWORD")
val aliasLlave = datoFirma("keyAlias", "RESERVAS_KEY_ALIAS")
val claveLlave = datoFirma("keyPassword", "RESERVAS_KEY_PASSWORD")
val firmaConfigurada = rutaAlmacen != null && claveAlmacen != null && aliasLlave != null && claveLlave != null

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
        // Solo se crea si están los cuatro datos de firma. Sin ellos el proyecto igual compila en Debug
        // y assembleRelease genera un APK SIN firmar (app-release-unsigned.apk).
        if (firmaConfigurada) {
            create("release") {
                storeFile = rootProject.file(rutaAlmacen!!)
                storePassword = claveAlmacen
                keyAlias = aliasLlave
                keyPassword = claveLlave
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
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
        // Genera BuildConfig.DEBUG (RetrofitClient lo usa para registrar peticiones solo en depuración)
        buildConfig = true
    }
    testOptions {
        unitTests {
            // Las clases de Android (por ejemplo SQLiteException) no fallan con "not mocked" en las pruebas unitarias
            isReturnDefaultValues = true
        }
    }
}

// ---------- Cobertura con JaCoCo ----------
// ./gradlew :app:jacocoTestReport        -> informe en app/build/reports/jacoco/jacocoTestReport/html/index.html
// ./gradlew :app:jacocoVerificarCobertura -> falla si la cobertura de líneas de la lógica es menor al 80 %
//
// Se mide la LÓGICA de la app (model, data, network, viewmodel y util). Se excluye solo lo que no puede
// ejecutarse en una prueba unitaria porque necesita un teléfono o emulador:
val excluidosDeCobertura = listOf(
    // Clases generadas por Android, Compose y Room
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/ComposableSingletons*", "**/*_Impl*",
    // Interfaz Compose, navegación y puntos de entrada de Android (se revisan manualmente en el emulador)
    "**/ui/**", "**/navigation/**", "**/MainActivity*", "**/ReservasApp*",
    // Clases que solo envuelven APIs del sistema: constructor de Room e Intent del calendario
    "**/data/AppDatabase*", "**/util/CalendarioKt*"
)

val clasesParaCobertura = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
    exclude(excluidosDeCobertura)
}
val datosDeEjecucion = fileTree(layout.buildDirectory) {
    include("jacoco/testDebugUnitTest.exec")
    include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
}

tasks.withType<Test>().configureEach {
    extensions.configure(JacocoTaskExtension::class) {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Informe de cobertura de las pruebas unitarias (variante debug)"
    dependsOn("testDebugUnitTest")
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(clasesParaCobertura)
    executionData.setFrom(datosDeEjecucion)
}

tasks.register<JacocoCoverageVerification>("jacocoVerificarCobertura") {
    group = "verification"
    description = "Falla si la cobertura de líneas de la lógica es menor al 80 %"
    dependsOn("jacocoTestReport")
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(clasesParaCobertura)
    executionData.setFrom(datosDeEjecucion)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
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