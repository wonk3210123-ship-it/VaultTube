# MEMORIA — VaultTube

Bitácora de sesiones. La ficha compacta es `docs/00-MEMORIA-EFICIENTE.md`.

## 2026-12-08 — keystore de firma cifrada en el repo

- **Contexto:** Hernán necesita actualizar la app instalada desde la laptop del
  trabajo y para eso hace falta la misma keystore de release.
- **Hecho:** `keystore/vaulttube-signing.tar.gz.enc` (AES-256-CBC + PBKDF2
  600 000) con `vaulttube-release.jks` y `CREDENCIALES.txt`; `keystore/README.md`
  con el descifrado y la instalación de los `VAULT_*`.
- **Decisión:** no se sube el `.jks` en claro (se respeta D-06). La contraseña del
  archivo se comparte por canal aparte y no entra al repo.
- **Pendiente:** descargar el `.enc` en la laptop del trabajo, descifrarlo y
  compilar la release firmada para comprobar que actualiza sobre la instalada.

## 2026-12-07 — 1.5.0: reporte completo aplicado (API, reproductor, YT Music, Shorts)

- **Contexto:** Hernán pidió resolver todo el reporte pendiente de una vez y subirlo.
  Se aplicaron las secciones 2, 3 y 4 tras la ronda 1 de feed y Shorts.
- **Reproductor (sección 2):** el modo se deriva de `MediaMetadata.mediaType`; en
  audio no se infla `PlayerView` y aparece portada con metadatos. Antes la superficie
  de vídeo se montaba siempre, incluso en contenido de solo audio.
- **YT Music (sección 3):** la causa del "repite la misma canción" era
  `buildQueueCandidates`, que ignoraba la ficha abierta (`channelVideos`) y armaba la
  cola con una sola pista. Ahora la lista de la ficha es la cola. La pestaña
  Suscripciones pasa a **Artistas** (solo artistas seguidos, botón Seguir).
- **Shorts (sección 4):** avance automático con un `Player.Listener` sobre
  `STATE_ENDED` y acciones flotantes laterales (`ShortsActionRail`). El pager ya
  tenía deslizar vertical.
- **Versión:** `versionCode = 7`, `versionName = "1.5.0"`.
- **Verificación:** `compileFastDebugKotlin` en verde; **75 tests, 0 fallos**;
  pendiente `assembleRelease` y publicación.
- **Decisión D-33:** en YT Music no se muestran suscripciones de vídeo; el concepto
  equivalente son artistas seguidos, y viven en `YouTubeSectionState.followedArtists`.

## 2026-12-06 (tarde) — Ronda 1: API, feed y navegación

- **Contexto:** Hernán revisó la 1.4.0 y concluyó que "prácticamente ninguna mejora
  se implementó". Se verificó y **tenía razón en parte**: las piezas existían, pero
  casi todas estaban conectadas solo a `AudioPlayerScreen` o `MusicNowPlayingScreen`;
  `VideoPlayerScreen` no recibió ninguna. Marcarlas "Hecha" fue demasiado generoso.
- **Diagnóstico reproducido contra la API real:**
  1. `browseId=FEshorts` devuelve **HTTP 400 "Request contains an invalid argument"**
     con WEB, MWEB, ANDROID e IOS. Endpoint retirado: ese era el error del usuario.
  2. `FEwhat_to_watch` responde **200 pero vacío** sin cuenta (`richItemRenderer=0`,
     sin token), así que el inicio cae al respaldo.
  3. El respaldo llamaba `searchVideosPage(null, token)` → **200 con 0 resultados**,
     sin error. Por eso el scroll infinito "no hacía nada": pedía páginas vacías.
- **Hecho:** Shorts por búsqueda con filtro (`params=EgIYAQ%3D%3D`) y semillas
  rotativas; inicio armado con búsquedas reales y **conservando el token**;
  `loadMoreHome` usa token + consulta reales, con dedupe; `InfiniteScrollEffect`
  precarga al **75 %** recorrido en vez de al último elemento menos tres;
  `InnerTubeException` con diagnóstico (400/404, 401/403/429, 5xx, red, feed vacío)
  y reintento con backoff solo para lo reintentable.
- **Verificación en vivo:** 3 semillas × 2 páginas → **176 nodos de Shorts, 138
  videoIds únicos**, todos con id y token nuevo. Inicio: 254 → 287 vídeos con token.
- **Tests:** 4 nuevos en `InnerTubeLiveTest` (Shorts con id y token, paginación sin
  repetir, consulta vacía falla con error útil, inicio paginable). **75 tests, 0 fallos**.
- **Pendiente:** secciones 2, 3 y 4 del reporte (reproductor, YT Music, Shorts).
  La sección 4 llegó corrupta dos veces y falta su texto limpio.

## 2026-12-06 — 1.4.0: revisión de lo no compilado y cierre de la cola remota

- **Contexto:** Hernán pidió revisar en GitHub todas las actualizaciones de la ronda
  que se subieron sin compilar y dar un reporte antes de compilar y publicar. La
  release `v1.3.0-52mejoras` ya existía (APK debug desde `6d8c0e5`), pero quedaba un
  commit posterior sin release.
- **Revisado:** `74471d1` (+164/−34, 4 archivos) conecta la cola remota de VT-113:
  `RemoteQueueHandoff` en memoria, `YouTubeScreen` resolviendo hasta 12 streams y
  `MainActivity` consumiendo el traspaso en `Remote`/`MusicRemote`.
- **Regresión encontrada y corregida:** al reescribir `play()` se perdió
  `StreamResult.Success.audioOnlyFallback`. Un vídeo sin stream progresivo abría la
  superficie de vídeo con solo audio; ahora vuelve a abrir el reproductor de música.
- **Decisión D-31:** la cola remota viaja por memoria (`RemoteQueueHandoff`), no por
  la ruta de navegación, porque las URLs firmadas la inflarían a decenas de KB. Se
  consume una sola vez.
- **Versión:** `versionCode = 6`, `versionName = "1.4.0"`. La `5` ya estaba usada por
  `v1.3.0` y por el APK debug de 52mejoras.
- **Documentado:** `CHANGELOG.md` con la entrada 1.4.0 (antes la ronda no estaba
  listada), ficha compacta y esta bitácora.
- **Verificación:** `:app:compileFastDebugKotlin` en verde; `:app:test` con **71
  tests, 0 fallos**; `:app:assembleRelease` en verde. APK release de 6 112 749 B,
  sha256 `FDBDC3C7…89329F`, firmado con la release key (`CN=VaultTube`),
  `versionCode 6` / `versionName 1.4.0` verificado con `aapt2` y `apksigner`.
- **Tropiezo de herramienta:** el primer intento con `--no-daemon` y salida
  canalizada quedó bloqueado 20 min en un deadlock del renderizador de consola de
  Gradle (`ThrottlingOutputEventListener`). Se resolvió redirigiendo a un archivo
  con un `.cmd` propio y `JAVA_HOME` al JDK 21 (el 25 de `JAVA_HOME` no sirve).
- **No probado en teléfono:** `adb devices` salió vacío al compilar, así que la
  validación en dispositivo queda pendiente.
- **Pendiente:** instalar en el teléfono y validar YouTube, YouTube Music, la cola
  remota y el respaldo de solo audio.

## 2026-12-05 — 1.3.0: vídeo con audio, Shorts, YT Music, perfil y ADN musical

- **Contexto:** el trabajo de la sesión anterior quedó sin commitear y **no
  compilaba** (`MusicProfileScreen.kt:177` invocaba `Dialog` dentro del `LazyColumn`).
  Se retomó, se arregló y se cerró el plan `vaulttube-1.3.0.md` (VT-33…VT-42).
- **Teléfono:** instalada la release 1.2.1 sobre la existente (misma firma,
  `firstInstallTime` intacto) y arrancó sin crashes; el onboarding mostró los 5
  pasos y las 10 mascotas. Después la pantalla se bloqueó con PIN y la depuración
  inalámbrica se cayó; **la validación de 1.3.0 queda pendiente**.
- **Release:** `v1.3.0` publicada en GitHub con `app-release.apk` (6 047 209 B,
  sha256 `abff1c63…74c757a0`), firmada con la release key; descargada del propio
  release y verificada. La instalación y prueba en el teléfono siguen pendientes
  porque la depuración inalámbrica del Xiaomi 12 quedó apagada.
- **VT-33:** `MergeUri` (base64url) + `MergeMediaSourceFactory` con
  `MergingMediaSource`; el smoke test ya acepta `Merged`.
- **VT-37:** `MuxContainer` decide MP4 (H.264+AAC) o WebM (VP8/VP9/AV1+Opus/Vorbis).
  El resolver solo ofrece calidades con audio del **mismo** contenedor.
- **Bugs cazados por revisión senior (ambos corregidos):**
  1. `outputFile` y el archivo muxeado eran la **misma ruta**: `copyTo` sobre sí
     mismo lanzaba `FileNotFoundException` y **todo** muxeado con audio fallaba.
     Ahora se muxea a `muxed.<ext>` y se renombra; se publica el MIME real.
  2. `items(videos, key = { it.videoId })` con varios álbumes (`videoId = ""`)
     producía «Key was already used»; ahora usa `stableKey`.
  También: silenciar Shorts dejaba muda toda la app, y las estadísticas guardaban
  URIs `vaulttube-merge://`/`https` que rompían el reparto local/YouTube.
- **VT-35:** `state.shorts` + `shortsContinuation` con `continuation` real y
  acciones (guardar, compartir, descargar, suscribirse, silenciar, play/pausa al tocar).
- **VT-38:** `browseArtist`, `browseAlbum`, `browsePlaylist` y `browseMix` sobre
  `WEB_REMIX`; artista y álbum abren su página real y hay botón **Mezcla**.
- **VT-41/42:** `MusicInsights` (puro) calcula rasgos del ADN y la línea de tiempo
  mensual; `MusicProfileScreen` dibuja ambas tarjetas.
- **Verificación:** `compileFastDebugKotlin` en verde; `:app:test` con **61 tests**
  en verde (nuevas suites `MergeUriTest`, `MuxContainerTest`, `MusicInsightsTest`,
  `MusicInsightsEdgeTest`). `MusicInsightsEdgeTest` reproduce el bug de «Noctámbulo»
  contando días y el de un `day` corrupto.
- **Pendiente:** validar en teléfono (vídeo con imagen y sonido, música sin negro,
  Shorts, artista/álbum, descarga 1080p, onboarding, ADN), elegir el `Activity` de
  lanzamiento (`MainActivityRed` hoy) y publicar la release 1.3.0.

## 2026-12-04 — 1.2.1: YouTube funcional, mini-player y búsqueda

- **Contexto:** la 1.2.0 seguía mostrando "No se pudo cargar el inicio". Hernán pidió
  arreglarlo, pegar el mini-player a la barra, dejar lupa/filtros como iconos, quitar
  Shorts de YouTube Music y mostrar álbumes/artistas.
- **Diagnóstico verificado:** `FEwhat_to_watch` devuelve `richGridRenderer` vacío para
  sesiones sin cuenta; la búsqueda sí devuelve 18–21 vídeos. YouTube Music sí trae
  carruseles y elementos de álbum/artista.
- **Hecho:** parser para `lockupViewModel`, `richGridRenderer`, `richSectionRenderer`
  y `musicTwoRowItemRenderer`; inicio por búsquedas temáticas (Tendencias, Shorts,
  Para ti) con caché local; audio de respaldo cuando no hay stream progresivo;
  mini-player pegado con gesto de ocultar y pestaña; barra solo con iconos; pantalla
  de búsqueda con historial y resultados en vivo; filtro en hoja; YouTube Music sin
  Shorts y con Explorar (álbumes, artistas, listas/mezclas).
- **Verificación:** `compileFastDebugKotlin`, `assembleRelease` y toda la suite de
  tests en verde, incluidos `InnerTubeParserTest`, `InnerTubeLiveTest` (red real) y
  `NewPipeSmokeTest`.
- **Regla nueva:** no se publica release si YouTube o YouTube Music no funcionan.

## 2026-12-04 — 1.2.0: reproductor, YouTube completo y Mi música

- **Contexto:** Hernán pidió quitar Ajustes de la barra, modernizar el reproductor,
  hacer YouTube nativo con campanita, búsqueda expandible, recomendados, likes,
  dislike, comentarios, suscripciones, guardados, Shorts y segundo plano, además de
  YouTube Music personalizado y una sección "Mi música" con historias.
- **Decisiones:** `D-20` sin anuncios ni login (todo local), `D-21` URI estable de
  YouTube, `D-22` Shorts en cuadrícula y artistas de YT Music para 1.2.1, `D-23`
  barra de 4 pestañas.
- **Hecho:** barra de 4 secciones con engranaje superior; reproductor con fondo de
  carátula, filas compactas con marquesina, carátula con sombra y progreso redondeado;
  corrección del vídeo mudo (`videoOnlyStreams` eliminado); inicio de YouTube por
  estantes, campanita con RSS, lupa expandible, chips, suscripciones/guardados
  locales, ficha de vídeo con likes/dislike/comentarios; historial estable;
  estantes de YT Music con "Porque escuchaste…"; sección **Mi música** con perfil e
  historias semanales/mensuales/anuales; Room v14.
- **Verificación:** `:app:compileFastDebugKotlin` en verde. Falta prueba en teléfono.
- **Pendiente:** páginas de artista/álbum de YT Music, pager vertical de Shorts,
  letras LRC, validación real y release 1.2.0.

## 2026-12-03 — VT-12: descargas en la biblioteca

- **Contexto:** Hernán pidió que el reproductor encuentre la música y los vídeos
  internos del teléfono, que las descargas vayan a Música y que exista una sección
  propia; además, inicios reales de YouTube/YouTube Music, reportes tipo Spotify,
  estética neón y validación en teléfono.
- **Decisión:** se trabaja una ronda por vez. Primera ronda: VT-12 (descargas).
  `D-12`: audio a `Música/VaultTube`, vídeo a `Películas/VaultTube`; carátula en
  Room (`downloaded_media`), no incrustada en el archivo.
- **Hecho:** descargador reescrito con metadata y destino público, limpieza de
  filas pendientes, permiso de escritura para Android 8–9, tabla Room v12,
  carátulas en las tarjetas de la biblioteca y pantalla **Descargas**.
- **Verificación:** build `compileFastDebugKotlin`/`assembleFastDebug`/`assembleRelease`
  en verde; APK instalado en el teléfono. Búsqueda y descarga iniciadas; ADB se
  desconectó a mitad de la descarga, así que la comprobación final queda pendiente.
- **Pendiente:** reconectar el teléfono y verificar la aparición en la biblioteca;
  VT-17 (descarga en primer plano); VT-13, VT-14, VT-15 y VT-16.
