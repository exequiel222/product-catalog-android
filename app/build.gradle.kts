plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

// En Codemagic, el número de build y el tag (v1.2.0) dan la versión; en local
// quedan los valores por defecto.
val ciBuildNumber = providers.environmentVariable("BUILD_NUMBER").map(String::toInt)
val ciVersionName = providers.environmentVariable("CM_TAG").map { it.removePrefix("v") }

// Codemagic deja el keystore de release y sus datos en estas variables (ver
// codemagic.yaml). El keystore nunca está en el repo.
val releaseKeystorePath = providers.environmentVariable("CM_KEYSTORE_PATH")

android {
    namespace = "dev.exequiel.catalog"

    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "dev.exequiel.catalog"
        minSdk = 26
        targetSdk = 37
        versionCode = ciBuildNumber.getOrElse(1)
        versionName = ciVersionName.getOrElse("1.0.0")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystorePath.isPresent) {
            create("release") {
                storeFile = file(releaseKeystorePath.get())
                storePassword = providers.environmentVariable("CM_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("CM_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("CM_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        debug {
            // Cobertura con Jacoco: createDebugUnitTestCoverageReport (JVM) y
            // createDebugAndroidTestCoverageReport (dispositivo).
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }
        release {
            // Sin el keystore de release (en local), se firma con la clave de debug:
            // así el APK de release se puede instalar y probar antes de subirlo.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Arma la lista de idiomas de la app (values, values-en) para que Android 13+
    // la muestre en sus ajustes de idioma por app. El idioma de values está en
    // res/resources.properties.
    androidResources {
        generateLocaleConfig = true
    }
}

room {
    // El esquema exportado queda versionado: documenta la base y permite
    // testear migraciones cuando cambie.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    // AndroidX
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.activity.compose)
    // Idioma por app y modo claro u oscuro elegidos por el usuario.
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.navigation.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Coroutines + serialización
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    // Red
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // Persistencia (carrito y cotización en Room, ajustes en DataStore)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.androidx.room.compiler)

    // Imágenes (coil-network-okhttp se registra solo para cargar URLs)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // DI
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.compose.viewmodel)

    // Tests unitarios
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test)
    testImplementation(platform(libs.okhttp.bom))
    testImplementation(libs.okhttp.mockwebserver)

    // Tests instrumentados
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
}
