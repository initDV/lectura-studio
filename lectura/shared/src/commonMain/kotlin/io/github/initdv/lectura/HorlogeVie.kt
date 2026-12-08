package io.github.initdv.lectura

/**
 * Horloge de la vie autonome (catégorie1), alimentée par la boucle de
 * frames de la scène.
 *
 * Pourquoi une horloge propre : le premier `withFrameNanos` d'une scène
 * peut déjà valoir des centaines de millisecondes (temps de démarrage du
 * châssis), ce qui ferait démarrer la scène sur un ennui naissant — le
 * repos de référence doit rester exact. Ici le zéro est posé à la première
 * image suivant [depart].
 *
 * [doitPublier] ne laisse passer qu'une image sur [IMAGES_PAR_PAS] : le
 * rig ne se recalcule pas à chaque image pour un ennui qui varie au
 * dixième (≈16 publications par seconde à60 Hz).
 */
internal class HorlogeVie {
    private var departNanos = -1L
    private var paroleNanos = 0L
    private var courantNanos = 0L
    private var images = 0

    /** Repart de zéro (nouvelle scène, nouveau texte) : silence nul. */
    fun depart() {
        departNanos = -1L
        paroleNanos = 0L
        courantNanos = 0L
        images = 0
    }

    /** À chaque image : horodate et signale la parole (ennui remis à zéro). */
    fun avancer(nanos: Long, parle: Boolean) {
        if (departNanos < 0) {
            departNanos = nanos
            paroleNanos = nanos
        }
        courantNanos = nanos
        if (parle) paroleNanos = nanos
    }

    /** Silence écoulé depuis la dernière parole (0 si rien n'a encore été dit). */
    fun silenceMs(): Long =
        if (departNanos < 0) 0L
        else ((courantNanos - paroleNanos) / 1_000_000L).coerceAtLeast(0L)

    /** Cadence de publication de l'état de vie. */
    fun doitPublier(): Boolean {
        images++
        return images % IMAGES_PAR_PAS == 0
    }

    companion object {
        const val IMAGES_PAR_PAS = 4
    }
}
