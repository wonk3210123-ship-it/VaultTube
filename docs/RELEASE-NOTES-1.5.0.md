# VaultTube 1.5.0

Corrige el reporte completo de errores sobre la 1.4.0. APK **release firmado**,
`versionCode 7`, `versionName 1.5.0`. Instala sobre 1.4.0 sin desinstalar.

Una aclaración de fondo: en la 1.4.0 varias mejoras existían pero estaban
conectadas solo a una de las pantallas de reproducción, así que en YouTube no se
notaban. Esta versión las conecta donde se usan y arregla los fallos de origen.

## API, feed y navegación

- **Error 400 en Shorts — resuelto de raíz.** `browseId=FEshorts` está retirado:
  devuelve HTTP 400 *"Request contains an invalid argument"* con WEB, MWEB,
  ANDROID e IOS. Ahora se usa la búsqueda con filtro de Shorts, verificada con
  **29 y 25 resultados por página** y token nuevo en cada una.
- **Scroll infinito de YouTube — arreglado.** `FEwhat_to_watch` responde 200 pero
  vacío sin cuenta, y el respaldo pedía `query=null`: YouTube contestaba **200 con
  cero resultados, sin error**. Por eso el scroll "no hacía nada". Ahora el inicio
  se arma con búsquedas reales, usa la consulta y el token correctos y conserva el
  token en lugar de borrarlo.
- **Precarga invisible:** se dispara al **75 %** del recorrido en vez de al último
  elemento menos tres, con deduplicado y sin peticiones duplicadas.
- **Errores útiles:** se distingue petición inválida, límite temporal, fallo del
  servidor, red y feed vacío. Solo se reintenta lo que tiene sentido reintentar
  (429/5xx/red), con espera creciente.

## Reproductor

- **Ya no salen vídeos en modo audio.** El modo se deriva de
  `MediaMetadata.mediaType`; en audio no se monta la superficie de vídeo y se
  muestra carátula, título y artista.

## YouTube Music

- **Dejó de repetir la misma canción.** Al pulsar una pista de una ficha (artista,
  álbum, lista) la cola se armaba con una sola pista: al terminar volvía a esa. La
  lista de la ficha es ahora la cola, así que siguiente/anterior y el avance
  automático funcionan.
- **Fuera las suscripciones de vídeo.** La pestaña pasa a **Artistas**, con solo
  artistas seguidos y botón **Seguir** en la ficha del artista.

## Shorts

- **Avance automático** al terminar el clip, sin tener que deslizar.
- **Acciones flotantes laterales** estilo Shorts/TikTok (seguir, guardar,
  compartir, descargar, silenciar) sobre el vídeo y a la derecha.

## Verificación

- `:app:compileFastDebugKotlin` en verde.
- `:app:test`: **75 tests, 0 fallos**, incluidos 4 nuevos que fijan el feed de
  Shorts, su paginación y el error de consulta vacía.
- Verificación en vivo contra la API: 3 semillas × 2 páginas → **176 nodos de
  Shorts, 138 videoIds únicos**; inicio 254 → 287 vídeos con token.

## Pendiente conocido

- **Sin validar en teléfono**: no había dispositivo conectado durante la
  compilación. Falta confirmar el gesto de deslizar en Shorts, el avance
  automático y la vista de artista en el Xiaomi 12.
