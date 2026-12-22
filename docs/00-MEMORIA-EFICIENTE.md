# Memoria eficiente — VaultTube (2026-12-07)

> Ficha canónica. Léela primero en cada sesión y actualízala al terminar.

## 0. Reconstrucción en curso — leer antes de compilar

> **REGLA DE COMPILACIÓN (actualizada 2026-12-08):** se compila en **la misma PC donde
> se hacen los cambios**, no en otra. Compilar en la PC de casa y editar en la del
> trabajo rompía el flujo: los cambios quedaban sin validar y parte del trabajo de la
> sesión se perdía. La keystore de release ya está instalada en esta laptop
> (`~/.vaulttube/vaulttube-release.jks` + `VAULT_*` en `~/.gradle/gradle.properties`),
> así que aquí se compilan releases firmadas y se instalan encima con `adb install -r`.

**Estado del bloque:** **Fase 0 cerrada** (12/12) · **Fase 1 cerrada** ·
**Fase 2 cerrada** (pager, barra, selector y puerta de gesto conectados) ·
**Fase 12 de barras cerrada** (VT-420…VT-426) · **Fase 14 iniciada** (VT-435,
VT-436). Versión publicada: **1.6.0 (`versionCode = 8`)**.

**Compilación verificada (2026-12-07, PC de trabajo):** `:app:compileFastDebugKotlin`
en verde y `:app:test` con **75/75**. Antes de eso, `origin/master` (`e19e913`) **no
compilaba**: faltaba el import de `longPreferencesKey`, el `when` de
`sortedPlaylistItems` no cubría `MOST_PLAYED` y `MusicPlayerControls` usaba `weight`
fuera de un `Row`. Corregido y documentado en el `CHANGELOG`.

| Ítem | Qué se hizo | Estado |
|---|---|---|
| VT-200 | `onTaskRemoved` ya no mata el servicio con reproducción; `START_STICKY` | Hecho |
| VT-201 | `setWakeMode(WAKE_MODE_NETWORK)` + permiso `WAKE_LOCK` | Hecho |
| VT-202 | Wi-Fi lock redundante eliminado (lo cubre el wake mode) | Hecho |
| VT-203 | Cola completa + índice + posición persistidos y restaurados | Hecho |
| VT-204 | `MusicPlayerControls` único, play centrado real | Hecho |
| VT-205 | `SeekBarStyle` tipado + setter que faltaba | Hecho |
| VT-206 | `play_stats` con `artworkUri`/`albumId`, **migración Room 16→17** | Hecho |
| VT-207 | Orden "más reproducido" | Hecho |
| VT-208 | Foco de audio configurable + gapless | Hecho |
| VT-209 | Guía de batería por marca en Ajustes | Hecho |
| VT-210 | 22 funciones de YouTube pasadas a `internal` (traslado físico en fase 8) | Hecho |
| VT-211 | `DisplayType` + `formatCompactCount` | Hecho |

**Siguiente fase:** Fase 1, identidad visual (logo, paleta OKLCH, icono sincronizado).

**PRUEBA OBLIGATORIA EN LA PC DE CASA (antes de dar la fase por buena):**
1. `compileFastDebugKotlin` y `:app:test` en verde.
2. **Actualizar la app instalada**, no instalación limpia, y comprobar que el historial y
   las estadísticas anteriores siguen ahí. Es el único punto que puede romper datos
   (migración Room 16→17).
3. Reproducir, sacar la app de recientes y confirmar que sigue sonando.
4. Pantalla apagada 10 minutos y comprobar que no se corta.

**Decisiones cerradas (2026-12-07):** búsqueda por sonido **eliminada** del alcance; se
**actualiza VaultTube** (no proyecto nuevo); se trabaja en **`master`** con un commit por
ítem; este archivo se actualiza en cada commit de fase.

**Estado actual**

| Campo | Valor |
|---|---|
| Proyecto | VaultTube — reproductor local + YouTube/YouTube Music |
| Origen | Fork de O Media Player (GPL-3.0), basado en OmegaPlayer |
| Stack | Kotlin 2.4 · Jetpack Compose (M3) · Media3 1.11 · Hilt · Room · OkHttp |
| Versión | `1.6.0` (`versionCode = 8`), `applicationId = com.vaulttube.app` |
| Base de datos | Room **versión 17** (migración 16→17 añade carátula a `play_stats`) |
| Repo | `wonk3210123-ship-it/VaultTube` (privado, `master`) |
| Build local | `C:\Users\USER\VaultTube` (esta laptop). El clon viejo `C:\vt` quedó atrasado |
| Firma | Keystore en `~/.vaulttube/vaulttube-release.jks` vía `~/.gradle/gradle.properties` (`VAULT_*`); copia cifrada en `keystore/vaulttube-signing.tar.gz.enc` (contraseña fuera del repo) |
| Teléfono | Xiaomi 12 (`cupid`, Android 13, 1080x2400) por depuración inalámbrica |
| Estado | Reconstrucción en curso: **Fases 0, 1, 2 y 12 cerradas**; Fase 14 iniciada |
| Calidad | 75 tests. **Compilación e instalación en la PC donde se hace el cambio** |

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
- **D-08**: licencia GPL-3.0; las partes AGPL de YT-Vault se avisan al portarse.
- **D-09**: la plataforma objetivo es **teléfono Android**; la TV solo fue humo.
- **D-10**: los temas se aplican con las cuatro setters de `ThemePreferences`.
- **D-11**: descargas con flujos de NewPipe + MediaStore, sin FFmpeg ni `yt-dlp`.
- **D-12 (VT-12)**: audio en `Música/VaultTube`, vídeo en `Películas/VaultTube`;
  carátulas en `downloaded_media`.
- **D-13**: inicios con tendencias y estantes; login de Google pendiente (D-19).
- **D-14**: los reportes cuentan todo lo reproducido en la app.
- **D-15**: la estética neón se añade a los 45 temas.
- **D-16**: la biblioteca no muestra carpetas.
- **D-17**: inicio de YouTube por kiosco de NewPipe; YT Music por `browse`.
- **D-18**: `play_stats` con deduplicado de 3 s desde `PlaybackConnection`.
- **D-19**: login de Google **pendiente** por `disallowed_useragent` y ToS.
- **D-20**: YouTube nativo sin anuncios; suscripciones, likes y guardados locales.
- **D-21**: URI estable `vaulttube://youtube/<videoId>` para historial.
- **D-22**: Shorts en cuadrícula pasan a **pager vertical** en 1.3.0.
- **D-23**: barra inferior con 4 pestañas; Ajustes en el engranaje superior.
- **D-24**: inicio de YouTube por búsquedas temáticas + caché si el grid llega vacío.
- **D-25**: sin stream progresivo se reproduce el audio, nunca silencio.
- **D-26 (1.3.0)**: cuando no hay progresivo, **se unen vídeo y audio** con
  `MergingMediaSource` y el URI `vaulttube-merge://<base64url>` (`MergeUri`).
- **D-27**: el contenedor del muxeado lo decide `MuxContainer` (H.264+AAC→MP4,
  VP8/VP9/AV1+Opus/Vorbis→WebM). Si la pareja no es válida, esa calidad **no se
  ofrece**; nunca se descargan dos pistas para fallar al final.
- **D-28**: YouTube Music usa `MusicNowPlaying` (sin vídeo) y `browseArtist`,
  `browseAlbum`, `browsePlaylist`, `browseMix` por `WEB_REMIX`.
- **D-29**: el perfil vive en `UserProfilePreferences` (SharedPreferences); sus
  rasgos y la línea de tiempo se calculan en `MusicInsights` (puro y testeable).
- **D-30**: un `day` inválido en `play_stats` se descarta, no rompe la pantalla.
- **D-31 (1.4.0)**: la cola remota viaja por memoria (`RemoteQueueHandoff`), no por la
  ruta de navegación, porque las URLs firmadas la inflarían a decenas de KB. Se
  consume una sola vez y, si el reproductor abre con una sola pista, se revisa ahí.
- **D-32 (1.4.0)**: un vídeo sin stream progresivo se reproduce con el respaldo de
  solo audio y abre **el reproductor de música**, nunca una superficie de vídeo vacía.
- **Regla**: no se publica un release si YouTube o YouTube Music no funcionan.

## 3. Pendientes ahora

- [ ] **Validar 1.3.0 en el teléfono**: vídeo con imagen y sonido, música sin negro,
      Shorts con acciones y scroll, páginas de artista/álbum, descarga 1080p,
      onboarding y ADN musical. *(La conexión inalámbrica se cayó y pide emparejar.)*
- [ ] Elegir el `Activity` de lanzamiento definitivo (hoy resuelve `MainActivityRed`).
- [ ] VT-17: descarga en primer plano (servicio/WorkManager); hoy muere si el
      sistema mata el proceso.
- [ ] Editar colección de iconos/alias y textos heredados de O Media Player.
- [ ] Sincronización con el esquema Supabase de YT-Vault.
- [ ] `YouTubeVideoSheet` no tiene long-press; el peso sigue fuera de las filas.
- [ ] Shorts: si la resolución falla, la pantalla queda negra sin aviso.
- [ ] El mapa de URLs resueltas de Shorts no tiene límite (crece sin acotar).
- [ ] `RemotePlayback.isMerge` se escribe y nadie lo lee (limpiar).

## 3-bis. Plan de las 52 mejoras (2026-12-06)

- Entrevista completa cerrada con Hernán: decisiones en `docs/PLAN-MEJORAS-52.md`.
- Backlog técnico con IDs `VT-50…VT-107` en `docs/BACKLOG-52.md`.
- Orden: bugs reportados primero (`VT-50…VT-55`), después la ola visual y de audio.
- Puntos clave decididos: color por carátula solo en el reproductor, OLED automático en
  AMOLED, Liquid Glass con haze, botón cíclico único de aleatorio/repetir, cola de descargas
  secuencial con pantalla dividida Música/Vídeos, Shorts reales con gustos, watch page tipo
  YouTube, motor de gustos con decaimiento, 100 niveles con recompensas desbloqueables.
- **Regla de esta PC (actualizada 2026-12-08):** se edita, documenta, compila, instala,
  commitea y sube **aquí mismo**. La compilación va en la PC donde se hacen los cambios.

## 4. Backlog abierto

| ID | Tema | Estado |
|---|---|---|
| VT-01 | Fork, rebranding y build reproducible | Hecho |
| VT-02 | Shell de 4 secciones | Hecho |
| VT-03 | YouTube nativo (búsqueda + stream + reproducción) | Hecho |
| VT-04 | YouTube Music con audio | Hecho |
| VT-05 | Descargas nativas vídeo/audio con calidades | Hecho |
| VT-10 | Galería de 45 temas + tema/fondo desde imagen | Hecho |
| VT-11 | Indexar descargas en la biblioteca | Hecho |
| VT-12 | Descargas a Música/Películas + pantalla Descargas | Hecho |
| VT-13 | Inicio YouTube/YT Music con tendencias/estantes | Hecho (sin login) |
| VT-14 | Reportes semanales/mensuales/anuales | Hecho |
| VT-15 | Estilos neón + animaciones | Hecho |
| VT-16 | Validación en teléfono (layout, permisos, PiP) | **Pendiente 1.3.0** |
| VT-17 | Descargas en primer plano (servicio/WorkManager) | Nueva |
| VT-18 | Biblioteca sin carpetas | Hecho |
| VT-33 | Fusión vídeo+audio en reproducción | Hecho |
| VT-34 | Reproductor de música para YT Music | Hecho |
| VT-35 | Shorts vertical infinito + scroll de YouTube | Hecho |
| VT-36 | Detalles/peso en filas y ficha de vídeo | Hecho |
| VT-37 | Descargas por calidad con muxeado MP4/WebM | Hecho |
| VT-38 | YT Music completo (artista, álbum, mezcla) | Hecho |
| VT-39 | Perfil y onboarding de 5 pasos | Hecho |
| VT-40 | 10 mascotas vectoriales | Hecho |
| VT-41 | ADN musical | Hecho |
| VT-42 | Línea de tiempo y Wrapped | Hecho (historias + línea; falta racha/álbum del mes) |
| VT-06 | Sync Supabase | Nueva |
| VT-07 | Playlists e historial de YouTube | Nueva |
| VT-08 | Crash en Android TV por `TaskDescription.setIcon` | Cerrado |

## 5. Riesgos vivos

- NewPipe Extractor depende de cambios de YouTube; actualizar si falla.
- JitPack puede tardar o fallar al resolver; el artifact queda en caché local.
- GPL-3.0: obligaciones al distribuir el APK.
- El muxeado depende de los códecs que reporte `MediaExtractor` en cada teléfono;
  `MuxContainer` rechaza parejas no válidas en vez de arriesgar un archivo roto.
- La depuración inalámbrica se desactiva al reiniciar el teléfono o tras
  desconexión; hay que reemparejar.

## 6. Comandos

```powershell
Set-Location C:\vt
$env:PATH = "C:\Program Files\Android\Android Studio\jbr\bin;$env:PATH"
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:test
.\gradlew.bat :app:assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
gh release create v1.3.0 app/build/outputs/apk/release/app-release.apk
```

> El `fastDebug` se firma con la clave **debug**; el teléfono tiene la **release**.
> Para actualizar sin borrar datos hay que instalar `assembleRelease`.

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

### 2026-12-07 — 1.6.0: compilación reparada, navegación por gestos y barras con efecto

- **Contexto:** retomar el proyecto en esta PC. El traspaso pedía compilar primero;
  `origin/master` (`e19e913`) **no compilaba**.
- **Corregido:** import `longPreferencesKey`; rama `MOST_PLAYED` en el `when` de
  `sortedPlaylistItems` (devolvía `Unit` y arrastraba 31 errores); `weight` fuera de
  `RowScope` en `MusicPlayerControls`. `compileFastDebugKotlin` y 75/75 tests.
- **Fase 2 cerrada:** `SectionPager` + `SectionBottomBar` + `SectionSwitcherSheet` +
  `SectionScrollGate` conectados en `MainActivity`; `SaveableStateHolder` por sección;
  Ajustes vuelve a la sección de origen.
- **Fase 12:** `SeekBarEffects.kt` con agua, fuego, electricidad, gases y humo;
  partículas fijas, `withFrameNanos` con tope de 50 ms, congelado en pausa y con
  "reducir movimiento". Selector con vista previa en Ajustes › Reproducción.
- **Fase 14:** VT-435 (reducir movimiento) y VT-436 (48 dp) hechas.
- **Entregado:** `assembleRelease` 1.6.0 (`versionCode 8`), APK V2 verificado y release
  `v1.6.0` publicado en GitHub.
- **Pendiente:** probar en teléfono la migración Room 16→17 instalando `-r` encima;
  conectar los estilos de barra al reproductor local y de vídeo (fase 4); fases 3, 4-11,
  13 y el resto de la 14.

### 2026-12-19 — Screenshot testing con test suites de AGP

- **Qué:** test suites de AGP 9.5.1 (`screenshotTests.create("screenshotTest")`, engine
  `0.0.1-alpha16`, variante `debug`) en `app/build.gradle.kts`; flags experimentales en
  `gradle.properties`; `unitTests.isIncludeAndroidResources = true`; `enableUnitTest = true`
  para todas las variantes vía `androidComponents`; prueba en
  `app/src/screenshotTest/kotlin/.../ui/preview/ScreenshotPreviews.kt`.
- **Tareas:** `gradlew :app:updateDebugScreenshotTestDefaultTestSuite` (genera referencia en
  `app/src/screenshotTestDefaultDebug/reference/`) y
  `gradlew :app:testDebugScreenshotTestDefaultTestSuite` (verde 2026-12-19).
- **Origen:** SOL-2026-12-19-007 del expediente Herramientas (preview local del frontend).
