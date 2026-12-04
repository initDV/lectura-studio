// Lectura Studio — application native Kotlin Multiplatform.
// Un seul code d'interface (shared) pour Android, Linux et Windows.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "lectura-studio"

include(":shared")
include(":androidApp")
include(":desktopApp")
