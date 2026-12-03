# Memoria eficiente — VaultTube (2026-12-02)

> Ficha canónica. Léela primero en cada sesión y actualízala al terminar.

## 1. Estado actual

| Campo | Valor |
|---|---|
| Proyecto | VaultTube — reproductor local + YouTube/YouTube Music |
| Origen | Fork de O Media Player (GPL-3.0), basado en OmegaPlayer |
| Stack | Kotlin 2.4 · Jetpack Compose (M3) · Media3 1.11 · Hilt · Room · OkHttp |
| Versión | `1.1.0` (`app/build.gradle.kts`), `applicationId = com.vaulttube.app` |
| Repo | `wonk3210123-ship-it/VaultTube` (privado, `master`) |
| Build local | `C:\vt` (ruta corta obligatoria en Windows) |
| Plataforma | **Teléfono Android** (vertical y horizontal). La TV solo se usó como dispositivo de humo. |
| Estado | **1.1.0 en curso** (VT-12): descargas de audio a `Música/VaultTube` y vídeo a `Películas/VaultTube`, pantalla Descargas y carátulas en la biblioteca. Release 1.0.0 publicada antes. **Falta validar la descarga completa en teléfono** (ADB se desconectó a mitad de la prueba) |
| Calidad | `:app:compileFastDebugKotlin`, `:app:assembleFastDebug` y `:app:assembleRelease` en verde (VT-12); APK 1.1.0 instalado con `adb install -r` |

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
- **D-12 (VT-12)**: el audio se guarda en **`Música/VaultTube`** (colección Audio)
  y el vídeo en **`Películas/VaultTube`** (colección Vídeo), con título, artista y
  álbum. Se muestra en la biblioteca y en una pantalla **Descargas** propia. Las
  carátulas se guardan en la tabla `downloaded_media` (Room v12), no incrustadas
  en el archivo (incrustar requiere un muxer).
- **D-13**: los inicios de YouTube/YouTube Music serán con tendencias y estantes
  (VT-13); Hernán pidió además **login de Google**, que se investigará aparte por
  el riesgo de `disallowed_useragent` y de los Términos de Servicio.
- **D-14**: los reportes tipo Spotify (VT-14) cuentan **todo lo reproducido en la
  app**: biblioteca local, YouTube y YouTube Music.
- **D-15**: la estética neón (VT-15) se **añade** a los 45 temas actuales, sin
  reemplazar la galería.

## 3. Pendientes ahora

- [ ] Validar en **teléfono real**: layout vertical/horizontal, permisos
      `READ_MEDIA_*`, PiP y reproducción de YouTube.
- [ ] Pulir YouTube: paginación, filtros y estados de error finos.
- [ ] YouTube Music: playlists, historial y mini-player específico.
- [x] Descargas nativas de vídeo/audio con selector de calidad (NewPipe, sin FFmpeg).
- [x] **VT-12:** descargas a Música/Películas del teléfono, metadata, pantalla Descargas y carátulas en la biblioteca. Compila e instala; **falta probar una descarga completa en el teléfono**.
- [ ] VT-13: inicio de YouTube/YouTube Music con tendencias y estantes; investigar login de Google.
- [ ] VT-14: reportes semanales, mensuales y anuales de lo más escuchado.
- [ ] VT-15: estilos neón + animaciones suaves entre secciones.
- [ ] VT-16: validación en teléfono de layout, permisos, PiP y borrado/renombrado.
- [ ] VT-17: descarga en primer plano (servicio/WorkManager); hoy muere si el sistema mata el proceso.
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
| VT-11 | Indexar descargas en la biblioteca | Hecho en VT-12 (validación en teléfono pendiente) |
| VT-12 | Descargas a Música/Películas + pantalla Descargas + carátulas | Hecho (compila e instala; falta prueba completa) |
| VT-13 | Inicio YouTube/YT Music con tendencias/estantes (+ login de Google aparte) | Nueva |
| VT-14 | Reportes semanales/mensuales/anuales tipo Spotify | Nueva |
| VT-15 | Estilos neón + animaciones | Nueva |
| VT-16 | Validación en teléfono (layout, permisos, PiP, reproducción) | Nueva |
| VT-17 | Descargas en primer plano (servicio/WorkManager) | Nueva |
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

### 2026-12-03 — VT-12: descargas dentro de la biblioteca

- **Hecho:** `YouTubeDownloader` escribe audio en `Música/VaultTube` (colección
  Audio) y vídeo en `Películas/VaultTube` (colección Vídeo) con título, artista,
  álbum e `IS_MUSIC`; al terminar la biblioteca lo indexa sola. Nombres con tildes
  y ñ. Limpieza de la fila `IS_PENDING` si falla. `WRITE_EXTERNAL_STORAGE` para
  Android 8–9.
- **Nuevo:** tabla Room `downloaded_media` (v12) con carátula; `VideoViewModel`
  expone `downloadedCovers`; las tarjetas de Audio/Vídeo usan esa carátula cuando
  existe. Pantalla **Descargas** (`ui/feature/downloads`) accesible desde el icono
  de carpeta en YouTube/YouTube Music, con reproducción y borrado.
- **Verificación:** `compileFastDebugKotlin`, `assembleFastDebug` y
  `assembleRelease` en verde; APK instalado en el teléfono (`adb install -r`).
  Búsqueda y descarga iniciadas correctamente; el archivo llegó a
  `Música/VaultTube` como `.pending` y **ADB se desconectó a mitad**, así que la
  confirmación final (fila en MediaStore + carpeta en la biblioteca) queda
  pendiente.
- **Bugs abiertos:** la descarga no sobrevive si el sistema mata el proceso
  (VT-17); el progreso no se reanuda.
- **Siguiente:** reconectar el teléfono y completar la prueba; después VT-13.
