# MEMORIA — VaultTube

Bitácora de sesiones. La ficha compacta es `docs/00-MEMORIA-EFICIENTE.md`.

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
