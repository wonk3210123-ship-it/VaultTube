# Memoria eficiente — VaultTube (2026-12-02)

> Ficha canónica. Léela primero en cada sesión y actualízala al terminar.

## 1. Estado actual

| Campo | Valor |
|---|---|
| Proyecto | VaultTube — reproductor local + YouTube/YouTube Music |
| Origen | Fork de O Media Player (GPL-3.0), basado en OmegaPlayer |
| Stack | Kotlin 2.4 · Jetpack Compose (M3) · Media3 1.11 · Hilt · Room · OkHttp |
| Versión | `1.0.0` (`app/build.gradle.kts`), `applicationId = com.vaulttube.app` |
| Repo | `wonk3210123-ship-it/VaultTube` (privado, `master`) |
| Build local | `C:\vt` (ruta corta obligatoria en Windows) |
| Plataforma | **Teléfono Android** (vertical y horizontal). La TV solo se usó como dispositivo de humo. |
| Estado | **Release 1.0.0 firmada**; 4 secciones; galería de 45 temas, tema/fondo desde imagen y descargas de vídeo/audio con calidades. **Falta validar en teléfono**: layout vertical, permisos de medios, PiP y reproducción real |
| Calidad | `:app:compileFastDebugKotlin`, `:app:assembleFastDebug` y `:app:assembleRelease` en verde |

## 2. Decisiones vigentes

- **D-01**: O Media Player es la **base** del proyecto; sustituye a Echo Music como
  base del plan anterior.
- **D-02**: YouTube/YouTube Music son **secciones extra** (pestañas), no el centro.
- **D-03**: cuatro pestañas: Reproductor, YouTube, YouTube Music, Ajustes.
- **D-04**: motor nativo **sin WebView**. Búsqueda por InnerTube; reproducción con
  **NewPipe Extractor v0.27.1** porque InnerTube directo da `LOGIN_REQUIRED`.
- **D-05**: `minSdk 26` y core library desugaring por las APIs Java del extractor.
- **D-06**: firma sin secretos en Git (propiedades/entorno `VAULT_*`).
- **D-07**: Gradle desde `services.gradle.org` (se quitó el mirror de Tencent).
- **D-08**: licencia GPL-3.0; las partes AGPL de YT-Vault se avisarán al portarse.
- **D-09**: la plataforma objetivo es **teléfono Android**. Las pruebas en TV son
  solo de humo; la validación real exige un teléfono (vertical, permisos de
  medios, PiP y reproducción).
- **D-10**: los temas se aplican con las cuatro setters existentes de
  `ThemePreferences` (sin motor nuevo); 45 paletas en 15 estilos y extracción de
  colores con `androidx.palette` desde una imagen elegida.
- **D-11**: las descargas usan los flujos de NewPipe ya resueltos y se guardan en
  Descargas vía MediaStore (Android 10+) o almacenamiento privado (8–9), sin
  `yt-dlp` ni FFmpeg. El botón de descarga vive en cada resultado de YouTube y
  YouTube Music con selector de calidad.

## 3. Pendientes ahora

- [ ] Validar en **teléfono real**: layout vertical/horizontal, permisos
      `READ_MEDIA_*`, PiP y reproducción de YouTube.
- [ ] Pulir YouTube: paginación, filtros y estados de error finos.
- [ ] YouTube Music: playlists, historial y mini-player específico.
- [x] Descargas nativas de vídeo/audio con selector de calidad (NewPipe, sin FFmpeg).
- [ ] Indexar las descargas en la biblioteca local (escaneo tras descargar).
- [ ] Sincronización con el esquema Supabase de YT-Vault.
- [ ] Validación en teléfono real (red, reproducción, PiP, descargas).
- [ ] Editar la colección de iconos/alias y textos heredados de O Media Player.

## 4. Backlog abierto

| ID | Tema | Estado |
|---|---|---|
| VT-01 | Fork, rebranding y build reproducible | Hecho |
| VT-02 | Shell de 4 secciones | Hecho |
| VT-03 | YouTube nativo (búsqueda + stream + reproducción) | Búsqueda y resolución validadas en TV; falta confirmar reproducción |
| VT-04 | YouTube Music con audio | Hecho básico |
| VT-09 | Ruta remota Base64 + `playRemote` (URL firmada sin romper) | Cerrado |
| VT-05 | Descargas nativas vídeo/audio con calidades | Hecho (MediaStore) |
| VT-10 | Galería de 45 temas + tema/fondo desde imagen | Hecho |
| VT-11 | Indexar descargas en la biblioteca | Nueva |
| VT-06 | Sync Supabase | Nueva |
| VT-07 | Playlists e historial de YouTube | Nueva |
| VT-08 | Crash en Android TV por `TaskDescription.setIcon` | Cerrado (captura `Throwable`) |

## 5. Riesgos vivos

- NewPipe Extractor depende de cambios de YouTube; actualizar a la última versión
  cuando falle.
- JitPack puede tardar o fallar al resolver; el artifact queda en caché local.
- GPL-3.0: obligaciones al distribuir el APK.
- El repositorio base traía una contraseña de keystore en texto plano; ya se eliminó.

## 6. Comandos

```powershell
Set-Location C:\vt
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:assembleFastDebug
.\gradlew.bat :app:assembleRelease
gh release create v1.0.0 app/build/outputs/apk/release/app-release.apk
```

## 7. Bitácora

### 2026-12-03 — Release 1.0.0

- Añadida galería de temas (45 paletas, 15 estilos) y tema/fondo desde imagen
  con `androidx.palette`; fondo con enfoque 3×3 visible en YouTube/YT Music.
- Añadido botón de descarga con selector de calidad en cada resultado; descarga
  en segundo plano a Descargas (MediaStore) con progreso.
- Estado de YouTube conservado entre pestañas; metadatos en el reproductor
  remoto.
- Creado keystore de release fuera del repo y firmada `1.0.0`.
- Pendiente: validar en teléfono real e indexar las descargas en la biblioteca.
