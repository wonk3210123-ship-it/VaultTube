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
| Estado | Base compilando; 4 secciones; búsqueda y resolución de streams validadas en un dispositivo de prueba; **falta validar en teléfono**: layout vertical, permisos de medios, PiP y reproducción |
| Calidad | `:app:compileFastDebugKotlin` y `:app:assembleFastDebug` en verde; `NewPipeSmokeTest` resuelve un vídeo real |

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

## 3. Pendientes ahora

- [ ] Validar en **teléfono real**: layout vertical/horizontal, permisos
      `READ_MEDIA_*`, PiP y reproducción de YouTube.
- [ ] Pulir YouTube: paginación, filtros y estados de error finos.
- [ ] YouTube Music: playlists, historial y mini-player específico.
- [ ] Descargas con `yt-dlp` + FFmpeg (portar `NouYtDlp.kt` de YT-Vault).
- [ ] Sincronización con el esquema Supabase de YT-Vault.
- [ ] Validación en dispositivo real (red, reproducción, PiP).
- [ ] Editar la colección de iconos/alias y textos heredados de O Media Player.

## 4. Backlog abierto

| ID | Tema | Estado |
|---|---|---|
| VT-01 | Fork, rebranding y build reproducible | Hecho |
| VT-02 | Shell de 4 secciones | Hecho |
| VT-03 | YouTube nativo (búsqueda + stream + reproducción) | Búsqueda y resolución validadas en TV; falta confirmar reproducción |
| VT-04 | YouTube Music con audio | Hecho básico |
| VT-09 | Ruta remota Base64 + `playRemote` (URL firmada sin romper) | Cerrado |
| VT-05 | Descargas `yt-dlp`/FFmpeg | Nueva |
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
```
