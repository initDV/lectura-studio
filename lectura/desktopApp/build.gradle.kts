import org.jetbrains.compose.desktop.application.dsl.TargetFormat

// Entrée bureau : Linux et Windows partagent exactement le même code.
// Compose Desktop ne compile pas en croisé : le .deb se construit sur Linux,
// le .msi et le .exe sur Windows.
plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Java et Kotlin doivent viser la même version de bytecode, sinon Gradle
    // refuse de compiler (« Inconsistent JVM Target Compatibility »).
    // Le toolchain fixe les deux d'un coup : plus de jvmTarget séparé.
    jvmToolchain(21)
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
            // ASCII pur : le champ Description du paquet Debian doit être
            // UTF-8, et l'ASCII l'est par construction, quelle que soit la
            // locale du serveur de compilation.
            description = "Lectura Studio - montage video hors ligne"
            vendor = "initDV"

            linux {
                // Nom du paquet Debian : minuscules et tirets uniquement.
                packageName = "lectura-studio"
                // jpackage forme le champ : « vendor <email> » — on lui
                // donne donc l'email seul, sans nom ni chevrons.
                debMaintainer = "349978440+initDV@users.noreply.github.com"
                appCategory = "Video"
            }

            windows {
                menuGroup = "Lectura Studio"
                perUserInstall = true
                // Identité de mise à jour du MSI : fixée une fois pour toutes.
                // La changer casserait la mise à jour des installations.
                upgradeUuid = "f39198f6-dbb5-49b9-b0ed-4ed683048493"
            }
        }
    }
}
