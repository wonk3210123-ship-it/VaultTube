# Memoria eficiente — VaultTube (2026-12-02)

> Ficha canónica. Léela primero en cada sesión y actualízala al terminar.

## 1. Estado actual

| Campo | Valor |
|---|---|
| Proyecto | VaultTube — reproductor local + YouTube/YouTube Music |
| Origen | Fork de O Media Player (GPL-3.0), basado en OmegaPlayer |
| Stack | Kotlin 2.4 · Jetpack Compose (M3) · Media3 1.11 · Hilt · Room · OkHttp |
| Versión | `1.2.1` (`app/build.gradle.kts`), `applicationId = com.vaulttube.app` |
| Repo | `wonk3210123-ship-it/VaultTube` (privado, `master`) |
| Build local | `C:\vt` (ruta corta obligatoria en Windows) |
| Plataforma | **Teléfono Android** (vertical y horizontal). La TV solo se usó como dispositivo de humo. |
| Estado | **1.2.1**: 4 pestañas, reproductor con fondo de carátula, YouTube con inicio garantizado (búsquedas + caché), mini-player pegado, búsqueda por iconos, YT Music con álbumes/artistas y **Mi música** con perfil e historias. Tests y build en verde |
| Calidad | `:app:compileFastDebugKotlin`, tests y `assembleRelease` en verde para 1.2.1 |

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
- **D-16 (2026-12-03)**: la biblioteca **no muestra carpetas**; las pestañas
  Vídeos y Audios listan directamente los archivos (`sortedVideos`/`sortedAudios`
  parten de todos los medios). Solo Listas e Historial conservan su nivel propio.
- **D-17**: el inicio de YouTube usa el **kiosco de tendencias de NewPipe**
  (InnerTube devuelve 400 para `FEtrending`); el inicio de YouTube Music usa
  `browse` de InnerTube (`FEmusic_home`), verificado con respuesta real.
- **D-18**: los reportes se guardan en `play_stats` (día, URI, título, artista,
  tipo y contador) desde `PlaybackConnection.recordItemStarted`, con deduplicado
  de 3 s; cuentan todo lo reproducido en la app.
- **D-19**: el login de Google para YouTube queda **pendiente** (riesgo de
  `disallowed_useragent` y Términos de Servicio); no entra en 1.1.0.
- **D-20 (1.2.0)**: YouTube es una réplica **nativa y sin anuncios**; suscripciones,
  "me gusta", guardados y campanita son **locales** (feed RSS público), sin cuenta.
- **D-21**: el historial de YouTube usa un URI estable
  `vaulttube://youtube/<videoId>`; la URL firmada solo sirve para reproducir.
- **D-22**: en 1.2.0 los Shorts aparecen en cuadrícula y se abren en el reproductor;
  el pager vertical y las páginas de artista de YT Music quedan para 1.2.1.
- **D-23**: la barra inferior tiene 4 pestañas; Ajustes vive en el engranaje superior.
- **D-24 (1.2.1)**: el inicio de YouTube para sesiones sin cuenta llega con
  `richGridRenderer` vacío; se rellena con búsquedas temáticas y caché local.
- **D-25**: si un vídeo no tiene stream progresivo, se reproduce solo el audio
  (nunca silencio) y se avisa al usuario.
- **Regla**: no se publica un release si YouTube o YouTube Music no funcionan como
  se pidió; primero se verifica inicio, búsqueda, sonido y secciones de música.

## 3. Pendientes ahora

- [ ] Validar en **teléfono real**: layout vertical/horizontal, permisos
      `READ_MEDIA_*`, PiP y reproducción de YouTube.
- [ ] Pulir YouTube: paginación, filtros y estados de error finos.
- [ ] YouTube Music: playlists, historial y mini-player específico.
- [x] Descargas nativas de vídeo/audio con selector de calidad (NewPipe, sin FFmpeg).
- [x] **VT-12:** descargas a Música/Películas del teléfono, metadata, pantalla Descargas y carátulas en la biblioteca. Compila e instala; **falta probar una descarga completa en el teléfono**.
- [x] **VT-13 (sin login):** inicio de YouTube con tendencias (NewPipe) e inicio de YouTube Music con estantes (InnerTube). Login de Google pendiente (D-19).
- [x] **VT-14:** pestaña Reportes con semana/mes/año.
- [x] **VT-15:** categoría Neón (6 paletas) y línea degradada en la barra; animaciones existentes conservadas.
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
| VT-13 | Inicio YouTube/YT Music con tendencias/estantes (+ login de Google aparte) | Hecho (sin login) |
| VT-14 | Reportes semanales/mensuales/anuales tipo Spotify | Hecho |
| VT-15 | Estilos neón + animaciones | Hecho (paletas + línea) |
| VT-18 | Biblioteca sin carpetas (mostrar archivos) | Hecho |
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

### 2026-12-03 — 1.1.0: feeds, reportes, neón y biblioteca plana

- **Biblioteca:** las pestañas Vídeos y Audios ya no muestran carpetas; listan
  directamente los archivos. `sortedVideos`/`sortedAudios` parten de todos los
  medios y la selección múltiple usa URIs de archivos.
- **YouTube:** al entrar carga el inicio con tendencias mediante el kiosco de
  **NewPipe** (InnerTube da 400 en `FEtrending`); **YouTube Music** carga
  `FEmusic_home` por InnerTube (verificado: 20 canciones + 10 álbumes). Las filas
  de música usan carátula cuadrada.
- **Reportes:** pestaña nueva con semana/mes/año, contadores en `play_stats`
  (Room v13) registrados desde `PlaybackConnection` con deduplicado de 3 s.
- **Neón:** categoría con 6 paletas y línea degradada sobre la barra inferior.
- **Verificación:** `compileFastDebugKotlin` en verde; APK de release generado y
  release `v1.1.0` publicada. Validación en dispositivo sigue pendiente por ADB
  desconectado.
- **Pendiente:** VT-16 (validación real), VT-17 (descarga en primer plano) y
  login de Google (D-19).

### 2026-12-04 — 1.2.0: 4 pestañas, reproductor renovado, YouTube completo y Mi música

- **Navegación:** `REPORTS` → `MY_MUSIC`; la barra baja a 4 pestañas y Ajustes se
  abre desde el engranaje superior, presente también en YouTube, YT Music y Mi música.
- **Reproductor:** fondo con la carátula difuminada, carátula con sombra y tamaño
  relativo, barra de 6 dp, título con marquesina y artista, filas compactas de
  64 dp con carátula de 56 dp y mini-player con progreso y deslizamiento.
- **Audio de YouTube:** `NewPipeResolver` solo usa streams progresivos; se eliminó
  el fallback a `videoOnlyStreams`, que producía vídeos mudos.
- **YouTube:** inicio por estantes (`FEwhat_to_watch`), campanita con badge y feed
  RSS de los canales suscritos, lupa expandible, chips Inicio/Shorts/Suscripciones/
  Historial, guardados y suscripciones locales, ficha de vídeo con likes/dislikes
  (Return YouTube Dislike), compartir y comentarios de solo lectura.
- **Historial:** las estadísticas usan `vaulttube://youtube/<videoId>` y
  `PlayStat.durationMs`; "Continuar viendo" ya no depende de URLs firmadas.
- **YT Music:** estantes con título y carril "Porque escuchaste…" desde el historial.
- **Mi música:** perfil con totales, artistas/canciones top, reparto local/YouTube e
  historias de semana/mes/año a pantalla completa con auto-avance y animaciones.
- **Datos:** Room v14 con `yt_subscriptions`, `yt_saved_videos` y
  `yt_channel_updates`.
- **Verificación:** `compileFastDebugKotlin` en verde; pendiente pruebe en teléfono.
- **Pendiente:** páginas de artista/álbum de YT Music, Shorts con pager vertical,
  letras LRC, validación real y release 1.2.0.
