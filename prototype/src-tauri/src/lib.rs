// lib.rs — point d'entrée de la coquille Tauri.
// Tauri 2 exige une bibliothèque (pas un simple binaire) pour pouvoir être appelée
// aussi bien par le bureau que par Android. Le fichier main.rs ne fait que l'appeler.
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

/// Lance l'application. Ne fait rien d'autre qu'ouvrir la page locale dans la WebView.
#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .run(tauri::generate_context!())
        .expect("échec du démarrage de Lectura Studio");
}
