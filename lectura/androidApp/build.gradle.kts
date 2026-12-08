// Entrée Android. Séparée du module partagé : AGP 9 refuse KMP et
// com.android.application dans un même module.
plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// --- Signature de l'APK ---------------------------------------------------
// Les secrets sont fournis par la CI. On les lit ici, sans aucune valeur de
// repli : si l'un manque, le build de release doit échouer franchement plutôt
// que de signer avec une clé aléatoire, qui changerait à chaque compilation.
val keystoreBase64: String? = System.getenv("LECTURA_KEYSTORE_B64")
val storePassword: String? = System.getenv("LECTURA_STORE_PASSWORD")
val keyPassword: String? = System.getenv("LECTURA_KEY_PASSWORD")
val aliasSignature: String? = System.getenv("LECTURA_KEY_ALIAS")

// Le fichier de signature est reconstitué hors du dépôt, dans le dossier de
// build : il ne peut donc ni être commité, ni ajouté à un artefact.
val fichierKeystore = layout.buildDirectory.file("signature/lectura.p12")

val secretsComplets = listOf(keystoreBase64, storePassword, keyPassword, aliasSignature)
    .all { !it.isNullOrBlank() }

android {
    namespace = "io.github.initdv.lectura"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    signingConfigs {
        create("lectura") {
            if (secretsComplets) {
                storeFile = fichierKeystore.get().asFile
                storePassword = System.getenv("LECTURA_STORE_PASSWORD")
                keyAlias = System.getenv("LECTURA_KEY_ALIAS")
                keyPassword = System.getenv("LECTURA_KEY_PASSWORD")
                // PKCS12 : c'est le format annoncé par le dépôt.
                storeType = "pkcs12"
            }
        }
    }

    defaultConfig {
        // Identifiant définitif. Le changer signifierait une autre application
        // aux yeux d'Android, donc une autre fiche et une réinstallation.
        applicationId = "io.github.initdv.lectura"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        // Banc de test sur émulateur (BancEmulateurTest).
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Pas encore de minification : le squelette doit rester lisible.
            isMinifyEnabled = false
            if (secretsComplets) {
                signingConfig = signingConfigs.getByName("lectura")
            }
        }
        debug {
            // Même clé que la release quand elle est disponible : sans cela,
            // un APK de débogage porte une signature différente à chaque
            // compilation, et Android refuse la mise à jour.
            if (secretsComplets) {
                signingConfig = signingConfigs.getByName("lectura")
            }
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
    // core-ktx : WindowInsetsControllerCompat, pour masquer les barres système.
    implementation(libs.androidx.core)
    // ONNX Runtime (MIT) : moteur des voix (Piper + Estelle). L'ancien
    // moteur Java y accède en réflexion — sans ce paquet, Hd.supported()
    // reste faux et le menu Voix le dit. Déclaré ici (module application)
    // et non dans shared : AGP refuse les .aar locaux dans un module qui
    // produit lui-même un AAR.
    implementation(libs.onnxruntime.android)
    // Compose est déclaré ici explicitement : le module partagé l'expose en
    // « implementation », donc il ne se propage pas tout seul.
    implementation(compose.ui)
    implementation(compose.foundation)
    implementation(compose.runtime)

    // Banc de test sur émulateur : rendu, ancrage des manches, export MP4.
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation(libs.kotlinx.coroutines.core)
    // Menu Projet sur l'émulateur : clics réels sur Lire / Enregistrer.
    // Coordinate directe (CMP1.13 ↔ Jetpack Compose1.13.0) : les alias
    // `compose.*` du plugin ne couvrent pas ui-test.
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.13.0")
}
