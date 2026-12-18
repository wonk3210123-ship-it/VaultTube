# VaultTube — Plan de implementación, mejora por mejora

> Documento de ejecución. Cada ítem tiene: **qué se construye**, **cómo**, **archivos** y
> **verificación**. Complementa a:
> - `~/.commandcode/plans/vaulttube-reconstruccion-navegacion-apariencia.md` (arquitectura)
> - `C:\vt\docs\BACKLOG-RECONSTRUCCION.md` (inventario con IDs)
>
> Total: **187 ítems del backlog + 15 nuevos de navegación/apariencia = 202**.
> Convención de estado: `Nueva` → `En curso` → `Hecha`.

---

## 0. Reglas de ejecución (aplican a todos los ítems)

**Decisiones cerradas con Hernán (2026-12-07)**

| Tema | Decisión |
|---|---|
| Búsqueda por sonido (tarareo) | **Eliminada**. Ni botón ni promesa: se quita de VT-372 y del alcance. |
| Base del proyecto | **Se actualiza VaultTube**, no se crea proyecto nuevo. Se conservan identidad, tablas y el historial del usuario. |
| Rama de trabajo | **master**, un commit por ítem, push al terminar cada uno. |
| Memoria | `docs/00-MEMORIA-EFICIENTE.md` se actualiza en cada commit de fase, no solo el CHANGELOG. |

**Rama y commits**
- Rama de trabajo: **`master`** (decidido). Se actualiza desde `origin` antes de empezar cada
  sesión.
- **Un commit por ítem** cuando el ítem es autónomo; commits agrupados por fase cuando el
  ítem depende de otro y no compila solo.
- Mensaje conventional en español: `feat(reproductor): VT-221 controles en tres botones`.
- **Nunca** push al `upstream` (`mohamedaminelouati/O-Media-Player`).

**Calidad (regla del proyecto)**
- **Se compila en la misma PC donde se hacen los cambios.** Nunca en otra: separar edición
  y compilación dejaba trabajo sin validar y se perdía parte de lo hecho.
- Esta laptop ya tiene la keystore de release (`~/.vaulttube/vaulttube-release.jks`) y las
  claves `VAULT_*` en `~/.gradle/gradle.properties`, así que aquí se compilan releases
  firmadas y se instalan con `adb install -r`.
- Ningún ítem se marca `Hecha` sin `compileFastDebugKotlin` o `assembleRelease` en verde.
- Cada ítem cerrado añade entrada en `CHANGELOG.md` y en `docs/00-MEMORIA-EFICIENTE.md`.

**Riesgo común**
- Todo cambio de UI se prueba en el Xiaomi 12 (`192.168.1.238`, adb inalámbrico).
- Toda animación respeta "reducir movimiento" del sistema.

---

## FASE 0 — Cimientos técnicos (12 ítems)

### VT-200 · Servicio persistente en segundo plano
- **Qué**: que la reproducción no muera al deslizar la app fuera de recientes.
- **Cómo**: en `PlaybackService.onTaskRemoved`, quitar `stopSelf()`; solo guardar estado.
  Devolver `START_STICKY` en `onStartCommand`.
- **Archivos**: `service/PlaybackService.kt:470-477`.
- **Verifica**: reproducir → deslizar fuera de recientes → sigue sonando.

### VT-201 · Wake lock del reproductor
- **Qué**: que con pantalla apagada no se detenga el buffering.
- **Cómo**: `player.setWakeMode(C.WAKE_MODE_NETWORK)` al construir ExoPlayer.
  Añadir `<uses-permission android:name="android.permission.WAKE_LOCK"/>`.
- **Archivos**: `service/PlaybackService.kt:110-124`, `AndroidManifest.xml:14-15`.
- **Verifica**: pantalla apagada 10 min, sigue reproduciendo.

### VT-202 · WifiLock para streams
- **Qué**: que el Wi-Fi no duerma con vídeo de YouTube en segundo plano.
- **Cómo**: `WifiManager.createWifiLock(WIFI_MODE_FULL_HIGH_PERF)` adquirido al reproducir
  stream remoto y liberado al pausar/parar.
- **Archivos**: `service/PlaybackService.kt` (nuevo helper), `AndroidManifest.xml`
  (`ACCESS_WIFI_STATE`).
- **Verifica**: vídeo remoto con pantalla apagada 10 min sin cortes.

### VT-203 · Restaurar cola tras muerte del proceso
- **Qué**: al volver a la app, reconstruir pista y posición.
- **Cómo**: persistir cola + índice + posición en DataStore al pausar/onDestroy; reconstruir
  en `onCreate` sin auto-play.
- **Archivos**: `service/PlaybackService.kt`, `data/ThemePreferences.kt` (claves de cola).
- **Verifica**: matar la app desde ajustes y reabrir → la pista y la posición vuelven.

### VT-204 · Componente único `MusicPlayerControls`
- **Qué**: un solo juego de controles para el reproductor local y el de YT Music, con el
  play centrado de verdad.
- **Cómo**: `Box(fillMaxSize)` con el play en `Alignment.Center` y dos `Row` laterales con
  el mismo ancho; `navigationBarsPadding()`; hueco inferior mínimo 24 dp.
- **Archivos**: nuevo `ui/feature/player/MusicPlayerControls.kt`;
  `AudioPlayerLayouts.kt:375-420`, `MusicNowPlayingScreen.kt:264-296`.
- **Verifica**: play a ±2 px del centro en 1080 px y en horizontal.

### VT-205 · `SeekBarStyle` tipado y con selector
- **Qué**: dejar de usar `String` y poder elegir estilo de barra.
- **Cómo**: `enum class SeekBarStyle { LINE, DOTS, WAVE, WATER, FIRE, ELECTRIC, GAS, SMOKE }`;
  getter/setter en `ThemePreferences`; selector en Ajustes > Reproductor.
- **Archivos**: `data/ThemePreferences.kt:48,228,262`, `ui/common/UnifiedSeekBar.kt:48`,
  `ui/feature/settings/SettingsPlayerSections.kt`.
- **Verifica**: cambiar estilo y verlo en YT Music y en el local.

### VT-206 · Carátula persistida en `play_stats`
- **Qué**: que las historias puedan mostrar carátulas reales.
- **Cómo**: añadir `artworkUri: String?` y `albumId: Long?` a `PlayStat`; migración Room;
  poblar desde `PlaybackConnection` al registrar reproducción; si falta, resolver al vuelo.
- **Archivos**: `data/AppDatabase.kt:109-120` (+ migración), `media/PlaybackConnection.kt`,
  `ui/feature/musicprofile/MusicProfileScreen.kt:799-824`.
- **Verifica**: reproducir 3 pistas nuevas → abrir historias → se ven sus carátulas.

### VT-207 · Nuevos órdenes de biblioteca
- **Qué**: A-Z y duración más larga.
- **Cómo**: ampliar `MediaSortOrder` y `sortedWithOrder`; añadir a los menús de orden.
- **Archivos**: `data/MediaSortOrder.kt` (o equivalente), `HomeTabPager.kt`.
- **Verifica**: ordenar por A-Z y por duración en Audios y Vídeos.

### VT-208 · Foco de audio y gapless
- **Qué**: no pausar al sonar otra app (configurable) y sin silencio entre pistas.
- **Cómo**: `setAudioAttributes(..., handleAudioFocus = true/false)` según preferencia;
  `setPauseAtEndOfMediaItems(false)` para gapless.
- **Archivos**: `service/PlaybackService.kt:110-124`, nuevas claves en `ThemePreferences`,
  sección de Ajustes de reproducción.
- **Verifica**: con toggle activado, otra app no pausa; pista siguiente entra sin hueco.

### VT-209 · Guía de batería del fabricante
- **Qué**: evitar que MIUI mate el servicio.
- **Cómo**: pantalla con pasos por fabricante y botón que abre los ajustes de batería del
  sistema (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`).
- **Archivos**: nueva `ui/feature/settings/BatteryGuideScreen.kt`, ruta en Ajustes.
- **Verifica**: llegar a los ajustes del sistema con un toque.

### VT-210 · Dividir `YouTubeScreen.kt`
- **Qué**: bajar de 2359 líneas antes de añadir funciones.
- **Cómo**: extraer sin cambios de comportamiento en:
  `yt/feed/YouTubeHomeFeed.kt`, `yt/shorts/YouTubeShorts.kt`,
  `yt/channel/YouTubeChannel.kt`, `yt/search/YouTubeSearch.kt`,
  `yt/common/YouTubeCards.kt`.
- **Archivos**: `ui/feature/youtube/YouTubeScreen.kt`.
- **Verifica**: diff funcional vacío; compila y la sección se comporta igual.

### VT-211 · Tokens de diseño
- **Qué**: tipografía y color expresivos reutilizables.
- **Cómo**: añadir a `Type.kt` `heroNumber`, `posterTitle`, `chapterTag`, `creditsLine`;
  helper `ArtworkTint.triad(uri)` sobre `ArtworkColors`.
- **Archivos**: `ui/theme/Type.kt`, `ui/theme/ArtworkColor.kt`.
- **Verifica**: usados por las historias y el tema sin duplicar estilos.

---

## FASE 1 — Reproductor de música (34 ítems)

### Unificación y paridad
- **VT-220 · Paridad YT Music ↔ local**: portar a `MusicNowPlayingScreen` cola, menú Más,
  letras, velocidad, EQ, marcadores, A-B y temporizador, reutilizando los diálogos
  existentes de `ui/feature/player/`. Archivos: `MusicNowPlayingScreen.kt`. Verifica: las 9
  funciones abren y operan en YT Music.
- **VT-221 · Tres botones en fila principal**: fila con anterior/play/siguiente; utilidades
  (EQ, Letras, Aleatorio) en fila secundaria. Archivos: `MusicPlayerControls.kt` (VT-204).
  Verifica: el play queda centrado y la fila secundaria no se solapa.
- **VT-222 · Refuerzo de volumen visible 0–300 %**: ver VT-513 (misma implementación).
- **VT-223 · Corazón de favorito**: ver VT-512.
- **VT-224 · Menú de 3 botones grandes + acciones**: estructura de
  `ModalBottomSheet` con cabecera (título, artista, vistas) y 3 acciones destacadas.
  Archivos: nuevo `PlayerMoreSheet.kt`. Verifica: abre desde los dos reproductores.
- **VT-225 · Selector Canción | Video**: pastilla doble en la cabecera del reproductor;
  alterna entre `isVideo` y audio sin perder posición. Archivos:
  `MusicNowPlayingScreen.kt`, `PlaybackConnection` (cambiar media item conservando posición).
- **VT-226 · "TU FILA" bajo los controles**: texto pulsable que abre `PlaybackQueueSheet`.
  Archivos: `MusicPlayerControls.kt`.
- **VT-227 · Fila de acciones con contadores**: me gusta con contador, comentarios con
  contador y botón "más". Fuente de datos: contadores de InnerTube ya parseados.
- **VT-228 · Editar metadatos**: lápiz en la cabecera de la hoja; formulario título/artista/
  álbum; guarda en Room como sobrescritura (nueva tabla `metadata_overrides`).
- **VT-229 · Tono de llamada**: `RingtoneManager.setActualDefaultRingtoneUri` con permiso
  `WRITE_SETTINGS`; guía si el permiso falta. Solo para archivos locales.
- **VT-230 · Modo ahorro de energía en reproducción**: desactiva visualizador, partículas,
  blur y reduce frecuencia de refresco de progreso.
- **VT-231 · Ocultar pista**: nueva tabla `hidden_media`; la pista desaparece de listas y
  aparece en Ajustes > Archivos ocultos (VT-282).

### Los 14 adicionales
| ID | Qué | Cómo | Archivos | Verifica |
|---|---|---|---|---|
| VT-240 | Fondo con carátula desenfocada | `AsyncImage` fill + `blur(60.dp)` detrás del contenido | `MusicNowPlayingScreen.kt`, `AudioPlayerLayouts.kt` | fondo visible sin tapar texto |
| VT-241 | Chip de velocidad | Chip bajo los controles que abre `PlaybackSpeedDialog` | `MusicPlayerControls.kt` | abre y muestra la velocidad activa |
| VT-242 | "A continuación" | Título + carátula de `currentQueue[+1]` sobre los controles | `MusicPlayerControls.kt` | cambia al pasar de pista |
| VT-243 | Deslizar carátula | `HorizontalPager` invisible sobre la carátula → anterior/siguiente | `MusicNowPlayingScreen.kt` | deslizar cambia de pista |
| VT-244 | Doble toque = favorito | `detectTapGestures(onDoubleTap)` sobre la carátula | idem | alterna corazón |
| VT-245 | Selector de salida de audio | `AudioManager.getDevices` + `setCommunicationDevice` | `VolumePanel.kt` | lista dispositivos reales |
| VT-246 | Radio/Mix | `InnerTubeClient.browseMix(videoId)` → cola infinita | `YouTubeScreen.kt`, `PlaybackConnection` | arranca mezcla desde la pista |
| VT-247 | Ir al artista | Navega a la ficha de artista del canal actual | `MusicNowPlayingScreen.kt` | abre ficha |
| VT-248 | Contador de me gusta | Número junto al pulgar | `PlayerMoreSheet.kt` | coincide con el feed |
| VT-249 | Contador de comentarios | Número junto al bocadillo | idem | coincide |
| VT-250 | Compartir como tarjeta | Render de composable a Bitmap + `FileProvider` + share | nuevo `ShareCard.kt` | abre el selector con imagen |
| VT-251 | Traducir letra | Llama a un traductor HTTP y muestra el resultado bajo la letra | `LyricsDialog.kt` | traduce y cachea |
| VT-252 | Overlay de volumen | Ya existe `VerticalIndicator`: mostrarlo al pulsar teclas físicas con `AudioManager` focus | `PlayerOverlays.kt` | aparece con teclas |
| VT-253 | Fundido al play/pausa | `Animatable` de volumen 0.7→1.0 en 180 ms al reanudar | `PlaybackService.kt` | sin clic audible |

### Lockscreen y vinilo
- **VT-232 · Vinilo con progreso circular**: `VinylArtwork` con disco negro, surcos
  concéntricos, etiqueta = carátula recortada, aguja opcional; progreso con `drawArc(270°)`
  y arrastre por ángulo → `seekTo`. Gira solo si `isPlaying`, conservando el ángulo.
  **Archivos**: nuevo `ui/feature/player/VinylArtwork.kt`, `seekBarStyle = VINYL`.
  **Verifica**: gira, pausa sin reiniciar, arrastre preciso.
- **VT-233 · Lockscreen enriquecido**: `MediaNotificationProvider` propio con carátula
  grande, título, artista, progreso con tiempo restante y 3 botones.
  **Archivos**: nuevo `service/NowPlayingNotificationProvider.kt`, `PlaybackService.kt:302-389`.
  **Verifica**: capturar la pantalla de bloqueo y comparar con la referencia de Hernán.
- **VT-234 · Vídeo en segundo plano**: según decisión — audio continúa, PiP si está
  disponible, notificación con "Volver al vídeo".
  **Archivos**: `MainActivity.kt:578-595`, `VideoPlayerScreen.kt:196-201`, notificación.

---

## FASE 2 — Mini reproductor (7 ítems)

| ID | Qué | Cómo | Archivos |
|---|---|---|---|
| VT-260 | Progreso en el borde | `LinearProgressIndicator` de 2.5 dp pegada al borde inferior | `AudioMiniPlayer.kt`, `VideoMiniPlayer.kt` |
| VT-261 | Deslizar abajo = cerrar | Ya existe en `NowPlayingBar`: también desde el mini player | `NowPlayingBar.kt:63-78` |
| VT-262 | Deslizar arriba = abrir | `dragY < -80` → navegar a reproductor | idem |
| VT-263 | Aleatorio y play a la derecha | Reordenar la fila de controles | `AudioMiniPlayer.kt:217-285` |
| VT-264 | Alternar transcurrido/restante | Estado local en la carátula | idem |
| VT-265 | Modo compacto | Variante de una línea cuando la barra inferior está visible | idem |
| VT-266 | Rebote al cambiar de canción | `Animatable` escala 0.96→1.0 | idem |

---

## FASE 3 — Biblioteca y menú de archivos (15 ítems)

| ID | Qué | Cómo | Archivos |
|---|---|---|---|
| VT-270 | Quitar "Tus vídeos" de Audio | Eliminar los dos bloques `VideoRail` y el composable si queda sin uso | `HomeTabPager.kt:578-585, 825-832` |
| VT-271 | Lista/cuadrícula recordada | Ya existe `view_mode_<key>`; añadir toggle en cabecera | `HomeTabPager.kt`, `HomeHeader.kt` |
| VT-272 | Chips de filtro | Chips Descargas/Playlists/Canciones/Álbumes sobre la lista | `HomeHeader.kt` |
| VT-273 | Avatar en cabecera | Leer `UserProfilePreferences.state` y pintar avatar | `HomeHeader.kt` |
| VT-274 | Subtítulo con metadatos | "Playlist · 11 pistas", "Álbum · 12 canciones" | `HomeTabPager.kt` |
| VT-275 | Botón flotante "＋ Nueva" | `ExtendedFloatingActionButton` que abre crear lista | `HomeScreen.kt` |
| VT-276 | Sello "Privado" | Badge sobre la miniatura de listas privadas | `HomeTabPager.kt` |
| VT-277 | Carrusel Historial con insignia Shorts | Reutilizar tarjetas de YouTube en la home | `HomeTabPager.kt` |
| VT-278 | Cabeceras con chevron | "Ver todo" navega a la pestaña correspondiente | `HomeTabPager.kt` |
| VT-279 | Selección múltiple agrupada | Barra inferior con acciones + contador (ya hay `SelectionFooterBar`) | `HomeScreen.kt` |
| VT-280 | Acciones al deslizar fila | `SwipeToDismissBox` con "a continuación" y "añadir a cola" | `HomeTabPager.kt` |
| VT-281 | Menú contextual con vista previa | Long-press abre hoja con carátula y acciones | nuevo `MediaContextSheet.kt` |
| VT-282 | Archivos ocultos | Tabla `hidden_media` + pantalla de restauración | `AppDatabase.kt`, nueva pantalla |
| VT-283 | Papelera | Tabla `trash` con fecha; borrado lógico y restauración | `AppDatabase.kt`, nueva pantalla |
| VT-284 | Órdenes nuevos | Ver VT-207 |

---

## FASE 4 — YouTube (47 ítems)

### Shorts
- **VT-290 · Precarga del siguiente**: resolver el stream de `page+1` en paralelo mientras
  se ve el actual; caché por id con expiración; miniatura + spinner en vez de negro.
  **Archivos**: `YouTubeScreen.kt:1521-1547` (pasará a `yt/shorts/`). **Verifica**: deslizar
  y que el siguiente entre sin espera perceptible.
- **VT-291 · Quitar botones duplicados**: eliminar `ShortsActions` (fila inferior) y dejar
  solo `ShortsActionRail`. **Archivos**: `YouTubeScreen.kt:1658-1685`. **Verifica**: cada
  acción aparece una sola vez en pantalla.
- **VT-292 · Carga vacía**: instrumentar el error real de `browseShortsPage` y mostrarlo;
  reintento con rotación de semilla. **Verifica**: con un caso que falle, el mensaje dice la causa.
- **VT-293 · Directos**: leer `hlsUrl`/`dashMpdUrl` del extractor y reproducir con
  `HlsMediaSource`/`DashMediaSource`; insignia "EN VIVO". **Archivos**: `NewPipeResolver.kt`,
  `PlaybackService.kt` (media source factory), modelos. **Verifica**: abrir un directo y verlo.
- **VT-294 · Feed único paginado + gustos**: un solo `LazyColumn` con token de continuación;
  mezcla ponderada por `TasteEngine` con retroalimentación al reproducir y descartar.
  **Verifica**: scroll infinito continuo, sin shelves sueltas.
- **VT-295 … VT-310 · Inicio (16)**: tarjetas 16:9 con duración (295), fila de acciones (296),
  carrusel Mix (297), campana con contador (298), pestañas deslizables (299), pull-to-refresh
  (300), esqueletos (301), precarga de miniaturas (302), "no recomendar canal" (303),
  "ver más tarde" (304), reordenar secciones (305), separador Shorts/vídeos (306), chips
  recordados (307), contador por suscripción (308), hora de actualización (309), modo sin
  distracciones (310). **Archivos**: `yt/feed/`.
- **VT-311 … VT-317 · Shorts (7)**: contadores reales en el rail (311), bucle (312),
  miniatura del siguiente (313), avatar/@handle/Suscribirse (314), subtítulos automáticos
  (315), lupa (316), silenciar solo el actual (317).

### Watch page
- **VT-320 … VT-335 (16)**: progreso rojo con tiempos (320), CC y ajustes (321), título con
  "…más" (322), metadatos (323), caja de comentarios con contador (324), chips de filtro
  (325), zoom por pellizco (326), bloquear controles (327), rotación automática (328),
  estadísticas para nerds (329), abrir cola (330), ver más tarde (331), compartir con marca
  de tiempo (332), capítulos en la barra (333), atajos de teclado/mando (334), historial de
  velocidades (335). **Archivos**: `VideoPlayerScreen.kt` (2033 líneas; dividir antes en
  `player/video/` por responsabilidad).

### Pestaña Tú
- **VT-340 · Cabecera de perfil**: avatar, nombre, @handle y botones. **Archivos**: nueva
  `ui/feature/youtube/YouTubeYouTab.kt`.
- **VT-341 · Historial y biblioteca con chips**: reutilizar tarjetas y chips de filtro.

---

## FASE 5 — YouTube Music (17 ítems)

| ID | Qué | Cómo |
|---|---|---|
| VT-350 | Cuadrícula 3×3 paginable | `HorizontalPager` de páginas con `LazyVerticalGrid(3)` y etiqueta+chevron por celda |
| VT-351 | Barra sobre arte desenfocado | Blur del arte de la primera fila tras la `TopAppBar` |
| VT-352 | Chips de estado de ánimo | Chips de `FEmusic_moods_and_genres` |
| VT-353 | Etiqueta de sección | Badge "ESTACIÓN"/"MIX" sobre la cabecera de shelf |
| VT-354 | Actividad reciente con metadatos | Tipo + contadores por fila |
| VT-355 | Botón "＋ Nueva" | FAB que crea playlist local o de YouTube |
| VT-356 | Comenzar mix / Ir al artista / Fijar | Acciones del menú con `browseMix` y navegación |
| VT-357 | Descartar fila | `discard` de InnerTube + feedback al motor de gustos |
| VT-358 | Tres botones grandes del menú | Reproducir a continuación · Guardar · Compartir |
| VT-359 | Vistas del canal | Parsear `videoCountText`/`subscriberCountText` |
| VT-360 | Pantalla propia de música | Nuevo módulo `ui/feature/music/` con su propio shell, sin reutilizar `YouTubeScreen` |
| VT-361 | Ficha de artista | Cabecera con foto, degradado desde la imagen y biografía expandible |
| VT-362 | Reproducir/Aleatorio/Seguir | Botonera de la ficha |
| VT-363 | Discografía por año | Agrupar `browseArtist` por año ascendente/descendente |
| VT-364 | "Aparece en" | Sección de playlists y colaboraciones |
| VT-365 | Álbum: duración total y pistas | Sumar `duration` de los items |
| VT-366 | Ordenar pistas | Duración / popularidad |

---

## FASE 6 — Búsqueda (7 ítems)

| ID | Qué | Cómo | Archivos |
|---|---|---|---|
| VT-370 | Historial reutilizable | Persistir términos en Room y flecha para reusar | `YouTubeScreen.kt`, Room |
| VT-371 | Búsqueda por voz | `RecognizerIntent` + permiso `RECORD_AUDIO` | nueva pantalla de búsqueda |
| VT-372 | Búsqueda por sonido | Botón presente; si no hay modelo, aviso "no disponible" | idem |
| VT-373 | Tarjetas de acceso | Nuevos · Rankings · Estados de ánimo | idem |
| VT-374 | Sugerencias en vivo | Endpoint `searchSuggestions` con debounce 250 ms | idem |
| VT-375 | Filtros por tipo | Chips que aplican `params` de búsqueda de YouTube | idem |
| VT-376 | Buscar dentro de lista | Campo de filtro local sobre el contenido de la lista | `HomeTabPager.kt` |

---

## FASE 7 — Mi música y Recuerdos (18 ítems)

| ID | Qué | Cómo |
|---|---|---|
| VT-380 | Portada de temporada | Pantalla de apertura con año dinámico y CTA píldora |
| VT-381 | 10 capítulos | Reestructurar `StoryPage` de 4 a 10 tipos |
| VT-382 | Carátulas reales | Usar `PlayStat.artworkUri` (VT-206) con fallback al vuelo |
| VT-383 | Tríada de color interpolada | `ArtworkTint.triad` + `animateColorAsState` 600 ms |
| VT-384 | Tipografía expresiva | `heroNumber`, `posterTitle`, `chapterTag` (VT-211) |
| VT-385 | Trazo a mano alzada | `Path` + `PathMeasure` animado 0→1, uno por capítulo |
| VT-386 | Contador NN/10 y letterbox | `TabularNumbers` + bandas que respiran al cortar |
| VT-387 | Créditos y confeti | Lista de créditos con scroll lento + confeti de la tríada |
| VT-388 | Compartir como imagen | Render a Bitmap 1080×1920 + share |
| VT-389 | Pausa y navegación por toque | Long-press pausa; toque izquierda/derecha navega |
| VT-390 | Top 100 del periodo | Query sobre `play_stats` ordenada por `playCount` |
| VT-391 | Álbum del año | Suma de `durationMs` agrupada por álbum |
| VT-392 | Canción más repetida en un día | Máximo de `playCount` por `day` |
| VT-393 | Género que más creció | Comparar dos periodos por género (usar tags del perfil) |
| VT-394 | Calendario de escucha | Rejilla mensual con intensidad por minutos |
| VT-395 | Recuerdo favorito | `favorites` con tipo `RECUERDO` |
| VT-396 | Exportar como vídeo corto | Grabar el pager con `MediaCodec`+`MediaMuxer` (fase posterior) |
| VT-397 | Comparar dos periodos | Vista lado a lado con dos `profile()` |

---

## FASE 8 — Temas y Ajustes (19 ítems)

| ID | Qué | Cómo |
|---|---|---|
| VT-400 | Nueva paleta base | Sustituir `#FF5500`/`#38BDF8` por la identidad nueva acordada |
| VT-401 | Esquema completo | Rellenar `tertiary`, containers, `outline`, `surface` tintados |
| VT-402 | Color de error real | Dejar de forzar `error = primary` en `Theme.kt:170` |
| VT-403 | Decidir Material You | Toggle explícito; por defecto respetar identidad |
| VT-404 | Vista previa en vivo del tema | `ThemePreviewCard` con carátulas reales |
| VT-405 | Carrusel de temas | Pager con la siguiente tarjeta asomando |
| VT-406 | Fila rápida de acentos | Acentos + "tema desde imagen" arriba |
| VT-407 | Lista/cuadrícula de paletas | Toggle en la galería de 56 |
| VT-408 | Historial de 5 temas | Pila persistida en DataStore |
| VT-409 | Tema por hora | Claro de día, oscuro de noche, configurable |
| VT-410 | Exportar/importar tema | JSON con los 4 ARGB + opciones |
| VT-411 | Densidad de interfaz | Compacta/normal/amplia aplicada por `LocalDensity` |
| VT-412 | Tamaño de fuente global | Escala tipográfica propia, sin romper accesibilidad |
| VT-413 | Acento por sección | `primary` distinto por sección vía `CompositionLocal` |
| VT-414 | Tiempo total música/vídeo | Pantalla con `114h 33m` y desglose |
| VT-415 | Temporizador con resumen | Mostrar minutos restantes en la fila de Ajustes |
| VT-416 | Notificaciones dedicada | Sección que explica cada botón y enlaza a ajustes del sistema |
| VT-417 | Backup JSON local | Exportar/importar preferencias y listas |
| VT-418 | Sobre: versión y licencias | Versión, GPL-3.0 y créditos de O Media Player y NewPipe |

---

## FASE 9 — Barras de progreso y subtítulos (8 ítems)

- **VT-420…VT-424 · Agua, Fuego, Electricidad, Gases, Humo**: cada uno es un
  `Modifier.drawWithContent` + `Canvas` sobre la barra, con partículas limitadas
  (`withFrameNanos`, máximo 60 partículas), pausadas al pausar.
  **Archivos**: nuevo `ui/common/seekbar/EffectSeekBars.kt`.
  **Verifica**: 60 fps estables en el Xiaomi y pausa real del efecto.
- **VT-425 · Freno de partículas**: contador global y cancelación al salir de pantalla.
- **VT-426 · Selector con vista previa**: cada estilo animado en su tarjeta.
- **VT-427 · Subtítulos en la franja de la barra**: preferencia que sustituye la barra por
  el texto de subtítulos activos (vídeo) o letra actual (audio).

---

## FASE 10 — Sistema y accesibilidad (9 ítems)

| ID | Qué | Cómo |
|---|---|---|
| VT-430 | "Volver al vídeo" en notificación | Acción que navega a `Screen.Player` |
| VT-431 | EQ por dispositivo Bluetooth | Guardar preset por `AudioDeviceInfo` y aplicar al conectar |
| VT-432 | Modo coche | Pantalla con 4 botones grandes y lectura por voz |
| VT-433 | Escalado de texto | Usar `sp` en todo y probar con 200 % |
| VT-434 | Alto contraste y daltonismo | Temas alternativos y marcadores no solo por color |
| VT-435 | Reducir movimiento | Respetar `Settings.Global.ANIMATOR_DURATION_SCALE` |
| VT-436 | Área táctil 48 dp | Auditar todos los `IconButton` pequeños |
| VT-437 | Descripciones de accesibilidad | `contentDescription` en carátulas e iconos |
| VT-438 | Aviso de consumo de datos | Estimar MB por calidad y avisar antes de reproducir en datos |

---

## FASE 11 — Navegación y apariencia (15 ítems nuevos)

> Detalle arquitectónico en `vaulttube-reconstruccion-navegacion-apariencia.md`.

| ID | Qué | Archivos |
|---|---|---|
| VT-500 | `SectionPager` con las 4 secciones | nuevo `ui/navigation/SectionPager.kt` |
| VT-501 | `SectionScrollGate` + `LocalSectionScrollGate` | nuevo `ui/navigation/SectionScrollGate.kt` |
| VT-502 | `SaveableStateHolder` por sección | `MainActivity.kt` |
| VT-503 | `SectionBottomBar` con 4 ítems por sección | nuevo `ui/navigation/SectionBottomBar.kt` |
| VT-504 | `SectionSwitcherSheet` por long-press | nuevo `ui/navigation/SectionSwitcherSheet.kt` |
| VT-505 | `ProfileTab` en Mi música | `MusicProfileScreen.kt` |
| VT-506 | Cabecera y barra de estado limpias | `MainActivity.kt`, `Theme.kt` |
| VT-507 | Onboarding de 9 pasos | `OnboardingScreen.kt` |
| VT-508 | `ThemePreviewCard` reutilizable | nuevo `ui/theme/ThemePreviewCard.kt` |
| VT-509 | `artwork_shape` (cuadrada/redondeada/circular/vinilo) | `ThemePreferences`, reproductores |
| VT-510 | `controls_style` (clásico/compacto/extendido) | `MusicPlayerControls.kt` |
| VT-511 | `VolumePanel` con acceso al EQ | nuevo `ui/feature/player/VolumePanel.kt` |
| VT-512 | Tabla `favorites` + `AnimatedHeart` | `AppDatabase.kt`, nuevo `ui/common/AnimatedHeart.kt` |
| VT-513 | Refuerzo de volumen hasta 300 % | `EqManager.kt:99-102` |
| VT-514 | Recordar pestaña por sección | `ThemePreferences` |

---

## FASE 12 — Identidad visual: logo y armonía cromática (3 ítems)

**Pedido:** crear un logo nuevo, con buenos colores y armonía cromática, y que **cada
tema** mantenga esa armonía con muchas variaciones.

### Diagnóstico del icono actual
- `drawable/ic_launcher_foreground.xml`: **anillo blanco + triángulo de play** genérico.
  No dice nada de "vault" ni de la app.
- `drawable/ic_launcher_background.xml`: degradado lineal **cielo `#87CEEB` → naranja
  `#FF6600`**. Esa pareja no tiene armonía: son casi complementarios con la misma
  luminosidad, lo que produce vibración visual y se lee como desactualizado.
- Infraestructura ya montada: **70 iconos** en `mipmap-*`, **72** adaptativos en
  `mipmap-anydpi-v26`, 40+ fondos en `drawable`. Todo generado a partir de dos colores.
- Cada icono adaptativo usa `<monochrome>` apuntando al mismo foreground.

### VT-520 · Logo nuevo "Vault" — HECHO
- **Implementado en**: `ic_launcher_foreground.xml` (bóveda-vinilo, arcos de media
  vuelta, corte en V, punto central), `ic_launcher_background.xml` (degradado
  violeta→cian) y `ic_vault_symbol.xml` reutilizable.
- **Verificado**: las 144 variantes de `mipmap-anydpi-v26` usan el foreground nuevo y
  los 36 fondos referenciados existen. Sin referencias rotas.
- **Concepto**: una **bóveda que también es un disco de vinilo**. Círculo con surcos
  concéntricos, un corte diagonal a 45° que forma una **V** implícita, y el punto de la
  aguja en el centro. Legible a 48 px (notificación) y a 512 px (store).
- **Geometría**: todo en vector, viewport 108×108, símbolo dentro del círculo seguro de
  66 dp (para que no lo recorte el mask adaptativo).
- **Construcción**: 3 capas —fondo degradado, símbolo claro, brillo especular suave—
  con `<monochrome>` propio usando solo la silueta.
- **Archivos**: `drawable/ic_launcher_foreground.xml` (nuevo símbolo),
  `drawable/ic_launcher_background.xml` (degradado armónico), nuevo
  `drawable/ic_vault_symbol.xml` reutilizable en cabeceras y splash.
- **Verifica**: instalar y ver el icono en el launcher, en la barra de estado y en
  Ajustes; comprobar que el mask circular y el squircle no lo recortan.

### VT-521 · Paleta base con armonía cromática real — HECHO
- **Implementado en**: `VaultPalette` (`ui/theme/Color.kt`) y el esquema de
  `ui/theme/Theme.kt`, que ahora rellena `tertiary` y `outline`.
- **Alias conservados**: `OmegaOrange`, `PrimaryDark`, etc. apuntan a la paleta nueva,
  así que ninguna referencia del fork se rompe.
- **Qué**: sustituir cielo+naranja por una armonía calculada, no elegida a ojo.
- **Cómo**: esquema **análogo con acento complementario**:
  - Base: **violeta índigo `#6D5AE6`** (primario).
  - Análogo: **cian eléctrico `#22D3EE`** (secundario) — 60° de separación.
  - Análogo profundo: **magenta `#E0479E`** (terciario).
  - Fondo oscuro: **`#0B0B12`** con tinte violeta, no negro puro (salvo OLED).
  - Error real: **`#F05252`**, separado del primario (hoy `error = primary`).
  - Todos los pares texto/fondo verificados a **contraste ≥ 4.5:1** (AA) y ≥ 3:1 en
    elementos grandes.
- **Regla de generación**: cada paleta se produce en espacio **HSLuv/OKLCH** rotando el
  matiz en pasos armónicos (análogo ±30°, complementario +180°, tríada +120°) y fijando
  saturación y luminosidad. Así las 56 paletas dejan de ser colores sueltos y pasan a ser
  **variaciones armónicas** de una misma familia.
- **Archivos**: `ui/theme/Color.kt`, `ui/theme/Theme.kt:66-172`,
  `ui/feature/settings/ThemeGallery.kt:65-136`.

### VT-522 · Icono y tema sincronizados
- **Qué**: que al cambiar de tema **cambie también el icono** y mantenga la armonía.
- **Cómo**: regenerar los iconos por paleta a partir de la misma función de armonía;
  el `Activity` alias ya existe (`MainActivity.kt` declara alias por color), así que solo
  hay que mapear `theme_palette_name` → alias.
- **Verifica**: cambiar a 3 paletas distintas y ver que el icono cambia con la misma
  familia cromática, sin desentonar con el launcher.

### Criterio de aceptación de la fase
- El logo se reconoce a 48 px y no se confunde con un play genérico.
- Ningún par de colores baja de 4.5:1 en texto normal.
- Las 56 paletas se generan desde la misma fórmula de armonía.
- El icono respeta `<monochrome>` en modo oscuro del launcher.

---

## Orden total de ejecución (revisado por dependencias)

```
0. Cimientos técnicos
1. Identidad visual y paleta base          ← debe ir antes de cualquier UI nueva
2. Navegación y shell                      ← define dónde vive cada pantalla
3. Preferencias de apariencia + onboarding ← antes de reproductores (los configuran)
4. Reproductor de música
5. Mini reproductor
6. Volumen, favoritos y ecualizador
7. Biblioteca y menú de archivos
8. YouTube (dividido primero, luego mejoras)
9. YouTube Music (pantalla propia)
10. Búsqueda
11. Mi música y Recuerdos
12. Barras de progreso y subtítulos
13. Temas avanzados y Ajustes
14. Sistema y accesibilidad
```

### Por qué este orden y no el anterior

**El defecto del orden previo.** Fase 11 empaquetaba tres cosas con dependencias
distintas: navegación, preferencias de apariencia (carátula, controles, volumen) y
onboarding. Pero las preferencias **se consumen en Fase 1** (el reproductor aplica
`artwork_shape` y `controls_style`). Con el orden anterior se habría construido el
reproductor con valores fijos y luego habría que refactorizarlo. Eso es exactamente el
retrabajo que hay que evitar.

### Reglas de dependencia (por qué cada fase va donde va)

| # | Fase | Depende de | Bloquea a | Razón concreta |
|---|---|---|---|---|
| 0 | Cimientos | — | todas | Migración Room y wake lock cambian la base; hacerlo después obliga a repetir |
| 1 | Identidad visual | 0 | 2, 3, 4 | Si los colores base cambian después, toda la UI nueva se repinta dos veces |
| 2 | Navegación | 0, 1 | 4, 5, 7, 8, 9, 11 | Define en qué contenedor vive cada pantalla; moverlo después reubica todas |
| 3 | Preferencias + onboarding | 0, 1 | 4, 5, 6 | `artwork_shape`, `controls_style`, `seek_bar_style` y cola de volumen se consumen en el reproductor |
| 4 | Reproductor | 0, 2, 3 | 5, 6, 11 | El mini player reutiliza los controles; Recuerdos lee favoritos |
| 5 | Mini reproductor | 4 | — | Comparte el componente de controles y el estado de reproducción |
| 6 | Volumen, favoritos, EQ | 3, 4 | 11 | La tabla `favorites` la consumen biblioteca y Mi música |
| 7 | Biblioteca | 3, 6 | 11 | Usa favoritos, órdenes y archivos ocultos |
| 8 | YouTube | 2, 0 | 9, 11 | YT Music nace de la extracción de `YouTubeScreen`; sin dividir primero, se duplica |
| 9 | YT Music | 8 | — | Reutiliza los componentes extraídos de YouTube |
| 10 | Búsqueda | 8, 9 | — | Comparte cliente InnerTube con ambas secciones |
| 11 | Mi música / Recuerdos | 4, 6, 7 | — | Consume favoritos, carátulas persistidas y el reproductor |
| 12 | Barras y subtítulos | 3, 4 | — | Los efectos son estilos del componente de barra ya existente |
| 13 | Temas avanzados | 1, 3 | — | Historial, densidad y exportar construyen sobre el sistema de temas |
| 14 | Sistema y accesibilidad | casi todas | — | Audita la app completa; hacerlo antes deja huecos |

### Puntos de control obligatorios (compuertas)

Antes de pasar de fase, se verifica que la anterior no dejó deuda:

- **Tras Fase 0**: compila y los tests existentes (75) siguen en verde. La migración Room
  se prueba actualizando desde la versión instalada, no instalando limpio.
- **Tras Fase 2**: las 4 secciones se alcanzan por swipe y por barra; el scroll se
  conserva al volver.
- **Tras Fase 3**: un onboarding desde cero elige tema, carátula, barra y controles y esos
  valores llegan al reproductor.
- **Tras Fase 4**: el play queda a ±2 px del centro y ninguna función duplicada.
- **Tras Fase 8**: la sección YouTube funciona igual que antes de dividirla.
- **Tras cada fase**: captura en el Xiaomi 12 y entrada en `CHANGELOG.md`.

### Regla de bloqueo cruzado

Si dos ítems se tocan (por ejemplo `controls_style` en Fase 3 y su aplicación en Fase 4),
el ítem **nunca se parte en dos ramas**. Se implementa el modelo de datos en la fase
temprana y el consumo en la tardía, y ambas quedan anotadas en el backlog con el mismo
prefijo para no perder la segunda mitad.

---

## Definición de "Hecha" (por ítem)

1. Código escrito y revisado con criterio senior.
2. Documentado en `CHANGELOG.md` y `docs/00-MEMORIA-EFICIENTE.md`.
3. Marcado en `docs/BACKLOG-RECONSTRUCCION.md`.
4. Commit con ID en el mensaje y push a `origin`.
5. Compilación en verde **en la PC donde se hizo el cambio** (condición para considerarlo cerrado).
