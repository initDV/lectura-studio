import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Entrée bureau : Linux et Windows partagent exactement le même code.
// Compose Desktop ne compile pas en croisé : le .deb se construit sur Linux,
// le .msi et le .exe sur Windows.
plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "io.github.initdv.lectura.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Deb, TargetFormat.Msi, TargetFormat.Exe)

            packageName = "lectura-studio"
            packageVersion = "0.1.0"
            description = "Lectura Studio — montage vidéo hors ligne"
            vendor = "initDV"

            linux {
                // Nom du paquet Debian : minuscules et tirets uniquement.
                packageName = "lectura-studio"
                debMaintainer = "initdV"
                appCategory = "Video"
            }

            windows {
                menuGroup = "Lectura Studio"
                perUserInstall = true
            }
        }
    }
}
