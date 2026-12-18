# VaultTube — Pendientes de implementación

**Fecha:** 2026-12-09 (actualizado) · **Repo:** `C:\Users\USER\VaultTube` · **Rama:** `master`
**HEAD:** `415840c` · **Versión:** 1.6.0 (`versionCode 8`)
**Estado general:** 43 de 59 mejoras hechas y compiladas · **16 pendientes**

> Cada pendiente tiene: **qué falta**, **cómo hacerlo**, **archivos** y **riesgo**.
> Los estados viven en `VaultTube-CHECKLIST-Implementacion.md`.
>
> **Auditoría 2026-12-09 (tanda del 2026-12-05):** de los 44 commits, **31 completos**,
> **5 parciales**, **2 no funcionales** y **6 solo de documentación**. Detalle en §0.
>
> **Registro de decisiones y errores del 2026-12-09:** ver
> `VaultTube-DECISIONES-Y-ERRORES-2026-12-09.md` (misma carpeta). Contiene los 14 puntos
> pedidos por Hernán, los 11 errores con su causa en el código y la regla de cierre.

---

## 0. Auditoría de los 44 commits del 2026-12-05

Todos los commits existen y son ancestros de `master` (`415840c`), y todo el código está
incluido en la release **1.6.0** (APK del commit `449f48b`, instalado en el Xiaomi 12).
Lo que falla no es el commit: son **features declaradas que nunca se conectaron**.

**Leyenda:** `[x]` hecho · `[~]` parcial · `[ ]` pendiente · `—` no aplica (solo docs)
**Compilada:** el código está dentro del build 1.6.0 (no implica que funcione).

| # | Commit | Actualización | Hecha | Compilada | Verificación |
|---|---|---|---|---|---|
| 1 | `e00ee4b` | Plan de 52 mejoras y backlog | — | — | Solo documentación |
| 2 | `cf714bc` | Espacio real del volumen de destino | [x] | [x] | `ensureSpace`/`validateSpace` en uso |
| 3 | `e1a1357` | Feed real de Shorts con paginación | [x] | [x] | `browseShortsPage` usado (7 sitios) |
| 4 | `b5ad009` | Marcar VT-50 y VT-51 hechas | — | — | Solo documentación |
| 5 | `208793e` | Peticiones VT-108..VT-112 | — | — | Solo documentación |
| 6 | `75b6a74` | Scroll infinito con token real | [x] | [x] | `InfiniteScrollEffect` e `InfiniteGridScrollEffect` en uso |
| 7 | `96c2fcb` | Selector de calidad en hoja | [x] | [x] | `estimateBytes`/`formatSize` en uso |
| 8 | `1fc5362` | Cola persistente con progreso | [~] | [x] | Cola y pantalla funcionan; `deleteDownloadTask` y `clearFinishedDownloadTasks` **nunca se llaman** |
| 9 | `41b78f1` | Aviso de descarga y vuelo de miniatura | [x] | [x] | `DownloadChip` y `FlyingDownloadThumb` en uso |
| 10 | `af94f9b` | Botón cíclico aleatorio/repetir | [x] | [x] | `PlaybackMode` en los tres reproductores |
| 11 | `61efc5c` | Música primero y carril de vídeos | [x] | [x] | `VideoRail` en uso |
| 12 | `021ab2d` | Barra unificada «en los tres reproductores» | [~] | [x] | Solo en `MusicNowPlayingScreen`; audio local usa `Slider` y vídeo usa `PlayerSlider` |
| 13 | `75702a9` | Limpiador de nombres | [x] | [x] | `MetadataCleaner` usado + pruebas |
| 14 | `7592e16` | Opt-in Material3 en fila de tarea | [x] | [x] | Correcto |
| 15 | `24d8317` | Ficha de vídeo tipo watch page | [x] | [x] | `YouTubeVideoSheet` usado desde `VideoPlayerScreen` |
| 16 | `6127de5` | Motor de gustos con decaimiento | [x] | [x] | `TasteEngine` usado en `YouTubeScreen` |
| 17 | `8601fb1` | Color dinámico por carátula | [x] | [x] | `rememberArtworkColors` en uso |
| 18 | `b6ebd01` | Fondo mesh reactivo al ritmo | [x] | [x] | `MeshGradientBackground` + `rememberBeatPulse` |
| 19 | `834f917` | OLED negro puro en AMOLED | [x] | [x] | `isLikelyAmoledScreen` en `MainActivity` |
| 20 | `c600ae1` | Vidrio esmerilado en mini-player | [~] | [x] | Solo `alpha = 0.86f`; no hay blur/haze real |
| 21 | `1dfbf72` | Entrada animada de la carátula | [x] | [x] | `coverScale` real; el vuelo mini→reproductor no está conectado |
| 22 | `c89f6b5` | Carrusel 3D de carátulas | [x] | [x] | `CoverFlowDialog` en uso |
| 23 | `a21df0c` | Onda real de archivos locales | [x] | [x] | `WaveformGenerator` en uso |
| 24 | `95d79f1` | Estilos de barra elegibles | [x] | [x] | Preferencia leída por `UnifiedSeekBar` |
| 25 | `1832ebd` | Números tabulares | [ ] | [x] | `TabularNumbers` declarado y **nunca usado** |
| 26 | `c4b16eb` | Marquesina condicional | [x] | [x] | `MarqueeBehaviour` en el mini-player |
| 27 | `e0aae9e` | Resumen Bento Grid | [x] | [x] | `BentoSummary` en Mi música |
| 28 | `b6797ca` | Ilustraciones en estados vacíos | [x] | [x] | `IllustratedEmptyState` en uso |
| 29 | `02d5854` | Háptica con ajuste del usuario | [~] | [x] | La háptica funciona, pero `saveHapticsEnabled` **no se llama**: falta el interruptor |
| 30 | `53e8bb8` | Cinco paletas curadas | [x] | [x] | En la galería |
| 31 | `bacb5e9` | Modo Focus | [x] | [x] | `focusMode` conectado |
| 32 | `87b3c0a` | VT-71 cubierta | — | — | Solo documentación |
| 33 | `be0da8e` | Fundido configurable | [x] | [x] | Aplicado en `PlaybackService` |
| 34 | `72372b3` | Control de tono junto a velocidad | [ ] | [x] | El slider solo cambia estado local: **no aplica `PlaybackParameters`** |
| 35 | `034c9b6` | Marcadores con nombre por pista | [x] | [x] | `TrackBookmarksDialog` en uso |
| 36 | `9bfb618` | Bucle A-B | [x] | [x] | `AbLoopDialog` en uso |
| 37 | `fe7eedd` | Presets de ecualizador | [x] | [x] | `applyCustomPreset` en uso |
| 38 | `5959b8a` | VT-77 cubierta | — | — | Solo documentación |
| 39 | `7ed5ce3` | Sleep timer con bajada progresiva | [x] | [x] | `onFade` conectado en Audio y Vídeo |
| 40 | `d890a9b` | Letras sincronizadas | [~] | [x] | Diálogo y descarga funcionan; `cachedOnly` y `saveLocal` **nunca se usan** (sin caché offline) |
| 41 | `941aeb6` | Modo solo audio para vídeos | [x] | [x] | Ajuste leído en `YouTubeScreen` |
| 42 | `8770720` | VT-81 cubierta | — | — | Solo documentación |
| 43 | `9078f7d` | Siguiente no repite pista en YT Music | [x] | [x] | `playRemoteQueue` en uso |
| 44 | `84726ac` | Cerrar el Box de `YouTubeScreen` | [x] | [x] | Correcto |

**Resumen:** 31 completas · 5 parciales (#8, #12, #20, #29, #40) · 2 no funcionales (#25, #34) · 6 solo docs.

---

## 0-bis. Lo que NO quedó hecho de verdad (7 ítems)

| # | Commit | Qué falta exactamente | Archivos | Cómo cerrarlo |
|---|---|---|---|---|
| A | `1fc5362` | La cola no se limpia: `deleteDownloadTask` y `clearFinishedDownloadTasks` no tienen llamadas | `data/AppDatabase.kt`, `ui/feature/downloads/DownloadsScreen.kt`, `DownloadManager` | Llamar `clearFinishedDownloadTasks()` al abrir la pantalla y `deleteDownloadTask(id)` en el botón de borrar tarea |
| B | `021ab2d` | La barra unificada solo está en 1 de 3 reproductores | `AudioPlayerLayouts.kt:368`, `VideoPlayerScreen.kt:1529` | Sustituir el `Slider` del audio local por `UnifiedSeekBar` y usarla también en vídeo |
| C | `c600ae1` | No hay vidrio real: solo translucidez | `ui/common/AudioMiniPlayer.kt` | Aplicar `Modifier.blur(20.dp)` a la capa de fondo (o Haze) y dejar el contenido nítido; si no, renombrar la función |
| D | `1832ebd` | `TabularNumbers` nunca se aplica | `ui/theme/Type.kt`, `UnifiedSeekBar.kt`, `PlayerSlider.kt`, `MusicProfileScreen.kt` | Usar `TabularNumbers` en tiempos, contadores y porcentajes |
| E | `02d5854` | No existe el interruptor de háptica | `ui/feature/settings/SettingsSections.kt` | Fila en Ajustes › Accesibilidad que lea `hapticsEnabled` y llame `saveHapticsEnabled()` |
| F | `72372b3` | El tono no hace nada | `ui/feature/player/PlaybackSpeedDialog.kt` | Al soltar el slider, aplicar `PlaybackParameters(speed = speed, pitch = pitch)` al `Player` de Media3 |
| G | `d890a9b` | Sin caché offline de letras | `data/lyrics/LyricsClient.kt`, `AudioPlayerScreen.kt` | Intentar `cachedOnly` antes de la red y añadir «Guardar letras» que llame `saveLocal()` |

**Orden recomendado dentro de esta tanda:** F (tono, rompe una función visible) → A (cola) →
E (háptica) → D → B → G → C.

---

## 1. Reproductor de música (7 pendientes)

### 1.1 · Fondo con carátula desenfocada + color plano derivado
- **Qué falta:** hoy el fondo usa un degradado mesh. Lark usa el **color dominante de la portada** como fondo plano con la carátula muy difuminada encima.
- **Cómo:** en `AudioPlayerScreen`/`AudioPlayerContent`, extraer la paleta con `androidx.palette` desde `albumArtUri` y pintar `Box(background = dominantColor)`; encima, `AsyncImage` con `blur(60.dp)` y `alpha(0.55f)`.
- **Archivos:** `ui/feature/player/AudioPlayerLayouts.kt`, `ui/theme/ArtworkColor.kt` (ya existe).
- **Riesgo:** bajo. Solo presentación.

### 1.2 · Carátula grande con esquinas más redondeadas
- **Qué falta:** la portada ya es grande; falta igualar el radio y el tamaño relativo de Lark (~70 % del ancho, radio 28 dp).
- **Cómo:** ajustar `fillMaxWidth(0.82f)` → `0.72f` y `RoundedCornerShape(32.dp)` → `28.dp`.
- **Archivos:** `AudioPlayerLayouts.kt`, línea ~452.
- **Riesgo:** bajo.

### 1.3 · Título enorme en dos líneas sin competir con el corazón
- **Qué falta:** el título usa `headlineSmall`; Lark lo muestra en dos líneas grandes y el corazón separado.
- **Cómo:** subir a `headlineMedium`, `maxLines = 2`, y mover el corazón a la fila secundaria o al menú.
- **Archivos:** `AudioPlayerLayouts.kt` (`mediaInfo`).
- **Riesgo:** bajo.

### 1.4 · Fila principal de exactamente 3 botones centrados
- **Qué falta:** `MusicPlayerControls` ya centra el play, pero incluye además el botón de modo de reproducción a la izquierda.
- **Cómo:** mover aleatorio/repetir a la **fila secundaria** y dejar solo anterior · play · siguiente.
- **Archivos:** `ui/feature/player/MusicPlayerControls.kt`.
- **Riesgo:** bajo. El play ya está a ±2 px del centro (VT-204), no romper eso.

### 1.8 · Menú de tres puntos reorganizado como Lark
- **Qué falta:** el menú ya existe pero con orden distinto.
- **Cómo:** ordenar: *Reproducir a continuación · Añadir a lista · Ir al artista · Compartir* (3 botones grandes arriba) y luego *Velocidad · EQ · Temporizador · Info · Eliminar*.
- **Archivos:** `AudioPlayerLayouts.kt` (`AudioPlayerTopBar`).
- **Riesgo:** bajo.

### 1.9 · Carátula en disco de vinilo con progreso circular
- **Qué falta:** no existe.
- **Cómo:** opción en Ajustes (`artworkShape == "vinyl"` ya existe en la preferencia). Dibujar la portada en `CircleShape` con un `Canvas` que pinte el progreso como arco exterior.
- **Archivos:** `AudioPlayerLayouts.kt`, `data/ThemePreferences.kt`.
- **Riesgo:** medio. El `Canvas` con progreso debe pausarse con "reducir movimiento".

### 1.10 · Lockscreen con carátula grande y tiempo restante
- **Qué falta:** depende de la notificación de medios.
- **Cómo:** personalizar `MediaNotification.Provider` en `PlaybackService` con `MediaStyle`: carátula grande, título y `-mm:ss` restante.
- **Archivos:** `service/PlaybackService.kt`.
- **Riesgo:** **alto** — requiere `POST_NOTIFICATIONS` concedido y prueba en dispositivo. Hoy está denegado.

---

## 2. Mini-reproductor (2 pendientes)

### 2.5 · Tocar la carátula alterna transcurrido / restante
- **Qué falta:** el mini no muestra tiempo.
- **Cómo:** añadir el tiempo junto al título y alternarlo con `remember { mutableStateOf(false) }` al tocar la carátula (`Modifier.clickable`).
- **Archivos:** `ui/common/AudioMiniPlayer.kt`.
- **Riesgo:** bajo.

### 2.6 · Modo compacto de una línea
- **Qué falta:** no existe.
- **Cómo:** preferencia `compactMiniPlayer: Boolean` en `ThemePreferences`; cuando esté activa, ocultar la línea del artista y bajar la altura de 64 dp a 52 dp.
- **Archivos:** `AudioMiniPlayer.kt`, `VideoMiniPlayer.kt`, `ThemePreferences.kt`.
- **Riesgo:** bajo.

---

## 3. Biblioteca (6 pendientes)

### 3.1 · Chips horizontales en vez de pestañas fijas
- **Qué falta:** hoy hay 4 pestañas fijas (Audios, Vídeos, Listas, Historial). Lark usa chips desplazables con más categorías.
- **Cómo:** sustituir el `TabRow` por `LazyRow` de `FilterChip`; añadir las categorías nuevas: Canciones · Vídeos · Playlists · Carpetas · Artistas · Álbumes.
- **Archivos:** `ui/feature/library/HomeScreen.kt`, `HomeTabPager.kt`, `data/MediaTab.kt`.
- **Riesgo:** **alto** — toca la navegación principal y el pager sincronizado. Hacerlo después de 3.5 y 3.6.

### 3.5 · Álbumes con el color dominante de la portada como marco
- **Qué falta:** no existe pestaña de Álbumes.
- **Cómo:** nueva `MediaTab.ALBUMS`; agrupar `AudioModel` por `albumId`; `Palette` para el fondo del marco + portada circular encima.
- **Archivos:** `MediaTab.kt`, `HomeTabPager.kt`, `ui/feature/library/components/` (nuevo `AlbumListItem.kt`).
- **Riesgo:** medio-alto. Requiere agrupar datos correctamente y manejar álbumes sin carátula.

### 3.6 · Artistas con avatar circular y contador
- **Qué falta:** no existe pestaña de Artistas.
- **Cómo:** nueva `MediaTab.ARTISTS`; agrupar por `AudioModel.artist`; avatar circular con `albumArtUri` del primer álbum del artista; contador de pistas y 2 vistas previas.
- **Archivos:** igual que 3.5.
- **Riesgo:** medio. Artistas vacíos o `"<unknown>"` deben agruparse aparte.

### 3.7 · Archivos ocultos con lista persistente
- **Qué falta:** no existe.
- **Cómo:** tabla Room `hidden_media(uri, hiddenAt)` → **migración 18 → 19**. Filtrar en las consultas de biblioteca. Pantalla de gestión en Ajustes.
- **Archivos:** `data/AppDatabase.kt`, `ui/feature/settings/`.
- **Riesgo:** **alto** — migración de base de datos. Probar instalando encima, nunca limpio.

### 3.8 · Papelera de 30 días con restauración
- **Qué falta:** no existe.
- **Cómo:** tabla `trash_entries(id, uri, displayName, deletedAt, isVideo, originalPath)` → **migración 18 → 19**. Al borrar, mover el archivo a `Android/media/<pkg>/.trash/` en vez de eliminarlo. Pantalla con pestañas Audio/Vídeo y vaciado automático a los 30 días.
- **Archivos:** `data/AppDatabase.kt`, `ui/feature/trash/` (nuevo), `VideoViewModel`, `AudioViewModel`.
- **Riesgo:** **muy alto** — toca archivos del usuario y base de datos. Es el cambio más delicado de toda la lista. Requiere prueba en dispositivo antes de publicar.

### 3.9 · Acciones al deslizar la fila
- **Qué falta:** no existe.
- **Cómo:** envolver cada fila en `SwipeToDismissBox` de Material3: deslizar a la derecha = añadir a lista, a la izquierda = borrar.
- **Archivos:** `ui/feature/library/components/MediaLists.kt`, `FolderCards.kt`.
- **Riesgo:** medio. Puede chocar con el gesto de selección múltiple.

---

## 4. Ajustes (1 pendiente)

### 6.3 · Temporizador con el valor en la fila
- **Qué falta:** el sleep timer solo está dentro del reproductor.
- **Cómo:** fila en Ajustes › Reproducción que muestre "Apagado" o "12 min restantes", con un diálogo de opciones (5, 10, 15, 30, 60 min, fin de pista).
- **Archivos:** `ui/feature/settings/SettingsSections.kt`, `lib/sleep-timer` o equivalente.
- **Riesgo:** bajo.

---

## 5. Lo que hay que resolver ANTES de seguir

| # | Bloqueo | Por qué importa |
|---|---|---|
| B-1 | **Probar la release actual en el teléfono** | 43 cambios compilan, pero la UI nueva (tema, listas, filas) nunca se ha visto en pantalla |
| B-2 | **`POST_NOTIFICATIONS` denegado** | Bloquea 1.10 y los controles en pantalla bloqueada |
| B-3 | **Migración Room 18 → 19** | Necesaria para 3.7 y 3.8; probar instalando encima, nunca limpio |
| B-4 | **Respaldo del keystore** | Ya está en la laptop; copiarlo a dos sitios |

---

## 6. Orden recomendado

| Orden | Ítems | Motivo |
|---|---|---|
| 1 | 1.1, 1.2, 1.3, 1.4, 1.8 | Rediseño visual del reproductor, sin tocar datos |
| 2 | 2.5, 2.6, 6.3 | Cambios pequeños y visibles |
| 3 | 3.5, 3.6 | Pestañas nuevas de Álbumes y Artistas |
| 4 | 3.1 | Chips horizontales, después de tener las categorías |
| 5 | 3.9 | Deslizar filas |
| 6 | 3.7, 3.8 | Migración Room; al final y con prueba en dispositivo |
| 7 | 1.9, 1.10 | Vinilo y lockscreen; requieren notificación verificada |

---

## 7. APK actual

| Dato | Valor |
|---|---|
| Ruta | `C:\Users\USER\VaultTube\app\build\outputs\apk\release\app-release.apk` |
| Firma | `dfe2cde0…` — coincide con la app instalada |
| Commit | `415840c` en `origin/master` |
| Pruebas | 81 en verde, 0 fallos |

**Nota:** el APK del commit `415840c` incluye 3.2 y 3.4 pero hay que recompilarlo para incluirlos (el último `assembleRelease` fue antes de esos dos cambios). Solo se ha verificado `compileFastDebugKotlin` sobre ellos.
