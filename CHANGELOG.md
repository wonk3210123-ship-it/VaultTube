# Changelog — SpotyRip

Formato [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y SemVer.

## [2.0.1] — 2026-12-24

### Añadido

- **Kit de componentes SpotyRip** (`ui/theme/spotirip/SpotyRipKit.kt`): título de pantalla,
  cabecera de sección, chip, tarjeta/cuadrícula, fila de lista, dock y barra de navegación,
  usados en Inicio, Biblioteca, Ajustes, YouTube / YT Music, reproductores y mini reproductores.

### Corregido

- Cabecera de YouTube / YT Music en una línea legible (sin partir el «·» ni elidir el nombre).
- Placeholder «Buscar…» completo en las pestañas de Biblioteca.
- Títulos de vídeo sin partir a mitad de palabra en el reproductor y la cuadrícula.
- Letras con fondo oscuro legible; piel Editorial con overlay de metadatos contrastado.
- Fila de artista sin separador huérfano; contador de Audios/Vídeos coherente con la lista.
- Colores duros heredados y hex a mano pasados a tokens SpotyRip; las 3 pieles
  (Glass, Editorial, Swiss) usan la paleta SpotyRip y la muestra del selector coincide.

### Versión

- `versionCode 13` · `versionName 2.0.1`.

## [2.0.0] — 2026-12-21

### Cambiado

- **Nueva identidad SpotyRip:** paleta Bordo `#6C151E`, Green `#0F3D3A` y Cream `#F5DABF`
  (tinta `#071A18` como fondo), tipografía **Figtree** (SIL OFL) en toda la app, logo propio
  de vinilo con corte «rip» y play, y nombre **SpotyRip** en los 8 idiomas, textos visibles y
  formato de versión.
- **Tema oscuro por defecto**; Material You y el color de portada quedan apagados de fábrica y
  se pueden reactivar desde Ajustes › Apariencia.
- **Rediseño visual completo:** barra inferior y mini reproductor tipo píldora, pestañas y
  chips en crema/bordo, cabeceras de Biblioteca, YouTube y YT Music con marca SpotyRip,
  reproductores (audio, vídeo, letras, pieles y pantalla de bloqueo), Mi música, Ajustes,
  galería de temas y diálogos con la nueva paleta.
- **Iconos:** `ic_launcher_foreground`, `ic_vault_symbol`, fondo adaptativo por defecto y los
  10 iconos raster `ic_launcher*.webp` regenerados con el logo SpotyRip.
- **Versión:** `versionCode 12` · `versionName 2.0.0`.

## [Sin publicar]

### Añadido

- **Screenshot testing (Compose):** test suites de AGP 9.5.1 con engine `0.0.1-alpha16`
  (`screenshotTests.create("screenshotTest")`, variante `debug`) en `app/build.gradle.kts`;
  flags `android.experimental.enableScreenshotTest` y `android.experimental.testSuiteSupport`
  en `gradle.properties`; `unitTests.isIncludeAndroidResources = true` y unit tests habilitados
  para todas las variantes vía `androidComponents`. Prueba en
  `app/src/screenshotTest/kotlin/com/mohamedaminelouati/oplayer/ui/preview/ScreenshotPreviews.kt`;
  referencia generada en `app/src/screenshotTestDefaultDebug/reference/`. Tareas:
  `gradlew :app:updateDebugScreenshotTestDefaultTestSuite` y
  `gradlew :app:testDebugScreenshotTestDefaultTestSuite` (en verde el 2026-12-19).

## [1.8.0] — 2026-12-12

### Añadido

- **Reproductor de vídeo:** fila de herramientas con −10 s, +10 s, velocidad, pantalla completa y
  refuerzo de audio; botón Cast (selector del sistema); botón de YouTube también en vertical.
- **Ventana flotante de vídeo** arrastrable en la pantalla principal, con play/pausa, expandir y
  cerrar.
- **Shorts:** cabecera limpia, barra de progreso con tiempos y actualización del feed.
- **YouTube:** avatar de perfil con menú, chips de filtro, canal · vistas y scroll infinito
  acumulado con aviso de fin.
- **Mi Música:** filtro «Día».
- **Notificación:** carátula del álbum en audio local y permiso `POST_NOTIFICATIONS` en Android 13+.

### Corregido

- El audio se pausaba al cambiar de Vídeo a Audio en el reproductor.
- Las vistas no aparecían en las tarjetas de YouTube.

## [1.7.0] — 2026-12-12

### Añadido

- **Biblioteca:** archivos ocultos con restauración, papelera con borrado lógico y listas
  privadas; avatar del perfil en la cabecera; botón «Nueva lista»; leyenda de pistas en las
  tarjetas de listas.
- **Reproductor:** menú Más con cola, temporizador y compartir; chip de velocidad; «A continuación»;
  deslizar carátula; doble toque favorito; vinilo giratorio; overlay de volumen con EQ; edición
  de metadatos con sobrescritura local; fundido de volumen al play/pausa; ahorro de energía.
- **Búsqueda:** por voz, accesos rápidos, sugerencias del historial y filtros por tipo.
- **Onboarding:** 9 pasos con tema, carátula, controles y barra; `ThemePreviewCard`.
- **YT Music:** canciones en tarjetas cuadradas y descarte de vídeos sueltos.

### Corregido

- Pager de sección y de biblioteca que podían quedarse a medio camino.
- Canciones de YT Music pintadas como vídeo 16:9.
- Preferencia de vista de Audios: abre en lista y respeta el toggle.
- Botones duplicados en Shorts; vídeos en la pestaña Audios.

### Notas

- Release **sin validar en el teléfono** (ERR-20 abierto: YT Music no abre el reproductor al
  tocar una canción). No promover a estable hasta probarla.

## [No publicado]

### Añadido — pieles del reproductor (SOL-2026-12-12-020)

- **Motor de pieles `PlayerSkin`**: Glass Spatial, Editorial Capsule y Swiss Grid comparten el
  mismo estado de reproducción y las mismas acciones; se guarda en `player_skin`.
- **Selector con vista previa** en el onboarding (paso 7 de 10) y en Ajustes › Reproducción.
- **Píldora Audio | Vídeo** en la cabecera del reproductor: cambia el contenedor central entre
  carátula y superficie 16:9 sin salir de la pantalla.
- **Metadatos completos**: título, subtítulo artista/álbum e insignia de formato; favorito y
  añadir a la cola sobre la carátula.
- **Biblioteca solo música**: `IS_MUSIC` + exclusión de WhatsApp, Telegram, Messenger y
  grabadoras de voz.

### Cambiado

- La cola de reproducción aparece una sola vez, en el dock inferior; se quitó el acceso
  duplicado de la cabecera.

### Corregido

- Gestos: el swipe de sección se cierra en Shorts y ya no captura arrastres verticales.
- Shorts: se pausa el clip anterior, se respeta el fallback de solo audio, hay reintento en vez
  de spinner infinito y la caché no desaloja el clip en reproducción.
- Vídeos en la pestaña Audio: filtro en la consulta y cruce con la tabla de vídeos.


### Corregido — reproductor colgado y crash de hilo

- **Spinner infinito en «Reproduciendo ahora»**: si se entraba al reproductor sin
  haber pulsado play, `PlaybackService` nunca arrancaba y el `MediaController`
  quedaba `null` para siempre. Ahora `PlaybackConnection.ensureController()` se
  invoca al montar la pantalla, y si tras 8 s sigue sin controller se muestra un
  estado de error con «Reintentar» y «Volver» en lugar de un `CircularProgressIndicator`
  sin salida.
- **`IllegalStateException: MediaController method is called from a wrong thread`**:
  `recordItemStarted` leía `_mediaController.value?.currentMediaItem` dentro de
  `Dispatchers.IO`. Media3 exige el hilo principal. La carátula se captura ahora
  antes de saltar a IO.

### Infraestructura — keystore de firma cifrada en el repo

- `keystore/vaulttube-signing.tar.gz.enc`: copia cifrada (AES-256-CBC, PBKDF2
  600 000) de `vaulttube-release.jks` y sus credenciales, para poder compilar
  releases firmadas en otra PC.
- La contraseña del archivo no vive en el repo; se comparte por canal aparte.
- `keystore/README.md` con el descifrado y los cuatro `VAULT_*` de
  `~/.gradle/gradle.properties`.

## [1.6.0] - 2026-12-07

`versionCode = 8`. Cierra la navegación por gestos y estrena las barras de
progreso con efecto.

### Nuevo — barras de progreso con efecto (fase 12)

Cinco estilos dibujados a mano sobre lienzo (`ui/common/SeekBarEffects.kt`):

- **Agua**: onda doble en la superficie y burbujas que suben.
- **Fuego**: lenguas que oscilan, degradado amarillo→rojo.
- **Electricidad**: rayo que recorre la parte activa con destello cian.
- **Gases**: nubes translúcidas que se desplazan.
- **Humo**: hebras onduladas que se disipan.

Detalles de rendimiento: el número de elementos es fijo (8 burbujas, 18 lenguas,
14 tramos), el reloj usa `withFrameNanos` con tope de 50 ms por fotograma y los
efectos **se congelan en pausa** (VT-425). Con "reducir movimiento" del sistema
también quedan quietos.

**Selector** en Ajustes › Reproducción › Estilo de la barra de progreso, con
vista previa animada de la opción elegida (VT-426).

### Navegación por gestos (fase 2, cerrada)

- `SectionPager` sustituye el `when (section)`: swipe horizontal entre
  Reproductor, YouTube, YT Music y Mi música.
- La barra inferior y el pager quedan sincronizados en los dos sentidos; el
  long-press abre el selector de secciones.
- `SaveableStateHolder` conserva el scroll de cada sección al volver.
- Ajustes se abre a pantalla completa y **vuelve a la sección de origen**.
- `SectionScrollGate` conectada: la biblioteca cede el gesto con carpeta,
  playlist, historial, búsqueda o selección; YouTube/YT Music con la búsqueda
  abierta; Mi música con historias o editor de perfil.

### Accesibilidad (fase 14, inicio)

- **VT-435 · reducir movimiento**: nuevo `ui/common/ReduceMotion.kt`.
  `rememberReduceMotion()` lee `Settings.Global.ANIMATOR_DURATION_SCALE`; con la
  escala a 0 el mini reproductor entra y sale sin animación
  (`EnterTransition.None` / `ExitTransition.None`). Se expone también
  `reducedDuration()` para las animaciones que se conecten en las fases
  siguientes.
- **VT-436 · área táctil de 48 dp**: en `MusicPlayerControls` los botones de
  anterior y siguiente envuelven el icono de 36 dp en un `IconButton` de 48 dp.
  El tamaño visual no cambia; el área que se puede pulsar sí.

### Corregido — compilación rota en `origin/master` (`e19e913`)

El traspaso a la PC de casa avisó que había que compilar primero; al hacerlo,
`compileFastDebugKotlin` falló. Tres causas independientes:

- **`ThemePreferences.kt`**: faltaba el import
  `androidx.datastore.preferences.core.longPreferencesKey` usado por
  `RESTORE_QUEUE_POSITION_KEY` (VT-203).
- **`HomeScreen.kt`**: el `when (currentSortOrder)` de `sortedPlaylistItems` no
  cubría `MediaSortOrder.MOST_PLAYED` (VT-207). Al no ser exhaustivo devolvía
  `Unit` y arrastraba 31 errores en cascada (`map`, `filter`, `mediaUri`,
  `mediaType`, `size`, el argumento `sortedPlaylistItems`). Se añade la rama
  agrupada con los demás órdenes de fecha, igual que en playlists e historial.
- **`MusicPlayerControls.kt`**: `Modifier.weight` se aplicaba fuera de un
  `RowScope`. Ahora hay un `Row` externo con dos laterales `weight(1f)` y un
  `Spacer` central del ancho del play, de modo que el centro geométrico coincide
  con el botón (objetivo de VT-204).

**Verificación en esta PC (JDK 21, Gradle 9.8.2):** `:app:compileFastDebugKotlin`
en verde y `:app:test` con **75 tests, 0 fallos, 0 errores**.

### Navegación (fase 2, parcial)
- **`AppSection` con orden de pager** (VT-500): nuevo `paged`, `fromIndex` e
  `indexOf`. Sin `@Parcelize`: el proyecto no aplica el plugin `kotlin-parcelize`, así
  que para `rememberSaveable` se guarda el índice como `Int`.
- **`SectionScrollGate`** (VT-501): puerta que decide si el swipe global puede cambiar
  de sección. Regla: solo en la raíz de cada sección, para no chocar con los pagers
  internos (pestañas de la biblioteca, Shorts, historias, cover flow). El `onDispose`
  siempre devuelve el gesto.
- **`SectionBottomBar`** (VT-503): barra inferior propia de cada sección con sus cuatro
  apartados reales, y long-press que abre el selector.
- **`SectionSwitcherSheet`** (VT-504): hoja con las cuatro secciones y el aviso
  «Estás aquí».
- **`SectionPager`** (VT-500): pager de cuatro páginas con
  `beyondViewportPageCount = 0` y `userScrollEnabled` gobernado por la puerta.

> **Pendiente para cerrar la fase:** conectar `SectionPager`, `SectionBottomBar` y
> `SectionScrollGate` dentro de `MainActivity` (sustituir el `when (section)` y el
> `NavigationBar` actual). No se hizo en esta sesión porque exige reescribir más de 100
> líneas del archivo y no hay compilación disponible aquí: se hará con la PC de casa
> delante, compilando entre pasos.

### Identidad visual (fase 1)
- **Paleta base nueva** (VT-521): se sustituye el naranja `#FF5500` sobre azul
  `#38BDF8` del fork por una armonía calculada: violeta índigo `#6D5AE6`, cian
  eléctrico `#22D3EE` y magenta `#E0479E`, con superficie `#0B0B12`. Todos los pares
  texto/fondo cumplen contraste AA. Los alias antiguos (`OmegaOrange`, `PrimaryDark`,
  etc.) se conservan apuntando a la paleta nueva, así que nada del fork queda roto.
- **Color de error real** (VT-402): el esquema ya no sobrescribe `error` con el color
  de acento. Los errores se leen como errores.
- **Logo nuevo «Vault»** (VT-520): una bóveda que también es disco de vinilo, en
  vector. Surcos con dos arcos de media vuelta (la forma robusta), corte en V y punto
  central. Cabe en el círculo seguro de 66 dp para que ningún mask lo recorte.
- **Fondo del icono** con el degradado de la identidad, en lugar de cielo→naranja.
- **`ic_vault_symbol.xml`** reutilizable para cabeceras, splash y estados vacíos.

### Reproducción en segundo plano
- **La reproducción ya no se corta al sacar la app de recientes**: `onTaskRemoved`
  solo detenía el servicio cuando no había reproducción; ahora, con música o vídeo
  sonando, guarda el estado y mantiene el servicio vivo (VT-200).
- **Wake lock del reproductor**: `setWakeMode(WAKE_MODE_NETWORK)` para que la CPU no
  duerma con la pantalla apagada y el buffering no se detenga (VT-201).
- **Wi-Fi lock**: cubierto por `WAKE_MODE_NETWORK`, que retiene WakeLock y WifiLock
  mientras el player está en READY o BUFFERING (VT-202, verificado en la documentación
  de Media3 1.11).
- **Servicio recuperable**: `onStartCommand` devuelve `START_STICKY` (VT-200).
- **Foco de audio configurable** (VT-208): ajuste para decidir si VaultTube pausa cuando
  otra app toma el audio o sigue sonando junto a ella.
- **Reproducción sin pausas** (VT-208): `setPauseAtEndOfMediaItems` sigue la preferencia
  de gapless, activada por defecto.
- **La cola se restaura al reabrir** (VT-203): al destruirse el servicio se guarda la
  cola completa con índice, posición, título, artista y carátula; al arrancar se
  reconstruye sin iniciar reproducción. La escritura es bloqueante a propósito, porque
  un lanzamiento asíncrono moriría con el cierre del ámbito de corrutinas.
- **Orden "más reproducido"** (VT-207): nueva opción de orden que usa las veces
  reproducidas de `play_stats`. A-Z y duración ya existían; se verificó y no se
  duplicaron.
- **Las historias ya pueden mostrar carátulas reales** (VT-206): `play_stats` guarda
  `artworkUri` y `albumId`, con migración Room 16→17 no destructiva (columnas
  anulables). Al registrar una reproducción se resuelve la carátula del álbum si es
  audio local, o la del item si es vídeo o remoto. Las páginas de artista y canción
  pintan la imagen y caen a la inicial o al icono cuando no hay.
- **El botón de reproducir queda centrado de verdad** (VT-204): nuevo componente
  `MusicPlayerControls` compartido por el reproductor local y el de YouTube Music.
  Antes la fila usaba `SpaceEvenly` con cuatro o cinco elementos y el play aparecía
  unos 100 px a la derecha en el Xiaomi 12. Ahora va anclado en un `Box` al centro
  geométrico, con laterales de igual peso, y el reproductor de YouTube Music respeta
  el inset de la barra de navegación.
- **Estilo de barra de progreso tipado** (VT-205): nuevo enum `SeekBarStyle` con
  claves estables (`line`, `dots`, `wave`, `water`, `fire`, `electric`, `gas`,
  `smoke`). `UnifiedSeekBar` acepta el enum además del texto, y `AudioViewModel`
  expone `seekBarStyle` y `setSeekBarStyle`, que antes no tenía quién los llamara.
  Los cinco efectos animados quedan declarados y se implementan en la fase 9.
- **Tokens tipográficos expresivos** (VT-211): `DisplayType` con `heroNumber`,
  `posterTitle`, `chapterTag` y `creditsLine`, más `formatCompactCount` para mostrar
  "1,2 mil" en vez de "1234". Se usarán en las historias de Mi música.
- **Guía de batería y segundo plano** (VT-209): sección nueva en Ajustes con los pasos
  por marca (Xiaomi, Samsung, Huawei, OPPO, Vivo y Android puro) para que el sistema no
  mate el servicio, más un botón que abre los ajustes de optimización de batería.
- **Componentes de YouTube preparados para dividirse** (VT-210, parcial): las 22
  funciones de presentación de `YouTubeScreen` pasan de `private` a `internal`, así que
  ya se pueden mover a archivos propios sin romper referencias. La pantalla principal
  sigue en su archivo y no hubo cambio de comportamiento. El traslado físico de cada
  bloque se hará en la fase 8, compilando entre cada extracción.
- Permisos nuevos en el manifiesto: `WAKE_LOCK` y `ACCESS_WIFI_STATE`.

## [1.5.0] - 2026-12-06

Corrige el reporte de Hernán sobre la 1.4.0. La causa de fondo es que varias
mejoras se habían conectado solo a un reproductor y nunca a la pantalla donde se
usan. `versionCode = 7`.

### Corregido — API, feed y navegación
- **El error 400 de Shorts**: `browseId=FEshorts` está retirado y devuelve HTTP
  400 "invalid argument" con WEB, MWEB, ANDROID e IOS. Ahora se usa la búsqueda
  con filtro de Shorts, verificada con 29 y 25 resultados por página.
- **Scroll infinito del inicio**: el respaldo pedía `query=null` y YouTube
  contestaba 200 con cero resultados. Ahora usa la consulta y el token reales, y
  se conserva el token en lugar de borrarlo.
- **Precarga invisible**: `InfiniteScrollEffect` dispara al 75 % recorrido en vez
  de al último elemento menos tres.
- **Errores con diagnóstico**: `InnerTubeException` distingue petición inválida,
  límite temporal, fallo de servidor, red y feed vacío, y solo reintenta lo que
  tiene sentido reintentar.

### Corregido — Reproductor
- **Videos en el modo audio**: el modo se deriva ahora de
  `MediaMetadata.mediaType`. En audio no se infla `PlayerView`; se muestra
  carátula, título y artista.

### Corregido — YouTube Music
- **Repetía siempre la misma canción**: al pulsar una pista de una ficha
  (artista, álbum, lista) la cola se armaba con una sola pista. Ahora la lista de
  la ficha es la cola, así que siguiente/anterior y el paso automático funcionan.
- **Suscripciones de vídeo en la sección de música**: la pestaña pasa a
  **Artistas**, con solo artistas seguidos y botón **Seguir** en su ficha. Ya no
  se mezclan canales de vídeo con música.

### Corregido — Shorts
- **Avance automático**: al terminar un clip pasa al siguiente sin deslizar.
- **Acciones flotantes laterales** estilo Shorts/TikTok: seguir, guardar,
  compartir, descargar y silenciar, a la derecha y sobre el vídeo.

## [1.4.0] - 2026-12-06

Primera versión que agrupa la ronda de las 52 mejoras (`VT-50…VT-82` y
`VT-108…VT-113`) en un release estable. `versionCode = 6`.

### Añadido
- **Cola remota real (VT-113)**: al pulsar un vídeo se resuelven hasta 12 pistas
  del mismo listado y se entregan al reproductor por `RemoteQueueHandoff`, así
  que anterior/siguiente y el paso automático funcionan en YouTube y YouTube Music.
- **Motor de gustos (VT-111)**: `TasteEngine` con decaimiento por recencia para
  armar mezclas con artistas y géneros escuchados.
- **Ficha de vídeo tipo watch page (VT-110)** para YouTube y YouTube Music.
- **Cola de descargas persistente (VT-54)** con progreso real y pantalla dividida
  Música/Vídeos; selector de calidad en hoja desplazable (VT-53); aviso accionable
  y vuelo de miniatura al enviar a descargas (VT-55).
- **Reproductor**: barra de progreso unificada y con estilos elegibles (VT-63,
  VT-112), onda real de archivos locales con salto al tocar (VT-62), carrusel 3D
  de carátulas opcional (VT-61), transición de portada compartida (VT-60), modo
  Focus (VT-70), bucle A-B (VT-75), marcadores con nombre por pista (VT-74),
  control de tono separado de la velocidad (VT-73) y botón cíclico único de
  aleatorio/repetir (VT-108).
- **Audio**: ecualizador de 5 bandas con presets de VaultTube (VT-76), sleep
  timer con bajada progresiva (VT-78), fundido configurable entre canciones
  (VT-72) y letras sincronizadas con caché local (VT-79).
- **Interfaz**: color dinámico por carátula (VT-56), fondo mesh reactivo al ritmo
  (VT-57), modo OLED en AMOLED (VT-58), vidrio esmerilado en el mini-player
  (VT-59), cinco paletas curadas (VT-69), Bento Grid en Mi música (VT-66),
  ilustraciones propias de estados vacíos (VT-67), háptica centralizada (VT-68),
  marquesina condicional (VT-65) y números tabulares (VT-64).
- **Inicio del Reproductor** con música primero y carril de vídeos (VT-109);
  modo solo audio en vídeos de YouTube (VT-80); limpiador de nombres al mostrar
  (VT-82).

### Corregido
- **Vídeo sin stream progresivo**: se recupera el respaldo de solo audio, que
  abría el reproductor de música en vez de una superficie de vídeo vacía. La
  regresión se introdujo al conectar la cola remota.
- **Falso "sin espacio" al descargar (VT-50)**: se mide el volumen de destino
  real con `StatFs`.
- **Shorts (VT-51)**: parser con `reelItemRenderer` y `shortsLockupViewModel` y
  feed real con paginación y reintento.
- **Scroll infinito (VT-52)**: token real y sin bucle del `LaunchedEffect`.

## [1.3.0] - compilación en casa 2026-12-06

### Corregido
- **La ronda de las 52 mejoras no compilaba**: 31 errores de Kotlin en 9 archivos,
  porque se escribió sin compilar. Todos corregidos; `compileFastDebugKotlin`,
  `:app:test` (71 tests) y `assembleFastDebug` quedan en verde.
- `NewPipeResolver`: `VideoStream` no expone `averageBitrate` (solo `AudioStream`);
  se usa `bitrate` para estimar el tamaño.
- `YouTubeDownloader`: `downloadBoth` y `downloadSingle` llamaban al DAO `suspend`
  desde funciones normales; ahora son `suspend`.
- `InfiniteScroll`: faltaba el import de `getValue` para el delegado de
  `rememberUpdatedState`.
- `UnifiedSeekBar` y `HomeTabPager`: faltaban los imports de `Alignment` y `clip`.
- `AudioPlayerScreen`: `context` se usaba antes de declararse.
- `MusicNowPlayingScreen`: la lambda de `onClick` devolvía `Unit?` y `animateFloat`
  no era una referencia válida.
- `VideoViewModel`: faltaba `setRepeatMode`; ahora delega en `PlaybackConnection`.
- `YouTubeScreen`: `profile` estaba declarado dos veces en el mismo ámbito.
- `MetadataCleaner`: "WhatsApp Audio <fecha> at <hora>" devolvía "at" como título;
  ahora se reconoce el patrón completo y cae al título por defecto.

## [1.3.0] - 2026-12-05

### Añadido
- **Vídeo de YouTube con imagen y sonido**: cuando no hay stream progresivo se
  descargan por separado la pista de vídeo y la de audio y se unen en el
  reproductor (`MergingMediaSource`) mediante el URI `vaulttube-merge://`.
- **Reproductor de música (`MusicNowPlaying`)**: carátula, título, artista, álbum y
  controles para YouTube Music, sin superficie de vídeo.
- **Shorts vertical infinito**: pager a pantalla completa con me gusta, guardar,
  compartir, descargar, suscribirse y silenciar; carga continua con `continuation`.
- **YouTube Music completo**: `browseArtist`, `browseAlbum`, `browsePlaylist` y
  `browseMix`; la página de artista muestra top canciones, álbumes, singles y
  relacionados, y hay botón **Mezcla** en las colecciones.
- **Perfil y onboarding**: 5 pasos (nombre, mascota/foto, géneros, artistas,
  intereses) con 10 mascotas vectoriales y edición desde Mi música.
- **Mi música — ADN musical**: rasgos (Explorador/Curioso/Fiel, Fan declarado,
  De biblioteca/streaming, Noctámbulo) y **línea de tiempo** mensual.
- **Ficha de vídeo**: muestra la duración además de likes, dislikes y vistas.

### Corregido
- **Descargas 1080p/4K**: el muxeado ya no exige H.264/AAC; acepta VP9/AV1 con
  Opus/Vorbis y produce **WebM** cuando corresponde, y publica el MIME real.
  Antes el archivo temporal de salida se copiaba sobre sí mismo y todo muxeado con
  audio fallaba.
- **Calidades no unibles**: solo se ofrecen las que tienen audio del mismo
  contenedor, así no se descargan dos pistas para fallar al final.
- **Estadísticas contaminadas**: los URIs `vaulttube-merge://` y las URLs firmadas
  ya no se guardan como historial ni estadísticas.
- **Crash al abrir un artista** con varios álbumes: claves únicas en la lista.
- **Silenciar en Shorts** dejaba muda el resto de la app; ahora se restaura.
- **Slider de música**: ya no «rebota» al arrastrar ni se pelea con el refresco.
- **Mi música**: minutos y reparto local/YouTube cuadran con el total, y un día
  corrupto en la base no tumba la pantalla.
- **Filtro de secciones** de vuelta en la barra de YouTube/YouTube Music.

### Cambiado
- Versión `1.3.0` (`versionCode = 5`).
- Código muerto eliminado (`ShortsGrid`, `Screen.Home`, `browseMusicHome`).

### Pruebas
- Nuevas suites `MergeUriTest`, `MuxContainerTest`, `MusicInsightsTest` y
  `MusicInsightsEdgeTest`; `NewPipeSmokeTest` acepta `Merged`.

## [1.2.1] - 2026-12-04

### Corregido
- **YouTube ya no se queda negro**: el inicio oficial devuelve `richGridRenderer`
  vacío para sesiones sin cuenta, así que ahora se usa una cadena de respaldo con
  búsquedas temáticas (tendencias, Shorts y "Para ti" según el historial) y una
  caché local de la última carga válida.
- **Parser de YouTube ampliado**: entiende `richGridRenderer`, `richSectionRenderer`,
  `richItemRenderer`, `videoRenderer` y el nuevo `lockupViewModel`.
- **YouTube Music muestra álbumes y artistas**: se parsean los
  `musicTwoRowItemRenderer` (álbum, artista, playlist y mezcla) con su `browseId`,
  en lugar de descartarlos por no tener `videoId`.
- **Sonido garantizado**: si un vídeo no ofrece stream progresivo, se reproduce la
  mejor pista de audio en vez de quedarse mudo.

### Cambiado
- **Mini-player pegado a la barra inferior**, sin margen y con esquinas superiores
  redondeadas; se oculta deslizando hacia abajo y vuelve con una pestaña fina.
- **Barra de YouTube/YT Music solo con iconos**: descargas, campanita, lupa, filtro
  y ajustes. El filtro abre una hoja de secciones.
- **Pantalla de búsqueda dedicada** con campo enfocado, historial local y resultados
  bajo el campo (incluye búsqueda mientras se escribe).
- **YouTube Music sin Shorts**: pestañas Inicio, Explorar, Suscripciones e Historial;
  Explorar agrupa álbumes, artistas, listas y mezclas.

## [1.2.0] - 2026-12-04

### Añadido
- **Barra de 4 secciones**: Reproductor, YouTube, YT Music y **Mi música**. Ajustes
  sale de la barra y queda en el engranaje de la esquina superior de cada sección.
- **Reproductor renovado**: fondo dinámico con la carátula difuminada, carátula
  grande con sombra, barra de progreso redondeada, título con marquesina y artista,
  filas compactas de 64 dp (8–10 visibles) y mini-player deslizable con progreso.
- **YouTube nativo**: inicio por estantes (Continuar viendo, Tendencias, Para ti,
  Shorts), barra con campanita de novedades, lupa expandible y chips
  Inicio/Shorts/Suscripciones/Historial. Esqueletos, reintento y estado de error.
- **Suscripciones y guardados locales**: suscribirse a un canal y guardar vídeos sin
  cuenta de Google; la campanita usa el feed RSS público de los canales.
- **Ficha de vídeo**: likes y dislikes (Return YouTube Dislike), vistas, compartir,
  guardar, suscribirse y comentarios de solo lectura desde InnerTube.
- **Historial de YouTube** con URI estable `vaulttube://youtube/<id>` y sección
  "Continuar viendo" que sobrevive a reinicios.
- **YouTube Music personalizado**: estantes con título y un carril "Porque
  escuchaste…" generado con el historial local.
- **Mi música** (antes Reportes): perfil con reproducciones, minutos, artistas,
  títulos, reparto local/YouTube y rankings; **historias** semanales, mensuales y
  anuales a pantalla completa con auto-avance, animaciones y degradados por artista.
- Room v14: `yt_subscriptions`, `yt_saved_videos`, `yt_channel_updates` y
  `play_stats.durationMs`.

### Corregido
- **Vídeos de YouTube sin sonido**: `NewPipeResolver` ya no cae a streams
  `videoOnly` (sin audio); si no hay formato con audio muestra un error claro.
- El historial y las estadísticas de YouTube guardaban la URL firmada que caduca;
  ahora se guarda un URI estable por `videoId`.

### Pendiente
- Validar en teléfono real: inicio de YouTube, campanita, comentarios, segundo
  plano/PiP y las historias.
- Páginas de artista y álbum de YouTube Music y Shorts con deslizamiento vertical
  completo (en 1.2.0 los Shorts aparecen en cuadrícula y se abren en el reproductor).
- Letras sincronizadas LRC y gestos avanzados del reproductor quedan para 1.2.1.

## [1.1.0] - 2026-12-03

### Añadido
- **Biblioteca sin carpetas**: las pestañas Vídeos y Audios muestran directamente
  los archivos del teléfono, ordenados y con miniatura, en lugar de tarjetas de
  carpetas.
- **Inicio de YouTube y YouTube Music**: al entrar se cargan los vídeos en
  tendencia (NewPipe) y los estantes del inicio de YouTube Music (InnerTube), con
  la búsqueda intacta. En música las carátulas son cuadradas, estilo YT Music.
- **Reportes tipo Spotify**: nueva pestaña con lo más escuchado por semana, mes y
  año, contando biblioteca local, YouTube y YouTube Music (Room `play_stats`).
- **Estilos neón**: nueva categoría "Neón" con 6 paletas y línea degradada sobre
  la barra de secciones.
- **VT-12 · Descargas en la biblioteca**: el audio se guarda en `Música/VaultTube`
  y el vídeo en `Películas/VaultTube` (MediaStore en Android 10+; carpeta pública
  con `MediaScanner` en 8–9). Al terminar aparece en las pestañas de Audio/Vídeos
  del Reproductor, sin pasos manuales.
- Metadatos en el archivo descargado: título, canal como artista y álbum
  (`YouTube` o `YouTube Music`), más `IS_MUSIC` para el audio.
- **Pantalla Descargas** (icono de carpeta en YouTube/YouTube Music) con carátula,
  tipo, canal, reproducción y borrado.
- **Carátulas de YouTube** en las listas y cuadrículas de la biblioteca cuando el
  elemento se descargó desde la app (tabla `downloaded_media`, Room v12).
- Nombres de archivo con tildes y ñ (antes se sustituían por `_`).

### Corregido
- Una descarga fallida ya no deja una fila `IS_PENDING=1` invisible en MediaStore:
  se borra al fallar.
- En Android 8–9 se declara y solicita `WRITE_EXTERNAL_STORAGE` para poder escribir
  en Música/Películas.

### Pendiente
- Validar la descarga completa en teléfono (la prueba se cortó al desconectarse
  ADB). Las descargas siguen muriendo si el sistema mata el proceso: falta un
  servicio en primer plano o WorkManager (VT-17).

## [1.0.0] - 2026-12-03

Primera release pública, firmada, para teléfono Android.

### Añadido
- **Galería de temas** con 45 paletas en 15 estilos (gamer, paisajes, rap, rock,
  jazz, reggae, reguetón, vallenato, ranchera, animales, carros, póster,
  artistas, álbum y creativo), seleccionables desde Ajustes.
- **Tema a partir de una imagen** con `androidx.palette`: extrae color vibrante
  y dominante y los aplica al tema claro y oscuro.
- **Fondo personalizado** con punto de enfoque 3×3, persistido en DataStore y
  dibujado con velo en YouTube y YouTube Music.
- **Descarga de vídeo y audio con selector de calidad** en cada resultado de
  YouTube y YouTube Music:
  - Vídeo: formatos progresivos disponibles, ordenados de mayor a menor
    resolución.
  - Audio: pistas disponibles ordenadas por bitrate.
  - Progreso en vivo y descarga en segundo plano (MediaStore en Android 10+).
- El estado de búsqueda y resultados de YouTube/YouTube Music se conserva al
  cambiar de pestaña.
- El reproductor remoto recibe título, canal y miniatura del vídeo.

### Corregido
- La navegación al reproductor remoto decodifica un payload Base64 con metadatos
  en lugar de una URL suelta.

### Notas
- Release firmada con un keystore propio; las credenciales viven fuera del
  repositorio.
- En Android 8–9 las descargas van al almacenamiento privado de la app; en
  Android 10+ a la carpeta pública Descargas.

## [1.0.0-base] - 2026-12-02

Primera base nativa de VaultTube, creada desde O Media Player.

### Añadido
- Fork de O Media Player como nuevo repositorio (`wonk3210123-ship-it/VaultTube`).
- Rebranding: `applicationId = com.vaulttube.app` y `app_name = VaultTube` en los
  8 idiomas.
- Shell de cuatro secciones con barra inferior: Reproductor, YouTube,
  YouTube Music y Ajustes.
- Sección YouTube nativa:
  - Búsqueda de vídeos con el endpoint InnerTube (`InnerTubeClient`).
  - Búsqueda de YouTube Music (`music.youtube.com/youtubei/v1/search`).
  - Resolución de streams con **NewPipe Extractor v0.27.1** (`NewPipeResolver`).
  - Reproducción con el `PlaybackService`/Media3 existente.
- Permisos `INTERNET` y `ACCESS_NETWORK_STATE` para las secciones de YouTube.
- JitPack, OkHttp, `media3-exoplayer-hls`/`dash` y core library desugaring.

### Corregido
- Crash al arrancar en Android TV: algunos frameworks lanzan `NoSuchMethodError`
  en `TaskDescription.Builder.setIcon(Icon)`. `AppIconManager` ahora captura
  `Throwable` y el arranque continúa.
- Reproducción remota: la URL firmada de YouTube se pasa en **Base64 URL-safe**
  (`Screen.Remote`) para no romper sus escapes `%3D`/`%2F`, y
  `PlaybackConnection.playRemote()` inicializa el controlador Media3 antes de
  preparar el `MediaItem`.

### Seguridad
- **Eliminada** la contraseña del keystore escrita en `app/build.gradle.kts`.
  La firma ahora se lee de `gradle.properties` o del entorno (`VAULT_*`).

### Cambiado
- `minSdk` 25 → 26 por las APIs Java que usa NewPipe Extractor.
- Distribución de Gradle desde `services.gradle.org` en lugar del mirror de Tencent.
- `rootProject.name` → `VaultTube`.

### Notas
- El README original de O Media Player se conserva en `docs/UPSTREAM-README.md`.
- Licencia GPL-3.0 con créditos a O Media Player, OmegaPlayer y NewPipe Extractor.
