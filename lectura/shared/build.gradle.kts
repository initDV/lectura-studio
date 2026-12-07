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
    // Cible bureau laissée telle quelle : sans jvmTarget explicite, Java et
    // Kotlin suivent tous deux le JDK courant, donc ils sont d'accord.
    // Le toolchain est fixé dans desktopApp, qui est le module qui posait
    // problème. Un jvmToolchain ici s'appliquerait aussi à la cible Android
    // (en 17) et recréerait l'incohérence.
    jvm()

    androidLibrary {
        namespace = "io.github.initdv.lectura.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        // Les .java de src/androidMain/java (ancien moteur v1.1.6) sont
        // ignorés par défaut par le plugin KMP-AGP9 : sans ceci, ils ne
        // sont jamais compilés par javac et les classes manquent à
        // l'AAR (doc officielle « Enable Java compilation »).
        withJava()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        // Sans ceci, les ressources Android de src/androidMain/res sont ignorées.
        androidResources {
            enable = true
        }
    }

    sourceSets {
        // L'ancien moteur Java v1.1.6 (copié tel quel) vit dans
        // src/androidMain/java : le compilateur KMP ne lit que kotlin/
        // par défaut, il faut lui donner ce dossier pour résoudre les
        // classes inter-langage. AGP compile les .java de son côté.
        getByName("androidMain").kotlin.srcDir("src/androidMain/java")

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
        // Les tests de l'interprétateur SVG construisent des Path Compose :
        // sans implémentation graphique sur le classpath JVM, chaque analyse
        // lève « No Compose UI graphics implementation is registered ».
        // currentOs apporte skiko au test seulement — l'application ne
        // change pas.
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
        }
    }
}
