# VaultTube — Plan maestro por bloques

**Creado:** 2026-12-12 · **Origen:** SOL-2026-12-12-023 (YouTube, reproductor, Shorts, YT Music)
**Regla de cierre:** valida el agente (compila + instala + verificado en el Xiaomi 12 + evidencia
en el expediente). Hernán avisa si algo sigue igual y se reabre.
**Cadencia:** un bloque completo = una compilación release + instalación + captura.

**Regla de compilación (Hernán, 2026-12-12):** no compilar por cada corrección mínima. Los cambios
de un lote se agrupan y se hace **una sola compilación release al cerrar el lote**, avisando antes
de lanzarla. Nada de esperar diez minutos por un arreglo pequeño.

---

## Estado por bloque

**Actualizado:** 2026-12-12 23:35 · Las pruebas en el teléfono se hacen al terminar todos los
bloques (decisión de Hernán). **Últimos commits:** `152fb77` (consolidación) y `cc77be7` (limpieza).

| Bloque | Contenido | Hecho | Pendiente |
|---|---|---|---|
| A | Biblioteca (SOL-022) | A1, A2 (check), A3, A4 (instalado 18:26 + captura) | Aprobación de Hernán |
| B | Reproductor único | B1–B11 (código compilado) | B5: prueba en el teléfono |
| C | YouTube: feed | C1–C6 (release 18:03) | Prueba en el teléfono |
| D | YouTube: reproductor | D2, D6 (release 18:23) | D1 Cast; D3 suscriptores; D4 Descargar/Recortar; D5 paginación; D7–D8 |
| E | Ventana flotante de vídeo | E1–E3 (código compilado) | E4: prueba en el teléfono |
| F | Shorts | F1–F3 (código compilado) | F4: release y prueba |
| G | YouTube Music / Descubrir | — | G1–G5 |
| H | Mi Música por secciones | H5 (filtro Día) | H1–H4, H6–H9 |
| I | Descargas completas | — | I1–I10 (incluye mejora 4) |
| J | Onboarding con vista previa | — | J1–J5 |
| L | Notificación y pantalla de bloqueo | L2, L3 | L1 propia y L4 prueba |
| K | Cierres de expediente | — | K1–K2 |

**Bloque en curso:** release 1.8.0 con A–F, H5, L2 y L3. G, I, J, H1–H4/H6–H9 y L1/L4 quedan
pendientes para la siguiente sesión.

---

## Actualizaciones registradas

**Regla:** toda petición nueva de Hernán entra en esta tabla el mismo día, con su ID de solicitud y
los puntos del plan donde se trabaja. No se borra: se actualiza su estado. Así el plan maestro es
el índice de todas las actualizaciones, presentes y futuras.

| ID | Actualización | Puntos del plan | Estado |
|---|---|---|---|
| SOL-028 · Mejora 1 | Reproductor de vídeo completo: Cast, PiP, ±10 s, velocidad, Ecualizador, Subtítulos, Pantalla completa, gestos, bloqueo, recordar posición y solo audio | B6–B11, D7–D8 | Implementado en código (B); D7–D8 pendientes |
| SOL-028 · Mejora 2 | Notificación multimedia con miniatura, cinco acciones y progreso | L1–L2 | Pendiente |
| SOL-028 · Mejora 3 | Pantalla de bloqueo estilo HUD (MediaStyle + MediaSession) | L1–L2 | Pendiente |
| SOL-028 · Mejora 4 | Descargas pegando enlaces de YouTube, TikTok, Facebook e Instagram | I6–I10 | Pendiente |
| SOL-028 · Mejora 5 | Mi Música: filtros Día/Semana/Mes/Año, métricas, ADN musical | H5–H7 | Pendiente |
| SOL-028 · Mejora 6 | Historias Wrapped animadas y compartir como imagen | H8–H9 | Pendiente |
| SOL-024 | Verificación del Bloque A | A1–A4 | Hecho y aprobado |
| SOL-025 | Reproductor único | B1–B11 | B1–B11 en código; B5 prueba |
| SOL-026 | Feed de YouTube | C1–C6 | Hecho; prueba pendiente |
| SOL-027 | Reproductor de YouTube | D1–D8 | D2 y D6; resto pendiente |
| Bloques E y F | Ventana flotante y Shorts | E1–E3, F1–F3 | Implementados en código; pruebas pendientes |

---

## Estado de partida

- [x] SOL-002 — vídeos fuera de la pestaña Audio (consulta + cruce con tabla `videos`).
- [x] SOL-005 — gesto de sección solo desde bordes, cerrado en Shorts, eje horizontal dominante.
- [x] SOL-007 — Shorts: pausa del clip previo, fallback solo audio, reintento, caché protegida.
- [x] SOL-020 — motor de pieles Glass/Editorial/Swiss, selector con vista previa, Audio|Vídeo.
- [x] SOL-021 — hueco negro de biblioteca, piel en vídeo, YT Music sin vídeos ni Shorts.
- [x] SOL-022 — biblioteca rediseñada, filas planas, favorito, cola, Centro de cuentas funcional.
- [x] Regresión de biblioteca (`IS_MUSIC`) corregida; contador con peso.
- [ ] Verificar en dispositivo: contador con peso, exportación de respaldo y limpieza de caché.

---

## Bloque A — Biblioteca (cierre de SOL-022)

- [x] A1. Panel de filtros avanzados (origen / calidad / duración) aplicado en `HomeScreen`.
- [ ] A2. Estado de descarga por pista: hecho el **check** en `downloaded_media`; la flecha
      accionable necesita el `videoId` y entra con el Bloque I.
- [x] A3. Indicador de reproducción: título coral + icono de ecualizador en la fila activa.
- [x] A4. Compilación + instalación + captura del bloque. **Release 1.7.0 instalada en el
      Xiaomi 12 a las 18:26** (`lastUpdateTime` 18:26:31); captura de la biblioteca con filtros,
      metadatos y contador «4 elementos · 1.7 GB».

## Bloque B — Reproductor único (audio + vídeo)

- [x] B1. `VideoPlayerScreen` montado sobre `PlayerSkinBody`; fuera la duplicación de controles
      (la capa antigua queda solo para horizontal).
- [x] B2. Píldora Audio|Vídeo real sin navegar de pantalla (Solo audio = piel con carátula).
- [x] B3. CC, calidad, PiP, candado y ⋮ dentro de la piel; gestos conservados.
- [x] B4. Barra inferior de VaultTube visible fuera de pantalla completa.
- [ ] B5. Compilación release + prueba vertical/horizontal. **Vertical verificado en el Xiaomi 12**
      (captura con herramientas −10/+10, 1.0×, pantalla completa y refuerzo). Horizontal pendiente.
- [x] B6. Cabecera completa: título con resolución/códec, Cast, PiP y ajustes rápidos.
- [x] B7. Transporte: −10 s / +10 s y velocidad 0.5×–2.5× con corrección de tono.
- [x] B8. Herramientas: Ecualizador, Subtítulos y Pantalla completa en la fila de acciones.
- [x] B9. Gestos: brillo (izquierda), volumen (derecha) y doble toque ±10 s.
- [x] B10. Bloqueo táctil y recordar posición exacta al reabrir.
- [x] B11. Solo audio / audio boost.
      *(B6–B11 implementados en código; compilan. Prueba en el teléfono al cierre.)*

## Bloque C — YouTube: feed

- [x] C1. Cabecera alineada a la referencia (descargas, campana, buscar, filtros, ajustes, R).
- [x] C2. Subpestañas Inicio · Shorts · Suscripciones · Historial con indicador coral.
- [x] C3. Chips de filtro con scroll (Todo, Música, En vivo, Cortos, Descargados, Gaming…).
- [x] C4. Tarjetas 16:9 con duración, título 2 líneas, canal · vistas y 3 acciones rápidas.
- [x] C5. Scroll infinito: lotes acumulados, prefetch al 55 %, anti-duplicados, spinner y
      «No hay más resultados».
- [x] C6. Compilación release + captura del bloque. **Release compilada a las 18:03.**
      Prueba diferida al cierre por decisión de Hernán.

## Bloque D — YouTube: reproductor

- [ ] D1. Cabecera: atrás, título 2 líneas, canal · vistas · fecha, Cast, CC, calidad, PiP, ⋮.
      *(Hecho: atrás, título a 2 líneas, canal · vistas · fecha, CC, calidad, PiP y ⋮. **Falta
      Cast**: el proyecto no incluye Google Cast SDK.)*
- [x] D2. 16:9 con resolución, CC, play coral, anterior/siguiente, fullscreen, candado y scrubber.
- [ ] D3. Ficha con canal, suscriptores y Suscribirse. *(Hecho: ficha `YouTubeVideoSheet` accesible
      desde el botón YouTube en vertical y horizontal, con canal y Suscribirse. **Falta** el
      contador de suscriptores: no hay cliente de datos de canal.)*
- [ ] D4. Me gusta/No me gusta con contador, comentarios y píldoras Descargar · Compartir ·
      Guardar · Recortar · Solo audio. *(Hecho: like/dislike/vistas informativos, comentarios,
      Guardar y Compartir; Solo audio = píldora Audio|Vídeo. **Faltan** Descargar dentro del
      reproductor, Recortar y likes accionables.)*
- [ ] D5. Comentarios reales (`next` de InnerTube) y recomendados con scroll infinito.
      *(Hecho: comentarios reales (sin paginar) y «A continuación» desde `browseMix`. **Faltan**
      paginación de comentarios y que los recomendados sean clicables/infinitos.)*
- [x] D6. Compilación release + captura del bloque. **Release compilada a las 18:23.**
      Captura y prueba diferidas al cierre.
- [ ] D7. Cast y pista de audio en el reproductor remoto.
- [ ] D8. Transporte y gestos iguales a B (velocidad, ±10 s, bloqueo).
      *(D7–D8 vienen de la mejora 1 de SOL-2026-12-12-028.)*

## Bloque E — Ventana flotante de vídeo

- [x] E1. Mini ventana arrastrable dentro de la app con vídeo vivo, play/pausa, expandir y cerrar.
- [x] E2. PiP del sistema al salir de la app y restauración al volver (ya existente).
- [x] E3. Coordinación con el reproductor de audio (una sola fuente: `PlaybackConnection`).
- [ ] E4. Compilación release + prueba fuera de la app. *Release 1.8.0 compilada; el teléfono se
      desconectó antes de probar.*

## Bloque F — Shorts

- [x] F1. Cabecera limpia (< · Shorts · Para ti · Buscar · Cast · ⋮).
- [x] F2. Rail derecho completo y tarjeta inferior translúcida con scrubber y tiempos.
- [x] F3. Precarga N-1/N/N+1, transición spring/snap y microanimaciones (ya existente).
- [ ] F4. Compilación release + prueba del bloque. *Release 1.8.0 compilada; prueba pendiente.*

## Bloque G — YouTube Music / Descubrir

- [ ] G1. Feeds Para ti · Siguiendo · Descubrir · Tendencias + chips de género/mood/formato.
- [ ] G2. Canvas con clip vertical/horizontal y audio con visualizador; gestos del feed.
- [ ] G3. Panel lateral e inferior con píldora de audio hacia el reproductor.
- [ ] G4. Motor de descubrimiento (retención, co-ocurrencia, etiquetas, anti-repetición,
      «Más así / Menos de esto»).
- [ ] G5. Compilación + instalación + captura del bloque.

## Bloque H — Mi Música por secciones

- [ ] H1. Canciones, Vídeos y Shorts separados con historial, más vistos y canales favoritos.
- [ ] H2. Historias/recuerdos con carátulas reales y contador NN/10.
- [ ] H3. Pestaña Descargas dentro de Mi Música, dividida en Audio y Vídeo.
- [ ] H4. Compilación + instalación + captura del bloque.
- [x] H5. Filtro «Día» junto a Semana/Mes/Año, en tiempo real.
- [ ] H6. Métricas completas y filas clicables para reproducir desde Mi Música.
- [ ] H7. ADN musical: rasgos y «Top» pulidos.
- [ ] H8. Historias Wrapped: 8 segmentos, animaciones, pausa al mantener y transiciones.
- [ ] H9. Compartir historia como imagen con `FileProvider`.
      *(H5–H9 vienen de las mejoras 5 y 6 de SOL-2026-12-12-028.)*

## Bloque I — Descargas completas

- [ ] I1. Hoja previa: tipo, calidad, peso estimado y velocidad.
- [ ] I2. Cola con progreso, pausa/reanudación y reintento con red inestable.
- [ ] I3. Reanudación tras cerrar la app.
- [ ] I4. Pulido visual y accesos desde biblioteca, YouTube y Mi Música.
- [ ] I5. Compilación + instalación + captura del bloque.
- [ ] I6. Pegador de enlaces con portapapeles y chips YouTube/TikTok/Facebook/Instagram.
- [ ] I7. Motor multi-plataforma (`youtubedl-android`/yt-dlp) para resolver enlaces y calidades.
- [ ] I8. Cola real: pausa/reanudación con `Range`, reintento sin reiniciar, velocidad y progreso.
- [ ] I9. Rutas Movies/Music + `MediaScanner` y migración Room 18→19 (plataforma/origen).
- [ ] I10. Descargas dentro de Mi Música con separación Audio/Vídeo.
      *(I6–I10 vienen de la mejora 4 de SOL-2026-12-12-028.)*

## Bloque J — Onboarding con vista previa real

- [ ] J1. Tema con preview de reproductor, biblioteca, YouTube y YT Music.
- [ ] J2. Colores de acento, icono y tamaño de fuente desde el onboarding.
- [ ] J3. Previews de carátula, controles y barra de progreso.
- [ ] J4. Sugerencias al escribir artistas.
- [ ] J5. Compilación + instalación + captura del bloque.

## Bloque L — Notificación y pantalla de bloqueo

- [ ] L1. MediaStyle propia: título, miniatura, cinco acciones (−10, anterior, play/pausa,
      siguiente, +10), cerrar y barra de progreso.
- [x] L2. Pantalla de bloqueo: `MediaSession` con carátula local (`setArtworkUri` + `BitmapLoader`).
- [x] L3. Permiso `POST_NOTIFICATIONS` pedido en runtime.
- [ ] L4. Prueba de notificación, bloqueo y controles en el Xiaomi 12.
      *(L1–L4 vienen de las mejoras 2 y 3 de SOL-2026-12-12-028. Android no permite un widget HUD
      libre en la pantalla de bloqueo: se usa MediaStyle + MediaSession.)*

## Bloque K — Cierres de expediente

- [ ] K1. Cerrar SOL-001, SOL-003, SOL-004 y SOL-006 con evidencia en dispositivo.
- [ ] K2. Cerrar las solicitudes del plan con evidencia y actualizar el tablero.

---

## Orden

A → B → C → D → E → F → G → H → I → J → L → K

---

## Registro de ejecución

| Hora | Hecho | Evidencia |
|---|---|---|
| 16:56 | Release con Bloque A | `app-release.apk`; `BUILD SUCCESSFUL` |
| 17:44 | Release con Bloque B | `app-release.apk`; `BUILD SUCCESSFUL` |
| 18:03 | Release con Bloque C | `app-release.apk`; `BUILD SUCCESSFUL` |
| 18:23 | Release con Bloque D | `app-release.apk`; `BUILD SUCCESSFUL` |
| 18:26 | Commit de los bloques A–D y push | `e0dfac5` → `origin/master` |
| 18:26 | Release instalada en el Xiaomi 12 | `adb install` → `Success`; `lastUpdateTime` 18:26:31; captura de biblioteca |
| 18:30 | Expediente y plan sincronizados | `docs/reportes/` |
| 19:00 | SOL-028 registrada y segmentada en B/D/H/I/L | `solicitudes/2026-12-12-028.md` |
| 19:05 | Expediente consolidado en una sola carpeta | `152fb77`; se borra `docs/reportes` y los planes viejos |
| 23:35 | B6–B11, E y F implementados | `compileDebugKotlin` BUILD SUCCESSFUL |
| 23:59 | **Release 1.8.0 compilada** (versionCode 10) | `app-release.apk` (19:59) |
| 00:05 | Release 1.8.0 publicada en GitHub Releases | tag `v1.8.0` · https://github.com/wonk3210123-ship-it/VaultTube/releases/tag/v1.8.0 |

**Pendiente inmediato:** instalar la 1.8.0 cuando el teléfono vuelva a conectarse y probar E4, F4,
L4 y el horizontal de B5. Después: G, I, J, H1–H4/H6–H9 y L1.

**Detectado en la captura:** algunos títulos muestran entidades HTML sin limpiar
(«eat. Arcangel &amp; Wisin)»). Anotado para la pasada de metadatos.
