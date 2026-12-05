// Entrée Android. Séparée du module partagé : AGP 9 refuse KMP et
// com.android.application dans un même module.
plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "io.github.initdv.lectura"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "io.github.initdv.lectura"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            // Pas encore de minification : le squelette doit rester lisible.
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    // Compose est déclaré ici explicitement : le module partagé l'expose en
    // « implementation », donc il ne se propage pas tout seul.
    implementation(compose.ui)
    implementation(compose.foundation)
    implementation(compose.runtime)
}
