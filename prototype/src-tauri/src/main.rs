// main.rs — coquille Tauri minimale. Elle ne fait qu'ouvrir la page web localement.
// Aucune commande, aucun accès fichier : pendant la mesure, on ne veut qu'une seule variable, le WebView.
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

fn main() {
    tauri::Builder::default()
        .run(tauri::generate_context!())
        .expect("échec du démarrage de Lectura Studio");
}
