// main.rs — lancement sur ordinateur (Windows, Linux). Sur Android, c'est lib.rs qui est appelé.
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

fn main() {
    lectura_studio_mesure_lib::run();
}
