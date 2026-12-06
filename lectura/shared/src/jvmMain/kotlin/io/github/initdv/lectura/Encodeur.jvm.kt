package io.github.initdv.lectura

/**
 * Linux, Windows, macOS : ffmpeg (choix D7 — voir EncodeurFfmpeg).
 * Sans ffmpeg, l'export est indisponible avec une raison lisible.
 */
actual fun encodeurDeLaPlateforme(): Encodeur = EncodeurFfmpeg
