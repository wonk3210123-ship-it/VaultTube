# MEMORIA — VaultTube

Bitácora de sesiones. La ficha compacta es `docs/00-MEMORIA-EFICIENTE.md`.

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
