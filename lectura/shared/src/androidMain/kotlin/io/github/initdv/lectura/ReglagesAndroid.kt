package io.github.initdv.lectura

import android.content.Context
import android.content.SharedPreferences

/**
 * Stockage des réglages sur Android : les `SharedPreferences` de
 * l'application.
 *
 * Pourquoi elles et pas un fichier à la main : le système les écrit de
 * façon atomique (`apply()` est asynchrone mais garanti avant la mort du
 * processus), survit à une mise à jour de l'APK, et se sauvegarde avec
 * l'application. Un fichier écrit dans `filesDir` ferait le même travail
 * avec plus de code et moins de garanties.
 *
 * Le contexte est posé par `MainActivity` au démarrage (comme
 * [Contextes.application] pour l'export) : cette couche n'a donc pas
 * besoin d'être initialisée depuis chaque écran.
 */
actual object StockageReglages {

    private const val FICHIER = "lectura-reglages"

    private var prefs: SharedPreferences? = null

    /**
     * Prépare le stockage. Appelé une fois, au démarrage ; appelable à
     * nouveau sans dommage (le contexte d'application est unique).
     */
    fun preparer(contexte: Context) {
        prefs = contexte.applicationContext
            .getSharedPreferences(FICHIER, Context.MODE_PRIVATE)
    }

    actual fun lire(cle: String): String? =
        runCatching { prefs?.getString(cle, null) }.getOrNull()

    actual fun ecrire(cle: String, valeur: String?) {
        val p = prefs ?: return
        runCatching {
            p.edit().apply {
                if (valeur == null) remove(cle) else putString(cle, valeur)
            }.apply()
        }
    }

    actual fun effacerTout() {
        runCatching { prefs?.edit()?.clear()?.apply() }
    }
}
