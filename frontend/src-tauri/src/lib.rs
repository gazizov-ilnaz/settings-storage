use std::sync::Mutex;
use tauri::{Manager, State, WebviewWindow};

const ZOOM_STEP: f64 = 0.1;
const ZOOM_MIN: f64 = 0.5;
const ZOOM_MAX: f64 = 2.0;

struct ZoomState(Mutex<f64>);

#[tauri::command]
fn zoom_in(window: WebviewWindow, state: State<ZoomState>) -> Result<f64, String> {
    let mut current = state.0.lock().map_err(|e| e.to_string())?;
    *current = (*current + ZOOM_STEP).min(ZOOM_MAX);
    window.set_zoom(*current).map_err(|e| e.to_string())?;
    Ok(*current)
}

#[tauri::command]
fn zoom_out(window: WebviewWindow, state: State<ZoomState>) -> Result<f64, String> {
    let mut current = state.0.lock().map_err(|e| e.to_string())?;
    *current = (*current - ZOOM_STEP).max(ZOOM_MIN);
    window.set_zoom(*current).map_err(|e| e.to_string())?;
    Ok(*current)
}

#[tauri::command]
fn zoom_reset(window: WebviewWindow, state: State<ZoomState>) -> Result<f64, String> {
    let default = window.scale_factor().map_err(|e| e.to_string())?;
    let mut current = state.0.lock().map_err(|e| e.to_string())?;
    *current = default;
    window.set_zoom(default).map_err(|e| e.to_string())?;
    Ok(default)
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
  tauri::Builder::default()
    .manage(ZoomState(Mutex::new(1.0)))
    .invoke_handler(tauri::generate_handler![
        zoom_in,
        zoom_out,
        zoom_reset
    ])
    .setup(|app| {
      if cfg!(debug_assertions) {
        app.handle().plugin(
          tauri_plugin_log::Builder::default()
            .level(log::LevelFilter::Info)
            .build(),
        )?;
      }
      if let Some(window) = app.get_webview_window("main") {
        let zoom = window.scale_factor().unwrap_or(1.0);
        let _ = window.set_zoom(zoom);
        if let Some(state) = app.try_state::<ZoomState>() {
            *state.0.lock().unwrap() = zoom;
        }
      }
      Ok(())
    })
    .run(tauri::generate_context!())
    .expect("error while running tauri application");
}