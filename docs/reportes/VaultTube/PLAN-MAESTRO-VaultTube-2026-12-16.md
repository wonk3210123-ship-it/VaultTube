# VaultTube — Plan maestro por bloques (2026-12-16)

**Creado:** 2026-12-16 · **Sustituye en orden al** `PLAN-MAESTRO-VaultTube-2026-12-12.md` (que queda como detalle de A–K).
**Origen:** SOL-2026-12-16-032 (audio), SOL-2026-12-16-033 (vídeo) y SOL-2026-12-16-034 (YouTube Music / Metrolist).
**Regla de cierre:** valida el agente (compila + instala + verificado en el Xiaomi 12 + evidencia en el expediente). Hernán avisa si algo sigue igual y se reabre.
**Cadencia:** un lote = una compilación release + instalación + prueba + aprobación.
**Regla de compilación (Hernán, 2026-12-12):** no compilar por cada corrección mínima. Los cambios de un lote se agrupan y se compila **una sola vez al cerrar el lote**, avisando antes.
**Regla de UI (Hernán, 2026-12-15):** solo herramientas locales (`@Preview`, Live Edit, emulador o teléfonopan por ADB). Prohibido `preview.coo.ee` / `ui.coo.ee`.
**Punto de guardado (Hernán, 2026-12-12):** al llegar al 99 % de límite mensual (lo avisa Hernán tras `/usage`), detenerse y Newspaper y guardar en `ESTADO-PARA-REANUDAR.md`.

---

## Estado por bloque

**Actualizado:** 2026-12-16. Pruebas en el teléfono al terminar cada lote/bloque (decisión de Hernán).

| Bloque | Contenido | Hecho | Pendiente |
|---|---|---|---|
| A | Biblioteca (SOL-022) | A1–A4 | Aprobación de Hernán |
| B | Reproductor único | B1–B11 | B5: prueba en el teléfono |
| C | YouTube: feed | C1–C6 | Prueba en el teléfono |
| D | YouTube: reproductor | D2, D6 | D1, D3, D4, D5, D7–D8 |
| E | Ventana flotante de vídeo | E1–E3 | E4: prueba en el teléfono |
| F | Shorts | F1–F3 | F4: prueba en el teléfono |
| R | Reproductor de audio «Reproduciendo ahora» (SOL-032) | — | R1–R13 (ver criterio de SOL-032) |
| S | Reproductor de vídeo (SOL-033) | — | S1–S14 (ver criterio de SOL-033) |
| G | YouTube Music: base técnica (metrolist) | — | G0–G1 |
| M | YouTube Music: superficies (11 apartados) | — | M1–M11 |
| N | YouTube Music: reproductor, cola, letras, ecualizador | — | N1–N4 |
| O | YouTube Music: biblioteca, historial, descargas, ajustes | — | O1–O4 |
| P | YouTube Music: cuenta (cookie aislada) | — | P1–P2 |
| Q | YouTube Music: estadísticas, Wrapped, Shazam, integraciones, Auto/TV, respaldo, varios | — | Q1–Q7 |
| H | Mi Música por secciones (local) | H5 | H1–H4, H6–H9 |
| I | Descargas completas | — | I1–I10 |
| J | Onboarding con vista previa | — | J1–J5 |
| L | Notificación y pantalla de bloqueo | L2, L3 | L1, L4 |
| K | Cierres de expediente | — | K1–K2 |

**Lote inmediato:** **R + S** (SOL-032 + SOL-033) en una sola compilación. Antes de código: cerrar las
preguntas de diseño de §2 («Preguntas pendientes») de SOL-032 y SOL-033.

---

## Actualizaciones registradas

**Regla:** toda petición nueva de Hernán entra en esta tabla el mismo día, con su ID y los puntos del plan donde se trabaja. No se borra: se actualiza su estado.

| ID | Actualización | Puntos del plan | Estado |
|---|---|---|---|
| SOL-032 | Vista «Reproduciendo ahora»: barra, píldora, halo, acciones, onda animada, controles (prioridad máxima) | R1–R13 · lote con S | Pendiente (plan y criterio listos; faltan decisiones de diseño) |
| SOL-033 | Reproductor de vídeo: ventana ampliada, halo de dos tonos, velocidad arriba, mute, compartir, barra Audio·Rotar·Bloquear·Videos, landscape | S1–S14 · lote con R | Pendiente (plan y criterio listos; faltan decisiones de diseño) |
| SOL-034 | YouTube Music: los 27 apartados de Metrolist, cuenta con cookie aislada, medir en teléfono, reimplementar con módulos | G, M, N, O, P, Q | Pendiente (estudio y plan listos; empieza con G0 medición) |
| SOL-028 · Mejora 1 | Reproductor de vídeo completo | B6–B11, D7–D8 | Implementado en código (B); D7–D8 pendientes |
| SOL-028 · Mejora 2 | Notificación multimedia | L1–L2 | Pendiente |
| SOL-028 · Mejora 3 | Pantalla de bloqueo estilo HUD | L1–L2 | Pendiente |
| SOL-028 · Mejora 4 | Descargas pegando enlaces | I6–I10 | Pendiente |
| SOL-028 · Mejora 5 | Mi Música: filtros, métricas, ADN musical | H5–H7 | H5 hecho; H6–H7 pendientes |
| SOL-028 · Mejora 6 | Historias Wrapped animadas y compartir | H8–H9 | Pendiente |
| SOL-024 | Verificación del Bloque A | A1–A4 | Hecho y aprobado |
| SOL-025 | Reproductor único | B1–B11 | En código; B5 prueba |
| SOL-026 | Feed de YouTube | C1–C6 | Hecho; prueba pendiente |
| SOL-027 | Reproductor de YouTube | D1–D8 | D2, D6; resto pendiente |
| Bloques E y F | Ventana flotante y Shorts | E1–E3, F1–F3 | En código; pruebas pendientes |

---

## Bloque R — Reproductor de audio «Reproduciendo ahora» (SOL-2026-12-16-032)

Documento: `solicitudes/2026-12-16-032.md` (§2, §3, §4). Se ejecuta junto con S en el lote **R+S**.
Piel base: Glass; Editorial y Swiss mantienen su jerarquía (decisión de Hernán pendiente).

- [ ] R1. Píldora de utilidades en `AudioPlayerTopBar` (ecualizador + cola) y «Compartir» en ⋮.
- [ ] R2. Halo de carátula con dos acentos de la portada (análogo + complementario) y pulso ligado a `isPlaying`.
- [ ] R3. Marquesina en título y subtítulo `artista • álbum` clicable en lo que se apruebe.
- [ ] R4. `AnimatedHeart` con rebote y degradado del acento; favorito persistido.
- [ ] R5. ≡+ abre selector: playlist existente, crear nueva, «Reproducir a continuación», «Añadir a la cola» (`enqueueNext`/`enqueueEnd`).
- [ ] R6. Onda/barra de progreso con arrastre (scrubbing) y vista previa del tiempo; onda real y sintética.
- [ ] R7. Animación de la onda ligada a `isPlaying` (pausa/suaviza al pausar).
- [ ] R8. Atrás con transición deslizante; reproducción sigue en segundo plano; respeta `ReduceMotion`.
- [ ] R9. Shuffle y repetir (OFF → ALL → ONE con «1») verificados en las tres pieles.
- [ ] R10. Casos extremos de §4 cubiertos.
- [ ] R11. No regresión: pieles, vídeo, mini reproductor, `NowPlayingBar`; cola sin duplicar.
- [ ] R12. `git diff` sin cambios en `media/*`, `PlaybackService` ni lógica de `AudioViewModel`.
- [ ] R13. Compilación del lote R+S, instalación en Xiaomi 12 y aprobación de Hernán.

## Bloque S — Reproductor de vídeo (SOL-2026-12-16-033)

Documento: `solicitudes/2026-12-16-033.md` (§2, §3, §4). Se ejecuta en el lote **R+S**.

- [ ] S1. Marco de vídeo ampliado en vertical (`weight(1f)`), sin bandas grandes.
- [ ] S2. Halo de dos tonos cian/turquesa → violeta/magenta por detrás del recorte.
- [ ] S3. `fit` por defecto; ciclo fit/fill/zoom accesible.
- [ ] S4. Barra superior: atrás, nombre en 2 líneas (o marquesina), píldora «1.0x» que cicla y pulsación larga al diálogo; ámbito de velocidad intacto.
- [ ] S5. ⋮: «Compartir» (`shareMedia`) y «Repetir vídeo» si se confirma; resto de entradas intactas.
- [ ] S6. Progreso `UnifiedSeekBar` sin cambios de componente (thumb y tiempos ya cumplen).
- [ ] S7. Fila central en modo vídeo: [ ] · ↺10 · play/pausa · ↻10 · mute.
- [ ] S8. Mute por `mediaController.volume` 0/1 sin tocar volumen del sistema.
- [ ] S9. Barra inferior Audio · Rotar · Bloquear · Videos; resuelto el conflicto con `SectionBottomBar`.
- [ ] S10. Landscape: overlay semitransparente con autoocultado a 3 s y bloqueo respetado.
- [ ] S11. Bloqueo táctil completo y desbloqueo con candado.
- [ ] S12. Casos extremos de §4 cubiertos.
- [ ] S13. No regresión: audio/SOL-032, pieles Editorial/Swiss, PiP/autoentrada y YouTube.
- [ ] S14. Compilación del lote R+S, instalación y aprobación.

## Bloque G — YouTube Music: base técnica (SOL-2026-12-16-034)

Documento: `solicitudes/2026-12-16-034.md`; estudio: `estudios/2026-12-16-inv-002.md`.

- [ ] G0. Medir Metrolist 14.1.0 en el Xiaomi 12: capturas, `uiautomator dump`, px/dp, tokens visuales → `estudios/2026-12-16-inv-003.md`.
- [ ] G1. Refactor sin cambio visible: crear `:core:innertube` (InnerTubeClient, NewPipeResolver, modelos) y `:feature:music`; `compileDebugKotlin` verde y app igual.

## Bloque M — YouTube Music: superficies (apartados 1–12 del inventario)

- [ ] M1. Inicio con estantes (`HomeShelfBuilder`) — apartado 1.
- [ ] M2. «Ver todo» de estante (`HomeSection`) — 4.
- [ ] M3. Búsqueda musical — 3.
- [ ] M4. Browse (moods/géneros) — 11.
- [ ] M5. AutoPlaylist / mezcla — 12.
- [ ] M6. Álbum — 5.
- [ ] M7. Artista + Biografía — 6, 7.
- [ ] M8. Lista remota — 8.
- [ ] M9. Lista local guardada — 9.
- [ ] M10. Podcast — 10.
- [ ] M11. Lote M: compilación release + instalación + prueba + captura.

## Bloque N — YouTube Music: reproductor, cola, letras y audio

- [ ] N1. Reproductor a pantalla completa (carátula, fondo derivado, letras, cola, menú) — apartado 17.
- [ ] N2. Cola (reordenar, saltar, eliminar) — 18.
- [ ] N3. Letras sincronizadas (LRCLIB + YouTube primero; traducción y romanización progresiva) — 19.
- [ ] N4. Ecualizador y ajustes de audio reutilizando `EqManager` — 20.

## Bloque O — YouTube Music: biblioteca, historial, descargas y ajustes

- [ ] O1. Biblioteca — apartado 2.
- [ ] O2. Historial — 13.
- [ ] O3. Descargas y almacenamiento reutilizando `YouTubeDownloader`/`DownloadTask` — 21.
- [ ] O4. Ajustes del YT Music — 23.

## Bloque P — YouTube Music: cuenta (apartado 22)

- [ ] P1. Módulo de sesión aislado (cookie/token), cambiar de canal, interruptor de desactivación.
- [ ] P2. «Me gusta», biblioteca y listas reales con la cuenta; flujo anónimo intacto.

## Bloque Q — YouTube Music: resto del inventario

- [ ] Q1. Estadísticas — 14.
- [ ] Q2. Wrapped — 15.
- [ ] Q3. Reconocer música (Shazam) + historial — 16.
- [ ] Q4. Integraciones (Discord, Last.fm, ListenBrainz, Listen Together) — 24.
- [ ] Q5. Android Auto / TV — 25.
- [ ] Q6. Respaldo e importación — 26.
- [ ] Q7. Actualizaciones / Acerca de / Devtools — 27.

---

## Orden

**R + S (lote único) → G → M → N → O → P → Q → H → I → J → L → K**

- Pendientes que siguen abiertos de bloques anteriores (cuando el teléfono esté conectado): B5, D1, D3–D5, D7–D8, E4, F4, H1–H4/H6–H9, I1–I10, J1–J5, L1/L4, K1–K2.
- **Antes de R+S:** responder las preguntas de diseño de SOL-032 (§2 «Preguntas pendientes») y SOL-033 (§2.4).
- **G0 (medir Metrolist) puede hacerse antes que R+S** porque no toca código.

---

## Reglas del proyecto que aplican a todo

- Un bloque/lote solo es `hecho` con: UI real conectada + compilación y pruebas + instalado en el teléfono + aprobación de Hernán, con evidencia en la sección 5 de su solicitud.
- No se toca `media/PlaybackService.kt`, `media/PlaybackConnection.kt`, `ui/feature/player/skin/*` (mientras B no lo pida), `ui/feature/youtube` Shorts, `AppSection.paged` ni `AppDatabase` sin migración explícita.
- El expediente es la fuente de verdad: `Desktop\HERNAN\Reportes\VaultTube\REPORTES.md` (memo) y `solicitudes\`.
- Copia versionada del expediente a `<repo>\docs\reportes\` con commit `docs(reportes): SOL-<id>` y push al cerrar.

---

## Registro de ejecución

| Hora | Hecho | Evidencia |
|---|---|---|
| 2026-12-16 | SOL-032 registrada; tablero actualizado | `solicitudes/2026-12-16-032.md` |
| 2026-12-16 | SOL-033 registrada; tablero actualizado | `solicitudes/2026-12-16-033.md` |
| 2026-12-16 | SOL-034 registrada; estudio INV-002 completo | `estudios/2026-12-16-inv-002.md` |
| 2026-12-16 | Decisiones de Hernán: 27 apartados / con cuenta / R+S primero / medir en teléfono | este plan |
| 2026-12-16 | Criterios de aceptación de SOL-032 y SOL-033 definidos | `solicitudes/` §4 |
| 2026-12-16 | Plan maestro reescrito (bloques R, S, G, M–Q) | este archivo |
