package io.github.initdv.lectura;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * Pont Kotlin → ancien moteur de voix (Hd), pour le menu Voix et « Lire ».
 *
 * Ce fichier est du code Lectura (pas l'ancien moteur copié tel quel) : il
 * est placé dans androidMain/java pour appeler les méthodes du moteur, qui
 * sont de visibilité package. Toutes les méthodes lourdes sont appelées par
 * VoixMoteur.android.kt depuis un seul fil dédié (« voix-moteur ») :
 * l'inférence est sérialisée, comme dans l'ancienne application.
 *
 * Aucune dépendance de compilation au runtime : Hd appelle ONNX Runtime en
 * réflexion, et present() le vérifie de la même façon.
 */
public final class MoteurVoix {

    /** Progression (fragment courant / total) ou (octets reçus / attendus). */
    public interface Progres {
        void maj(long valeur, long total);
    }

    /** Une voix du catalogue, telle que le menu la montre. */
    public static final class Entree {
        public final String id, nom, moteur, attribution, empreinte;
        public final long taille, partielle;
        public final boolean installee, moteurPresent;

        Entree(String id, String nom, String moteur, long taille, boolean installee,
               long partielle, boolean moteurPresent, String attribution, String empreinte) {
            this.id = id;
            this.nom = nom;
            this.moteur = moteur;
            this.taille = taille;
            this.installee = installee;
            this.partielle = partielle;
            this.moteurPresent = moteurPresent;
            this.attribution = attribution;
            this.empreinte = empreinte;
        }
    }

    /** Vitesse de lecture du texte, en caractères/seconde (défaut de l'ancien projet). */
    private static final int CPS = 28;

    private static Hd moteur;

    private MoteurVoix() {}

    /** Runtime ONNX présent dans l'APK (Class.forName, comme le moteur). */
    public static boolean present() {
        return Hd.supported();
    }

    /** Construit le moteur à la première utilisation (assets + dossiers). */
    private static synchronized Hd moteur() throws IOException {
        Context context = Contextes.INSTANCE.getApplication();
        if (context == null) throw new IOException("Application non initialisée.");
        if (moteur == null) moteur = new Hd(new Refs(context));
        return moteur;
    }

    /**
     * État du catalogue, lu sur disque : ni réseau ni inférence. Les lectures
     * pendant un téléchargement sont bénignes (la cible n'apparaît qu'après
     * un déplacement atomique) — pas de verrou, le menu ne doit jamais attendre.
     */
    public static Entree[] lister() {
        try {
            Hd hd = moteur();
            Context context = Contextes.INSTANCE.getApplication();
            File models = new File(context.getFilesDir(), "models");
            List<?> voix = hd.voices;
            Entree[] sorties = new Entree[voix.size()];
            for (int i = 0; i < voix.size(); i++) {
                JSONObject v = (JSONObject) voix.get(i);
                String id = v.optString("id");
                VoicePacks.Spec spec = VoicePacks.byId(id);
                boolean installee = hd.installed(v);
                long taille = installee
                        ? hd.diskSize(v)
                        : spec != null ? spec.bytes : hd.size(v);
                File partie = spec != null
                        ? new File(models, spec.id + "-1.part")
                        : new File(models, v.optString("modele") + ".onnx.part");
                sorties[i] = new Entree(
                        id,
                        v.optString("nom"),
                        Hd.engine(v),
                        taille,
                        installee,
                        partie.length(),
                        hd.available(v),
                        hd.attribution(v),
                        spec != null ? spec.sha : "");
            }
            return sorties;
        } catch (Throwable e) {
            // Moteur, contexte ou liaison indisponible : le menu dégrade
            // en catalogue vide, jamais en crash — y compris les Errors
            // (NoClassDefFoundError, JSONException non attrapé ailleurs).
            return new Entree[0];
        }
    }

    /** Télécharge puis installe la voix (taille exacte + SHA-256 vérifiés). */
    public static void telecharger(String id, Progres progres) throws Exception {
        moteur().download(id, (valeur, total) -> progres.maj(valeur, total));
    }

    /** Supprime les fichiers d'une voix (et sa reprise en cours). */
    public static void supprimer(String id) throws IOException {
        moteur().remove(id);
    }

    /**
     * Texte → WAV (octets RIFF16 bits mono), prêt pour
     * {@link EtatAudio#chargerSynthese}. Le rendu est mis en cache sur disque
     * par le moteur : rejouer le même texte ne ré-infère pas.
     */
    public static byte[] synthetiser(String texte, String id, Progres progres) throws Exception {
        Hd.Synthesis synthese = moteur().synth(texte, id, CPS, (valeur, total) -> progres.maj(valeur, total));
        try {
            File fichier = synthese.pcm.file;
            long taille = fichier.length();
            if (taille <= 44 || taille > Integer.MAX_VALUE) {
                throw new IOException("WAV de synthèse invalide.");
            }
            byte[] octets = new byte[(int) taille];
            try (FileInputStream entree = new FileInputStream(fichier)) {
                int pose = 0;
                while (pose < octets.length) {
                    int lu = entree.read(octets, pose, octets.length - pose);
                    if (lu < 0) throw new IOException("WAV de synthèse tronqué.");
                    pose += lu;
                }
            }
            return octets;
        } finally {
            synthese.pcm.close();
        }
    }
}
