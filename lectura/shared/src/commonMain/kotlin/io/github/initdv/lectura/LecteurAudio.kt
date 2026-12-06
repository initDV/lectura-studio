package io.github.initdv.lectura

/**
 * Lecture d'une piste PCM, par plateforme (D7) :
 * desktop = `SourceDataLine` (Java Sound, dans la JVM), Android =
 * `AudioTrack` — deux API natives, zéro dépendance, rien à installer.
 */
expect class LecteurAudio(piste: PisteAudio) {
    fun demarrer()
    fun arreter()
    /** Position de lecture en millisecondes. */
    fun positionMs(): Long
}
