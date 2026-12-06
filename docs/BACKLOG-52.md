# Backlog VaultTube — 52 mejoras

> Decisiones de producto en `docs/PLAN-MEJORAS-52.md`.
> Estado: `Nueva` · `En curso` · `Hecha` · `Bloqueada`.
> Regla: aquí solo se edita y se sube; la compilación se hace en la PC de casa.

## Estado para compilar en casa (2026-12-06)

Hecho en esta ronda sin compilar: **VT-50 … VT-82, VT-108 … VT-113**.
Pendientes (sin tocar aún): VT-83 a VT-107.

**Versión preparada: `1.4.0` (`versionCode = 6`).** `6d8c0e5` fue el último verde
(71 tests); después solo hay `74471d1` (cola remota) y el restablecimiento del
respaldo de solo audio, ambos sin compilar.

### Resultado de la compilación en casa (2026-12-06)

**Compilaba 31 errores** (nunca se había compilado). Corregidos y ahora en verde:
`compileFastDebugKotlin`, `:app:test` (71 tests) y `assembleFastDebug`.

1. `NewPipeResolver`: `VideoStream` no tiene `averageBitrate` (solo `AudioStream`); se usa `bitrate`.
2. `YouTubeDownloader`: `downloadBoth`/`downloadSingle` llamaban a un DAO `suspend`; ahora son `suspend`.
3. `InfiniteScroll`: faltaba el import de `getValue` (delegado de `rememberUpdatedState`).
4. `UnifiedSeekBar`: faltaba `Alignment`.
5. `HomeTabPager`: faltaba `clip`.
6. `AudioPlayerScreen`: `context` se usaba antes de declararse.
7. `MusicNowPlayingScreen`: lambda devolvía `Unit?`; `animateFloat` era referencia inexistente.
8. `VideoViewModel`: no existía `setRepeatMode`; se añadió delegando a `PlaybackConnection`.
9. `YouTubeScreen`: `profile` declarado dos veces en el mismo ámbito.
10. `MetadataCleanerTest`: "WhatsApp Audio <fecha> at <hora>" devolvía "at"; se detecta el patrón completo.

**Riesgos a revisar primero al compilar:**

1. **Room v16**: migraciones `14_15` (download_tasks, sizeBytes) y `15_16`
   (track_bookmarks) escritas a mano. Si falla algo, revisar aquí primero.
2. **`YouTubeScreen`**: se añadió un `Box` contenedor y su cierre; verificar
   que la pantalla de YouTube sigue bien.
3. **Cola remota (VT-113)**: `YouTubeScreen` resuelve hasta 12 streams en
   paralelo al pulsar y entrega la cola por `media/RemoteQueueHandoff` (en
   memoria, fuera de la ruta) a Remote/MusicRemote, que llaman a
   `playRemoteQueue`. Si el reproductor abriese con una sola pista, revisar ahí.
4. **`EqManager.applyCustomPreset`**: escribe niveles con `runCatching`; en
   dispositivos sin ecualizador simplemente no hace nada.
5. **`LyricsClient`**: hace red a lrclib.net; sin red devuelve null.
6. **Nuevos diálogos** (marcadores, A-B, letras, carrusel): todos son
   composables independientes y solo se abren desde el menú.

**Comandos:**

```powershell
cd C:\vt
git pull origin master
$env:PATH = "C:\Program Files\Android\Android Studio\jbr\bin;$env:PATH"
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:test
```


## Bloque 0 — Bugs reportados (prioridad máxima)

| ID | Mejora | Estado |
|---|---|---|
| VT-50 | Falso "sin espacio" al descargar (StatFs de `/` y total×2) | Hecha (`cf714bc`) |
| VT-51 | Shorts no carga ninguno; parser sin `reelItemRenderer`/`shortsLockupViewModel` | Hecha (`e1a1357`) |
| VT-52 | Scroll infinito sin token real y con bucle del `LaunchedEffect` | Hecha (`75b6a74`) |
| VT-53 | Selector de calidad inusable (AlertDialog no desplazable) | Hecha (`96c2fcb`) |
| VT-54 | Descarga sin cola ni progreso real; falta pantalla con pestañas Música/Vídeos | Hecha (`1fc5362`) |
| VT-55 | Animación de envío a descargas y chip de progreso | Hecha (`41b78f1`) |

## Bloque A — Diseño (mejoras 1-15)

| ID | Mejora | Estado |
|---|---|---|
| VT-56 | Color dinámico por carátula en reproductor y mini-player | Hecha (`8601fb1`) |
| VT-57 | Fondo mesh gradient animado y reactivo al ritmo | Hecha (`b6ebd01`) |
| VT-58 | Modo OLED automático en pantallas AMOLED | Hecha (`834f917`) |
| VT-59 | Liquid Glass con haze en mini-player y barra inferior | Hecha (`c600ae1`; vidrio por translucidez, haze no expone efecto en esta versión) |
| VT-60 | Transición de portada compartida mini-player ↔ reproductor | Hecha (`1dfbf72`) |
| VT-61 | Carrusel 3D de carátulas opcional | Hecha (`c89f6b5`) |
| VT-62 | Onda real local con salto al tocar | Hecha (`a21df0c`) |
| VT-63 | Barra de progreso unificada con estilos elegibles | Hecha (`95d79f1`) |
| VT-64 | Tipografía tabular y fuente nueva de títulos | Hecha (`1832ebd`; tabular aplicado, fuente del sistema) |
| VT-65 | Marquesina solo cuando el título no cabe | Hecha (`c4b16eb`) |
| VT-66 | Bento Grid en Mi música | Hecha (`e0aae9e`) |
| VT-67 | Ilustraciones propias de estados vacíos | Hecha (`b6797ca`) |
| VT-68 | Háptica calibrada con ajuste | Hecha (`02d5854`) |
| VT-69 | 5 paletas curadas añadidas a los 45 temas | Hecha (`53e8bb8`) |
| VT-70 | Modo Focus/Zen | Hecha (`bacb5e9`) |

## Bloque B — Audio (mejoras 16-26)

| ID | Mejora | Estado |
|---|---|---|
| VT-71 | Cola con arrastrar y menú "Reproducir a continuación" | Hecha (ya existía: DragHandle + onItemMove + SelectionFooterBar) |
| VT-72 | Crossfade 0-12 s configurable | Hecha (`be0da8e`; fundido por volumen, Media3 no tiene crossfade nativo) |
| VT-73 | Velocidad y tono separados | Hecha (`72372b3`) |
| VT-74 | Bookmarks con nombre por pista | Hecha (`034c9b6`) |
| VT-75 | Bucle A-B desde el menú de tres puntos | Hecha (`9bfb618`) |
| VT-76 | Ecualizador 5 bandas con presets | Hecha (`fe7eedd`) |
| VT-77 | ReplayGain opcional | Hecha (ya existía: LoudnessEnhancer + normalización en Ajustes) |
| VT-78 | Sleep timer con fade-out | Hecha (`7ed5ce3`) |
| VT-79 | Letras online palabra por palabra con guardado local | Hecha (`d890a9b`) |
| VT-80 | Modo solo audio en vídeos de YouTube | Hecha (`941aeb6`) |
| VT-81 | Salto automático de silencios en archivos locales | Hecha (ya existía: skipSilence en Ajustes, audio y vídeo) |

## Bloque C — Biblioteca (mejoras 27-35)

| ID | Mejora | Estado |
|---|---|---|
| VT-82 | Limpiador de nombres al mostrar | Hecha (`75702a9`) |
| VT-83 | Editor ID3 completo con confirmación | Nueva |
| VT-84 | Selector de fuente en la búsqueda | Nueva |
| VT-85 | Sección de notas de voz activable | Nueva |
| VT-86 | Detector de duplicados con revisión previa | Nueva |
| VT-87 | 4 smart playlists | Nueva |
| VT-88 | Carpetas incluidas/excluidas | Nueva |
| VT-89 | 3 densidades de lista recordadas | Nueva |
| VT-90 | Acciones por deslizamiento configurables | Nueva |

## Bloque D — ADN y gamificación (mejoras 36-44)

| ID | Mejora | Estado |
|---|---|---|
| VT-91 | Historias Wrapped animadas con compartir y presentación automática | Nueva |
| VT-92 | Evolución semanal del ADN con gráfica | Nueva |
| VT-93 | Mapa de calor de escucha | Nueva |
| VT-94 | Joyas olvidadas con cola | Nueva |
| VT-95 | Rachas, logros y sistema de 100 niveles con recompensas | Nueva |
| VT-96 | Desglose de fuentes con gráfica | Nueva |
| VT-97 | Mezcla sorpresa | Nueva |
| VT-98 | Mood pills que filtran la cola | Nueva |
| VT-99 | Descubrimiento local → YouTube | Nueva |

## Bloque E — Sistema (mejoras 45-52)

| ID | Mejora | Estado |
|---|---|---|
| VT-100 | 2 widgets de Android | Nueva |
| VT-101 | Notificación y lockscreen completos | Nueva |
| VT-102 | Backup JSON exportar/importar | Nueva |
| VT-103 | Importar y exportar M3U | Nueva |
| VT-104 | Teclado, auriculares y mandos de juego | Nueva |
| VT-105 | Límite de caché configurable | Nueva |
| VT-106 | Historial por calendario | Nueva |
| VT-107 | Modo fiesta con cola abierta | Nueva |

## Bloque F — Peticiones directas de Hernán (fuera del reporte de 52)

| ID | Mejora | Estado |
|---|---|---|
| VT-108 | Botón cíclico único: aleatorio → repetir todo → repetir una → off, en todos los reproductores | Hecha (`af94f9b`) |
| VT-109 | Inicio del Reproductor: música primero y carril de vídeos arriba | Hecha (`61efc5c`) |
| VT-110 | Pantalla de vídeo tipo YouTube (watch page) para YouTube y YouTube Music | Hecha (`24d8317`) |
| VT-111 | Motor de gustos (`TasteEngine`): artistas, géneros y mezclas según lo escuchado | Hecha (`6127de5`) |
| VT-112 | Barra de progreso unificada en audio, YT Music y vídeo | Hecha (`021ab2d`) |
| VT-113 | YouTube Music: siguiente/anterior cambian de pista y al terminar pasa a la siguiente (cola + autoplay), nunca repite sola | Hecha (`9078f7d` + cola conectada de punta a punta) |

## Orden de ejecución acordado

1. **Bugs (VT-50…VT-55)** — uno por commit.
2. **Peticiones directas visuales**: VT-108, VT-109, VT-112.
3. **Base visual**: VT-56, VT-59, VT-63, VT-64, VT-66, VT-82.
4. **YouTube**: VT-53 completo, VT-52, VT-110.
5. **Audio**: VT-71…VT-81.
6. **Gamificación**: VT-95 y VT-91 primero; luego VT-92…VT-99 y VT-111.
7. **Sistema**: VT-100…VT-107.

> Los IDs de este tablero son la fuente de verdad. El plan maestro en
> `~/.commandcode/plans/vaulttube-plan-maestro.md` usa numeración anterior y
> quedó desfasado: ante cualquier duda, manda este archivo.

Cada ítem se cierra con su entrada en `CHANGELOG.md` y `docs/00-MEMORIA-EFICIENTE.md`,
commit y push a `master`. Sin compilar en esta PC.
