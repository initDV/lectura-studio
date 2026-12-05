import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Module partagé : l'interface unique pour Android, Linux et Windows.
// Avec AGP 9, la configuration Android vit DANS le bloc kotlin { androidLibrary {} },
// et ce module est une bibliothèque — jamais une application.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Le toolchain est posé sur la SEULE cible bureau. Un jvmToolchain global
    // s'appliquerait aussi à la cible Android (qui compile en 17) et
    // recréerait l'incohérence Java/Kotlin qu'on vient de corriger.
    jvm {
        jvmToolchain(21)
    }

    androidLibrary {
        namespace = "io.github.initdv.lectura.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        // Sans ceci, les ressources Android de src/androidMain/res sont ignorées.
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
