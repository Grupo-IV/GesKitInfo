plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "ao.isptec.geskitinfo"
    compileSdk = 36

    defaultConfig {
        applicationId = "ao.isptec.geskitinfo"
        minSdk = 29 // Emulador Pixel, API 29+ (D1)
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        // Servidor central. 10.0.2.2 é o computador visto do emulador; vazio usa só dados simulados.
        val servidor = providers.gradleProperty("geskitinfo.servidor").getOrElse("http://10.0.2.2:8080")
        buildConfigField("String", "SERVIDOR_URL", "\"$servidor\"")

        // ID de cliente OAuth do tipo "Aplicação Web", o mesmo de geskitinfo.google-client-id no servidor.
        val google = providers.gradleProperty("geskitinfo.google").getOrElse("")
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$google\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Assinado com a chave de debug, para a demonstração.
            signingConfig = signingConfigs.getByName("debug")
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
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Apenas bibliotecas oficiais Android/Jetpack e da Google (ver D2 e D10).
    val composeBom = platform("androidx.compose:compose-bom:2026.04.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Google Credential Manager, previsto no enunciado para o registo (F1).
    implementation("androidx.credentials:credentials:1.6.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")

    // ZXing: leitura e geração de QR (F3 · #43). Biblioteca de terceiros autorizada pelo docente.
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    testImplementation("junit:junit:4.13.2")
    // O org.json do Android só existe no dispositivo; nos testes locais usa-se a versão de referência.
    testImplementation("org.json:json:20250517")
}
