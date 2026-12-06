package io.github.initdv.lectura

/**
 * Android : MediaCodec + MediaMuxer natifs (choix D7 — voir
 * EncodeurMediaCodec). Toujours disponible, encodeur du matériel.
 */
actual fun encodeurDeLaPlateforme(): Encodeur = EncodeurMediaCodec
