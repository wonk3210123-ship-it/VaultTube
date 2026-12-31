# Reportes — VaultTube

**Última actualización:** 2026-12-30
**Repo:** `C:\Users\USER\VaultTube` · **Rama:** `master`
**App de prueba:** Xiaomi 12 `cupid`, Android 13 · 2.0.1 (`versionCode 13`, build debug Etapa B 14:16:47) · release **2.0.1** (`versionCode 13`) publicado
**Pendientes por fase:** `PENDIENTES-POR-FASE-2026-12-11.md` · 177 puntos con casilla para marcar.

## Resumen

| Estado | Cantidad |
|---|---|
| pendiente | 5 |
| en-curso | 16 |
| hecho | 28 |
| bloqueado | 0 |
| descartado | 5 |

> Recuento al 2026-12-19 (recalculado sobre la tabla con SOL-054, SOL-055 y SOL-056): 5 + 15 + 25 + 0 + 5 = 50.
> Recuento al 2026-12-21 tras registrar SOL-057: 6 + 15 + 25 + 0 + 5 = 51.
> **SOL-057 (2026-12-21): en-curso** — mockup + logo SVG entregados (5 pantallas, Figtree, paleta Bordo/Green/Cream, nombre SpotyRip, logo SVG, artefacto v2); C1–C7 evidenciados, C8 pendiente de aprobación de Hernán → **5 + 16 + 25 + 0 + 5 = 51**.
> **SOL-057 (2026-12-21, fase 6): `hecho`** — **aprobado por Hernán** con la respuesta literal «si me encanto» (2026-12-21); C8 `[x]` en su §5 y C1–C7 re-verificados sobre `docs/diseno-spotirip/`. Recuento al cierre: en-curso 16→15 y hecho 25→26 → **5 + 15 + 26 + 0 + 5 = 51**. La implementación en Compose se abrirá como solicitud nueva.

> Recuento revisado el 2026-12-17 contra las filas de la tabla (40 solicitudes): 3 + 8 + 24 + 5 = 40.
> Cerradas como `hecho` el 2026-12-17 con la validación en el Xiaomi 12 y la aprobación de Hernán: SOL-032, SOL-033, SOL-035, SOL-036, SOL-037, SOL-039 y SOL-042 (ver sus §5). Instalado el APK release 1.9.0 (`versionCode 11`).
> SOL-038 (pantalla de bloqueo) y SOL-040 quedan `hecho` el 2026-12-17 con la aprobación de Hernán.
> Siguiente: tramo 0 del plan de cierre (`PLAN-CIERRE-2026-12-17.md`).
> Recuento al 2026-12-18 tras registrar SOL-049: 4 + 8 + 24 + 5 = 41.
> **SOL-049 (2026-12-18, fase 4):** criterio de aceptación definido antes de ejecutar — **14 puntos verificables**, prioridad **Must / alta**, estado **pendiente**. Ver su §4 y §5.
> Recuento al 2026-12-18 tras registrar SOL-050: 5 + 8 + 24 + 5 = 42.
> **SOL-050 (2026-12-18, registrada):** pantalla de prueba interactiva en Jetpack Compose con `@Preview(showBackground = true)` e Interactive Preview, prioridad **baja**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-18 tras registrar SOL-051: 6 + 8 + 24 + 5 = 43.
> **SOL-051 (2026-12-18, registrada):** texto literal «hola quiero que uses todas las skill y agentes que ya estan en esta pc» · «vaultube» · «Retomar SOL-049 (A2) (Recommended)»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> **SOL-051 (2026-12-18, cerrada en fase 6): `hecho`** con **6/6 criterios evidenciados** en su §5 (vídeo local, YouTube, greps de 6/8/14 re-verificados sobre el repo y aprobación literal de Hernán «Aprobar y cerrar (Recommended)») → **A2 del plan Metrolist marcado `[x]`**. Recuento al 2026-12-18 tras el cierre: pendiente 6−1 y hecho 24+1 → **5 + 8 + 25 + 5 = 43**.
> **Remisión SOL-049 → SOL-051:** SOL-049 sigue `pendiente` en el tablero porque no se ha editado su expediente (opción A); su bloque **A2 está cerrado** por SOL-051 (ver §5 y §6 de SOL-051), que cubre el criterio 12 (vídeo local), el 13 (YouTube) y la evidencia formal de los greps de los puntos 6, 8 y 14, remitiendo los puntos 1-5, 7 y 9-11 al §5 de SOL-049. Las casillas 12 y 13 de SOL-049 quedan `[ ]` en su propio archivo.
> Recuento al 2026-12-18 tras registrar SOL-052: 6 + 8 + 25 + 5 = 44.
> **SOL-052 (2026-12-18, registrada):** texto literal «hagamos todo lo que esta por hacer hoy»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-18 tras registrar SOL-053: 7 + 8 + 25 + 5 = 45.
> **SOL-053 (2026-12-18, registrada):** texto literal «sigue trabajando en lo que queda pendiente» · «sigue con todo lo pendiente sin el telefono»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> **SOL-053 (2026-12-18, en-curso):** bug `&amp;` (B4) arreglado en `InnerTubeClient` + `MetadataCleaner` (unescape en bucle, también `cleanArtist`), tests nuevos en `MetadataCleanerTest`; `compileDebugKotlin` y `testDebugUnitTest` en verde; pendiente verificación en teléfono y aprobación (ver SOL-053 §5).
> **2026-12-19 (post-reinicio):** SOL-054 parcial (APK debug 11:23 instalado en el Xiaomi 12; A5-22, A6 y A7 verificados; faltan evidencias y aprobación); SOL-055 Y0 en curso (capturas `01_inicio`…`12_compartir` de la app oficial; falta desde Compartir en adelante) y **estudio parcial `estudios/2026-12-19-inv-007.md` escrito** (medidas y apartados); SOL-056 registrada para retomar el trabajo. Teléfono desconectado de ADB.
> Recuento al 2026-12-21 tras registrar SOL-057: **6 + 15 + 25 + 0 + 5 = 51**.
> **SOL-057 (2026-12-21, registrada):** texto literal «me gusta pero quiero que sea esta paleta de colore  C:\Users\USER\Downloads\descarga.jfif y recrea el logo y cambiale el nombre y la tipografia»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> **SOL-058 (2026-12-21, registrada):** texto literal «si vale» — respuesta afirmativa a «¿Quieres que lo implemente ahora en la app?» (implementar en la app Compose el mockup aprobado de SpotyRip, SOL-057); prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-21 tras registrar SOL-058 (pendiente suma 1): **6 + 15 + 26 + 0 + 5 = 52**.
> **SOL-058 (2026-12-21): en-curso** — implementación SpotyRip 2.0.0 en código (paleta/Figtree/logo/nombre/tema DARK, rediseño visual, switches de portada y color dinámico), `compileDebugKotlin` OK, `testDebugUnitTest` 89/0, `assembleRelease` OK (`versionCode 12`); release en publicación; pruebas en teléfono omitidas por Hernán; aprobación final pendiente → **5 + 16 + 26 + 0 + 5 = 52**.
> **SOL-058 (2026-12-21, fase 4):** criterio de aceptación definido **antes** de ejecutar — **12 puntos verificables** en su §4, prioridad **Must / alta**, estado **pendiente**. Incorporadas las respuestas de Hernán (2026-12-21) en su §2.1, que **cierran P-1** (se mantienen las 4 secciones con la barra inferior rediseñada; Inicio/Buscar/Biblioteca dentro de Reproduciendo), **P-2** (`AppTheme.DARK` de fábrica; ambos temas con paleta SpotyRip) y **P-3** (`version_format` = «SpotyRip v:%1$s» en los 8 locales); confirmada la paleta «Solo SpotyRip» (`dynamicColor` y `artwork_color` default `false`, reactivables en Ajustes) y la **Opción A** como estrategia. Recuento sin cambios: **6 + 15 + 26 + 0 + 5 = 52** (sigue `pendiente`).
> **SOL-2026-12-24-059 (2026-12-24, registrada):** texto literal «spotyrip» · «vaultube» · «Trabajar en un repo existente»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-24 tras registrar SOL-059 (pendiente suma 1): **6 + 16 + 26 + 0 + 5 = 53**.
> **SOL-059 (2026-12-24, fase 6): `hecho`** — reskin terminado y probado en el Xiaomi 12 por USB
> (`7fa52416`): 8 componentes en `ui/theme/spotirip/`, 31 imports en 28 archivos, 0 `Color(0x`
> heredados fuera de exentos, hex a tokens, 3 pieles con paleta SpotyRip, contador y fila de artista
> corregidos, 6 defectos visuales corregidos; `compileDebugKotlin` OK, `testDebugUnitTest` 89/0,
> `assembleDebug` OK (11:47:36), instalado 2.0.0 / 12 (11:47:58); capturas en
> `capturas/2026-12-24-sol059/`; aprobación literal de Hernán «si vale cierralo». 15 criterios `[x]`
> y 4 `[~]` con seguimientos menores en SOL-059 §5. Sin versión ni release nuevos. Recuento al
> cierre: pendiente 6→5 y hecho 26→27 → **5 + 16 + 27 + 0 + 5 = 53**. SOL-058 queda `en-curso` con la
> aprobación registrada en su §5.
> **Release 2.0.1 (2026-12-24, misma sesión):** pedido por Hernán («sube el releases cuando
> termines»). Versión `2.0.1` / `versionCode 13`; commit `716a7cc` + tag `v2.0.1`; `assembleRelease`
> OK (6 471 989 B, firmado V2 CN=VaultTube, SHA-256 `881A…`); release publicado con asset
> `SpotyRip-2.0.1.apk`: https://github.com/wonk3210123-ship-it/VaultTube/releases/tag/v2.0.1
> **SOL-2026-12-27-060 (2026-12-27, registrada):** texto literal «vamos con spotyrip de vaultube»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-27 tras registrar SOL-060 (pendiente suma 1): **6 + 16 + 27 + 0 + 5 = 54**.
> **SOL-2026-12-27-060 (2026-12-27, fase 5 · Etapa A parcial, sin Xiaomi 12): `en-curso`** — P-1 = «la 1 y luego la 2» (Etapa A cerrar la cola, después Etapa B réplica 1:1), P-2 = sí (SOL-058 a `hecho`), P-3 = solo commit a `master`, P-4 = Xiaomi 12 desconectado por decisión de Hernán («haz todo lo que puedas y al final haces la prueba en mi fon»). Hecho sin teléfono: badge de duración en una línea (`MediaListCards.kt:673-674` en `AudioListItem`, `:326-327` en `VideoListItem`, `maxLines = 1` / `softWrap = false`; commit `0cec81f`), `assembleDebug` OK (26 s), `testDebugUnitTest --rerun` 89 tests / 0 fallos, diff acotado sin tocar versión ni paleta (`Color(0x` = 64 en los 3 exentos), SOL-058 a `hecho`, SOL-059 §5 anotado, commit `docs(reportes): SOL-060` y push. **Pendientes del Xiaomi 12 (puntos 2–8):** ver el badge en dispositivo, re-capturas 13/14 y 16–20 (`capturas/2026-12-27-sol060/` tiene 3 de las 8) y las 3 pruebas (bloqueo de carpetas, editar perfil, descarga real). Etapa B (réplica 1:1 del mockup) no iniciada. Recuento: SOL-058 `en-curso`→`hecho` y SOL-060 `pendiente`→`en-curso` → **5 + 16 + 28 + 0 + 5 = 54**.
> **SOL-2026-12-27-060 (2026-12-27, cierre del día · Etapa A completa en dispositivo + Etapa B en código):** **`en-curso`** — 18/25 criterios `[x]`, 4 `[~]`, 3 `[ ]`.
> - **Etapa A en el Xiaomi 12 (`7fa52416`, USB):** build 2.0.1/13 instalado (`lastUpdateTime=2026-12-27 13:09:38`); re-capturas `13_piel_editorial.png` (DEFECTO: título cortado/solapado con el corazón), `14_piel_swiss.png` (ok), `16_mi_musica.png`, `17_listas_playlists.png` (contador «0 elementos» con 4 playlists: preexistente), `18_historial.png` (badge en una línea pero anclado abajo-izquierda → **punto 2 `[ ]`**), `19_descargas.png`, `20_cola.png` (nombre crudo: preexistente), `21_letras.png` (letras reales OK); 3 pruebas: bloqueo con archivo + PIN pedido + revertido a `Ninguno` (25–30d), editar perfil y revertido (22–24), **descarga real 100 %** (`Dices (Remix) (feat. Arcangel & amp; Wisin).m4a`, 4 438 246 B en `/sdcard/Music/VaultTube`, 14:12:55; 31–32); teléfono restaurado (bloqueo `Ninguno`, piel Glass, perfil original, vista rejilla).
> - **Etapa B (réplica 1:1 de `docs/diseno-spotirip/mockup.html`) en código, 3 commits locales:** `91e3d02` (kit + Inicio + Biblioteca; 14 archivos +390/−32), `b3b9e7d` (Reproduciendo + Ajustes; 12 archivos +554/−176), `0d3f2a5` (Buscar → pestaña **Explorar** de YT Music; 9 archivos +383/−11; decisión P-5 de Hernán). `assembleDebug` OK y `testDebugUnitTest` **89/0** tras cada lote; `Color(0x` = 64 en 3 exentos; sin diff en `build.gradle.kts` (2.0.1/13), `data/**`, `AppSection.kt` (4 secciones), `SectionBottomBar.kt`, `PlayerSkinLayouts.kt`. Kit en `ui/feature`: 8 de los 9 componentes (`SpotyNavigationBar` vive en `ui/navigation/SectionBottomBar.kt:170/175`) → **punto 19 `[~]`**.
> - **Capturas etapa-b** (build Etapa B instalado 14:16:47) en `capturas/2026-12-27-sol060/etapa-b/`: `02_buscar_explorar.png`, `03_biblioteca.png`, `04_reproduciendo.png`, `05_ajustes.png`; `01_inicio.png` quedó **sobrescrita por error** (se tocó el teléfono cuando ya estaba en otra app) → **pendiente re-capturar**. Criterios `[~]`: 16, 19, 20, 23; `[ ]`: 14 (01_inicio), 24 (aprobación literal de Hernán). Recuento sin cambios: **5 + 16 + 28 + 0 + 5 = 54**.
> - **Próximo (2026-12-28):** re-capturar `01_inicio.png` (VaultTube → Reproductor → chip Audios); revisar punto 2 (badge a la derecha o dejarlo aceptado); checklist punto 20 en el Xiaomi (vídeo, mini de audio, mini de vídeo, 4 secciones); aprobación literal de Hernán → `hecho`; push de los 3 commits + docs.
> **SOL-2026-12-30-063 (2026-12-30, registrada):** texto literal «spotyrip»; prioridad **pendiente de definir**, estado **pendiente**. Solo cabecera y texto literal; §2–§6 pendientes de las fases siguientes.
> Recuento al 2026-12-30 tras registrar SOL-063 (pendiente suma 1): **6 + 16 + 28 + 0 + 5 = 55**.
> **SOL-2026-12-30-064 (2026-12-30, cerrada fase 6): `hecho`** — barra fija sin auto-ocultarse; se oculta con el mini activo/Shorts y en el reproductor a pantalla completa; fix del detector de gestos del mini (X/♥/play ya no abren el reproductor); `assembleDebug` OK, 97 tests / 0 fallos, instalado y verificado en Xiaomi 12 por Wi-Fi (capturas `capturas/2026-12-30-sol063/`); aprobación literal de Hernán «Aprobar y cerrar SOL-064 (Recommended)». Recuento: **5 + 16 + 29 + 0 + 5 = 55**.

> Migración inicial desde `Desktop\HERNAN\VaultTube-DECISIONES-Y-ERRORES-2026-12-09.md`
> (14 decisiones DEC, 12 errores ERR y 1 estudio visual). El documento original se conserva
> como referencia; el expediente es ahora la fuente de verdad.

## Solicitudes

| ID | Fecha | Prioridad | Estado | Resumen | Archivo |
|---|---|---|---|---|---|
| SOL-2026-12-09-001 | 2026-12-09 | máxima / Must | descartado | Shorts sin botones duplicados | `solicitudes/2026-12-09-001.md` |
| SOL-2026-12-09-002 | 2026-12-09 | máxima / Must | hecho | Cero vídeos en la pestaña Audio | `solicitudes/2026-12-09-002.md` |
| SOL-2026-12-09-003 | 2026-12-09 | máxima / Must | hecho | YouTube Music solo música, cero vídeos | `solicitudes/2026-12-09-003.md` |
| SOL-2026-12-09-004 | 2026-12-09 | máxima / Must | descartado | Mini reproductor no aparece en Shorts | `solicitudes/2026-12-09-004.md` |
| SOL-2026-12-09-005 | 2026-12-09 | máxima / Must | hecho | Cambio de sección solo desde los bordes | `solicitudes/2026-12-09-005.md` |
| SOL-2026-12-09-006 | 2026-12-09 | máxima / Must | hecho | Controles del reproductor de música simétricos | `solicitudes/2026-12-09-006.md` |
| SOL-2026-12-09-007 | 2026-12-09 | máxima / Must | descartado | Shorts: negro, carga lenta y audio desincronizado | `solicitudes/2026-12-09-007.md` |
| SOL-2026-12-09-008 | 2026-12-09 | alta / Should | pendiente | Vídeos largos de YouTube inmediatos y completos | `solicitudes/2026-12-09-008.md` |
| SOL-2026-12-09-009 | 2026-12-09 | media-alta / Should | descartado | Shorts: animación al subir | `solicitudes/2026-12-09-009.md` |
| SOL-2026-12-09-010 | 2026-12-09 | alta / Should | descartado | Confirmación visual de cada acción en Shorts | `solicitudes/2026-12-09-010.md` |
| SOL-2026-12-09-011 | 2026-12-09 | alta / Must | hecho | Hueco negro al quitar el mini reproductor | `solicitudes/2026-12-09-011.md` |
| SOL-2026-12-09-012 | 2026-12-09 | alta / Must | hecho | Lista del reproductor más amplia y con más canciones | `solicitudes/2026-12-09-012.md` |
| SOL-2026-12-09-013 | 2026-12-09 | media-alta / Should | hecho | Controles del reproductor configurables | `solicitudes/2026-12-09-013.md` |
| SOL-2026-12-09-014 | 2026-12-09 | alta / Should | hecho | Control de reproductor súper completo (como Lark) | `solicitudes/2026-12-09-014.md` |
| SOL-2026-12-09-015 | 2026-12-09 | alta / Should | hecho | Miniaturas vacías en la pestaña Videos | `solicitudes/2026-12-09-015.md` |
| SOL-2026-12-09-016 | 2026-12-09 | alta / Must | hecho | Biblioteca: igualar estructura y medidas a Lark (colores propios) | `solicitudes/2026-12-09-016.md` |
| SOL-2026-12-11-017 | 2026-12-11 | pendiente de definir / MoSCoW: pendiente | hecho | Reproductor: iniciar trabajo en la sección Reproductor | `solicitudes/2026-12-11-017.md` |
| SOL-2026-12-11-018 | 2026-12-11 | máxima / Must | hecho | Resolver todo el documento de decisiones y errores | `solicitudes/2026-12-11-018.md` |
| SOL-2026-12-12-020 | 2026-12-12 | máxima / Must | hecho | Reproductor: 3 temas con vista previa + paquete de correcciones (Shorts, YT Music, Mi Música, biblioteca solo música, descargas, onboarding) | `solicitudes/2026-12-12-020.md` |
| SOL-2026-12-12-019 | 2026-12-12 | pendiente de definir / MoSCoW: pendiente | hecho | Trabajar hoy todo el reporte abierto | `solicitudes/2026-12-12-019.md` |
| SOL-2026-12-12-024 | 2026-12-12 | máxima / Must | en-curso | Verificar el Bloque A antes de pasar al B | `solicitudes/2026-12-12-024.md` |
| SOL-2026-12-12-025 | 2026-12-12 | máxima / Must | en-curso | Bloque B: reproductor único (audio + vídeo) | `solicitudes/2026-12-12-025.md` |
| SOL-2026-12-12-026 | 2026-12-12 | máxima / Must | en-curso | Bloque C: feed de YouTube | `solicitudes/2026-12-12-026.md` |
| SOL-2026-12-12-027 | 2026-12-12 | máxima / Must | en-curso | Bloque D: reproductor de YouTube | `solicitudes/2026-12-12-027.md` |
| SOL-2026-12-12-028 | 2026-12-12 | máxima / Must | pendiente | Mejoras: reproductor, notificación/lock screen, descargas por enlace, Mi Música e historias | `solicitudes/2026-12-12-028.md` |
| SOL-2026-12-15-029 | 2026-12-15 | pendiente de definir / MoSCoW: pendiente | hecho | Conectarse al git de Hernán en VaultTube | `solicitudes/2026-12-15-029.md` |
| SOL-2026-12-15-030 | 2026-12-15 | pendiente de definir / MoSCoW: pendiente | en-curso | Ver y editar la interfaz visual de VaultTube | `solicitudes/2026-12-15-030.md` |
| SOL-2026-12-16-031 | 2026-12-16 | Must / media | en-curso | Ver y editar la interfaz visual en local (continuación SOL-030) | `solicitudes/2026-12-16-031.md` |
| SOL-2026-12-16-032 | 2026-12-16 | máxima / Must (Hernán: «de primero y primordial») | hecho | Vista «Reproduciendo ahora»: barra superior, halo de la carátula, acciones junto al título, progreso animado y controles | `solicitudes/2026-12-16-032.md` |
| SOL-2026-12-16-033 | 2026-12-16 | alta / Must | hecho | Reproductor de vídeo: ventana ampliada, halo, barra superior con velocidad, progreso, ±10 s, acciones rápidas y vertical/horizontal | `solicitudes/2026-12-16-033.md` |
| SOL-2026-12-16-034 | 2026-12-16 | alta / Must | pendiente | YouTube Music: los 27 apartados de Metrolist con el mismo aspecto, cuenta con cookie aislada y plan reescrito | `solicitudes/2026-12-16-034.md` |
| SOL-2026-12-16-035 | 2026-12-16 | alta / Must | hecho | Audio: quitar píldora Audio/Vídeo, carátula más grande recortada y bloque centrado | `solicitudes/2026-12-16-035.md` |
| SOL-2026-12-16-036 | 2026-12-16 | alta / Must | hecho | Audio: quitar dock Ecualizador/Letras, controles moderadamente mayores y play animado | `solicitudes/2026-12-16-036.md` |
| SOL-2026-12-16-037 | 2026-12-16 | alta / Must | hecho | Reproductor de audio: fondo con la carátula desenfocada y translúcida | `solicitudes/2026-12-16-037.md` |
| SOL-2026-12-16-038 | 2026-12-16 | alta / Must | hecho | Widget de pantalla de bloqueo estilo reproductor circular con lista para cambiar de música | `solicitudes/2026-12-16-038.md` |
| SOL-2026-12-16-039 | 2026-12-16 | alta / Must | hecho | Fondo dinámico de la carátula en toda la app según la música | `solicitudes/2026-12-16-039.md` |
| SOL-2026-12-17-040 | 2026-12-17 | pendiente de definir / MoSCoW: pendiente | hecho | Aprobar y cerrar R+S; revisar en el teléfono SOL-032/033/035/036/037/038/039 y marcarlas hecho si da el OK | `solicitudes/2026-12-17-040.md` |
| SOL-2026-12-17-041 | 2026-12-17 | máxima / Must | en-curso | Trabajar todo lo incompleto y pendiente antes de nuevas mejoras | `solicitudes/2026-12-17-041.md` |
| SOL-2026-12-17-042 | 2026-12-17 | alta / Must | hecho | Audio: ≡+ a la barra superior, cola en su sitio y carátula en la cola | `solicitudes/2026-12-17-042.md` |
| SOL-2026-12-17-043 | 2026-12-17 | máxima / Must | en-curso | Orden de cierre de todo lo pendiente (tramos 0–7) | `solicitudes/2026-12-17-043.md` |
| SOL-2026-12-18-047 | 2026-12-18 | alta / Must | en-curso | Retomar A2: compilar el botón Compartir pendiente y terminar el reproductor estilo Metrolist | `solicitudes/2026-12-18-047.md` |
| SOL-2026-12-18-048 | 2026-12-18 | alta / Must | en-curso | Subir al git todo lo trabajado hoy, sin sacar release | `solicitudes/2026-12-18-048.md` |
| SOL-2026-12-18-049 | 2026-12-18 | Must / alta | pendiente | Terminar A2 (audio): cabecera Canción/Vídeo + TV, Compartir en el título, portada 1:1 con 16 dp y barra unificada con 5 estilos nuevos + antiguos renovados — 14 criterios | `solicitudes/2026-12-18-049.md` |
| SOL-2026-12-18-050 | 2026-12-18 | baja | en-curso | Pantalla de prueba interactiva en Jetpack Compose con `@Preview(showBackground = true)` e Interactive Preview (código para pegar en un archivo nuevo) — código en `ui/preview/PreviewSandbox.kt`, entregado en chat; falta prueba en Android Studio y aprobación | `solicitudes/2026-12-18-050.md` |
| SOL-2026-12-18-051 | 2026-12-18 | Must / alta | hecho | Usar todas las skill y agentes que ya están en la PC; «vaultube»; retomar SOL-049 (A2) — cierre de A2: 6/6 criterios con evidencia y aprobación de Hernán | `solicitudes/2026-12-18-051.md` |
| SOL-2026-12-18-052 | 2026-12-18 | Must / alta | en-curso | «hagamos todo lo que esta por hacer hoy» — lote A3+A5+A6+A7: A3 16/16 `[x]` y aprobado; A5 6/7 (22 corregido en código); A6/A7 pendientes de verificación en teléfono; 49 criterios | `solicitudes/2026-12-18-052.md` |
| SOL-2026-12-18-053 | 2026-12-18 | alta / Must | en-curso | «sigue trabajando en lo que queda pendiente» · «sigue con todo lo pendiente sin el telefono» — bug `&amp;` (B4) arreglado en `InnerTubeClient` + `MetadataCleaner` con tests en verde; pendiente teléfono/aprobación | `solicitudes/2026-12-18-053.md` |
| SOL-2026-12-19-054 | 2026-12-19 | alta / Must | en-curso | «prueba todo en el telefono» — parcial: APK debug 11:23 instalado en Xiaomi 12; A5-22 háptica, A6 24–29 y A7 30–35 verificados; faltan evidencias, aprobación y tramo 0 | `solicitudes/2026-12-19-054.md` |
| SOL-2026-12-19-055 | 2026-12-19 | alta / Must | pendiente | Sección YouTube: réplica de la experiencia de la app oficial (inicio, feed, reproductor, mini, todos los apartados; Shorts incluido; sin publicidad) — Y0 en curso | `solicitudes/2026-12-19-055.md` |
| SOL-2026-12-19-056 | 2026-12-19 | alta / Must | en-curso | Seguir trabajando en VaultTube (retomar tras reinicio: Y0/Y1 de SOL-055 y SOL-054) | `solicitudes/2026-12-19-056.md` |
| SOL-2026-12-21-057 | 2026-12-21 | Must / alta | hecho | SpotyRip: paleta Bordo/Green/Cream, logo SVG recreado, nombre nuevo y Figtree — mockup de 5 pantallas + logo SVG entregados (C1–C8 evidenciados en `docs/diseno-spotirip/`, artefacto v2) y **aprobado por Hernán** («si me encanto», 2026-12-21) | `solicitudes/2026-12-21-057.md` |
| SOL-2026-12-21-058 | 2026-12-21 | Must / alta | hecho | «si vale» — implementación SpotyRip 2.0.0; reskin terminado y probado en el Xiaomi 12 (SOL-059); aprobación literal de Hernán «si vale cierralo» (2026-12-24); **`hecho` 2026-12-27** (P-2 = sí, SOL-060); cola de SOL-059 §5 atendida en SOL-060 (badge corregido; re-capturas y 3 pruebas pendientes del Xiaomi 12) | `solicitudes/2026-12-21-058.md` |
| SOL-2026-12-24-059 | 2026-12-24 | Must / alta | hecho | «spotyrip» · «vaultube» · «Trabajar en un repo existente» · «la 1 pero la prueba la haremos despues termina de trabajar en esa actualizacion» — reskin terminado: 8 componentes SpotyRip, 0 colores duros heredados, 3 pieles con paleta, 6 defectos corregidos, builds 89/0, instalado 2.0.0/12 en el Xiaomi 12, capturas, aprobación «si vale cierralo»; release **2.0.1** publicado (`v2.0.1`, `SpotyRip-2.0.1.apk`) | `solicitudes/2026-12-24-059.md` |
| SOL-2026-12-27-060 | 2026-12-27 | Must / alta | en-curso | «vamos con spotyrip de vaultube» — Etapa A completa en el Xiaomi: badge en una línea (`0cec81f`, punto 2 `[ ]` por alineación), re-capturas 13/14/16–21, 3 pruebas (bloqueo/archivo y revertido, perfil revertido, descarga real 100 %), teléfono restaurado; Etapa B (réplica del mockup) en 3 commits: `91e3d02` (kit+Inicio+Biblioteca), `b3b9e7d` (Reproduciendo+Ajustes), `0d3f2a5` (Buscar en Explorar de YT Music), build y tests 89/0, capturas etapa-b (falta re-capturar 01_inicio); 18 `[x]` / 4 `[~]` / 3 `[ ]`; pendiente aprobación de Hernán | `solicitudes/2026-12-27-060.md` |
| SOL-2026-12-30-063 | 2026-12-30 | pendiente de definir / MoSCoW: pendiente | pendiente | «spotyrip» | `solicitudes/2026-12-30-063.md` |
| SOL-2026-12-30-064 | 2026-12-30 | Must / alta | hecho | «quiero que la barra inferior ahora no se minimice ni desaparezca, solo que se cierre cuando se use algun reproductor» — barra fija en todo momento; se oculta con el mini reproductor activo o Shorts y dentro del reproductor (`showSectionBar=false`); fix del tap del mini (X/♥/play ya no abren el reproductor); build OK, 97/0, instalado y verificado en Xiaomi 12; aprobación literal de Hernán y push | `solicitudes/2026-12-30-064.md` |

## Plan por bloques

Fuente: `PLAN-MAESTRO-VaultTube-2026-12-16.md` (sustituye en orden al del 2026-12-12). Pruebas en el
teléfono al terminar cada lote (decisión de Hernán, 2026-12-12). Plan y criterios listos en
SOL-032, SOL-033 y SOL-034.

| Bloque | Contenido | Estado | Falta |
|---|---|---|---|
| A | Biblioteca (SOL-022) | 4/4 | Solo aprobación de Hernán |
| B | Reproductor único | 11/11 | B5: prueba en el teléfono |
| C | YouTube: feed | 6/6 | Solo prueba en el teléfono |
| D | YouTube: reproductor | 2/8 | D1 Cast; D3 suscriptores; D4 Descargar/Recortar; D5 paginación; D7–D8 |
| E | Ventana flotante de vídeo | 3/4 | E4: prueba en el teléfono |
| F | Shorts | 3/4 | F4: release y prueba |
| R | Audio «Reproduciendo ahora» (SOL-032 y 035/036) | 16/16 | cerrado y aprobado; quedan `[ ]` no verificados de SOL-032 (2, 5, 7, 10, 11) |
| S | Reproductor de vídeo (SOL-033) | 9/14 | cerrado y aprobado; quedan `[ ]` 1, 6, 10, 12 y 13 (no verificados) |
| G | YouTube Music: base (metrolist) | 1/2 | G0 parcial (medición) · G1 refactor hecho (módulos `:core:innertube` y `:feature:music` en 1.9.0) |
| M | YouTube Music: superficies (11 apartados) | 0/11 | M1–M11 |
| N | YouTube Music: reproductor, cola, letras, audio | 0/4 | N1–N4 |
| O | YouTube Music: biblioteca, historial, descargas, ajustes | 0/4 | O1–O4 |
| P | YouTube Music: cuenta (cookie aislada) | 0/2 | P1–P2 |
| Q | YouTube Music: estadísticas, Wrapped, Shazam, integraciones, Auto/TV, respaldo | 0/7 | Q1–Q7 |
| H | Mi Música por secciones (local) | 1/9 | H5 hecho; H1–H4, H6–H9 |
| I | Descargas completas | 0/10 | I1–I10 (mejora 4) |
| J | Onboarding con vista previa | 0/5 | J1–J5 |
| L | Notificación y pantalla de bloqueo | 2/4 | L2 y L3 hechos; L1 y L4 (mejoras 2 y 3) |
| K | Cierres de expediente | 0/2 | K1–K2 |

## Estudios

| ID | Fecha | Tema | Archivo |
|---|---|---|---|
| INV-2026-12-09-001 | 2026-12-09 | Estudio visual VaultTube vs Lark Player (medido en el teléfono) | `estudios/2026-12-09-inv-001.md` |
| INV-2026-12-16-002 | 2026-12-16 | Replicar Metrolist en la sección YT Music (27 apartados, licencias, riesgos) | `estudios/2026-12-16-inv-002.md` |
| INV-2026-12-19-007 | 2026-12-19 | Y0: app oficial de YouTube en el Xiaomi 12 (capturas 01–12, medidas px→dp y estado por apartado; parcial) | `estudios/2026-12-19-inv-007.md` |

## Bloqueos activos

| ID | Qué falta | Quién desbloquea |
|---|---|---|
| — | Sin bloqueos activos: Xiaomi 12 `7fa52416` conectado por USB el 2026-12-24 (SOL-054/055 retomables). | — |

## Reglas de trabajo

- **Siempre local para la interfaz (Hernán, 2026-12-15):** ver y editar la UI solo con herramientas
  locales (Android Studio `@Preview`/Live Edit, emulador o teléfono real por ADB). Prohibido usar el
  servidor remoto Compose UI Builder (`preview.coo.ee` / `ui.coo.ee`).
- **No compilar de golpe por correcciones mínimas** (Hernán, 2026-12-12): se agrupan los cambios
  de un lote y se compila una sola vez al cerrarlo, avisando antes.
- Las pruebas en el teléfono se hacen al terminar todos los bloques.
- Un bloque solo es `hecho` con compilación, instalación, prueba y aprobación.
- **Criterios antes de ejecutar:** el criterio de aceptación se escribe en la fase 4 y no se
  reescribe después de ver el resultado. Sin evidencia pegada en §5, la casilla queda `[ ]`.

## Punto de guardado

**Regla de Hernán (2026-12-12):** al llegar al **99 % del límite mensual**, detenerse y guardar
todo. El agente no puede leer el porcentaje; se consulta con `/usage` y Hernán avisa.

**Estado guardado en:** `ESTADO-PARA-REANUDAR.md` (bloques, archivos tocados, builds y pasos para
reanudar). Actualizado: 2026-12-24.

## Próximo paso

**Orden de cierre vigente (2026-12-17):** `PLAN-CIERRE-2026-12-17.md` — tramo 0 (cierres) → 1 Shorts → 2 Audio/biblioteca → 3 Reproductor → 4 YouTube → 5 SOL-028 + H/I/L → 6 J/K → 7 SOL-034.

**Estado al 2026-12-17:** el lote R+S quedó **cerrado y aprobado** (SOL-032, 033, 035, 036, 037 y 039 en `hecho`) y el APK release **1.9.0** (`versionCode 11`) está instalado en el Xiaomi 12.

**Estado al 2026-12-18 (fase 6 de SOL-051):** **A2 del plan Metrolist cerrado** (`[x]` en `~/.commandcode/plans/vaulttube-plan-metrolist-2026-12-17.md`, evidencia SOL-051/SOL-049); siguiente bloque del plan: **A3** (nuevo reproductor de YouTube, compartido con el de música).

**Estado al 2026-12-21 (fase 6 de SOL-057):** mockup + logo SVG de la identidad **SpotyRip** aprobados por Hernán («si me encanto»); SOL-057 en `hecho`. Siguiente paso derivado: implementar la identidad en Compose (**SOL-058**), con criterio de aceptación ya definido en su fase 4: **12 puntos, Must / alta, `pendiente`**; faltan que el ejecutor desarrolle F0–F5 y aporte la evidencia en su §5.

**Estado al 2026-12-24 (fase 6 de SOL-059):** reskin SpotyRip terminado y **SOL-059 en `hecho`** (aprobación literal de Hernán «si vale cierralo»); SOL-058 sigue `en-curso` con la aprobación registrada en su §5; APK debug 2.0.0/12 instalado en el Xiaomi 12 por USB (`7fa52416`, 11:47:58); sin versión ni release nuevos; seguimientos menores en SOL-059 §5. Próximo: retomar SOL-049 / SOL-034 y, con el teléfono conectado, SOL-054/055.

**Estado al 2026-12-27 (fase 6 de SOL-060):** **Etapa A completa en el Xiaomi 12** (puntos 1, 3–13 `[x]`; punto 2 `[ ]` por el badge anclado abajo-izquierda) y **Etapa B en código** (3 commits locales: `91e3d02`, `b3b9e7d`, `0d3f2a5`; build + tests 89/0). Capturas etapa-b: 4 de 5 (`02_buscar_explorar`, `03_biblioteca`, `04_reproduciendo`, `05_ajustes`); `01_inicio.png` pendiente de re-capturar. **SOL-060 sigue `en-curso`** (18 `[x]` / 4 `[~]` / 3 `[ ]`; falta `01_inicio`, checklist punto 20 y la aprobación literal de Hernán). Sin versión, tag ni release nuevos (2.0.1 / 13). Próximo (2026-12-28): re-capturar `01_inicio.png`, cerrar los puntos `[~]`/`[ ]` y aprobar → `hecho`.

1. **SOL-049** (terminar A2 en audio): criterio de aceptación ya definido (14 puntos, Must / alta, `pendiente`); falta que el ejecutor implemente los puntos 1–14 y aporte evidencia en su §5. — **Nota (2026-12-18):** su bloque A2 queda **cubierto y cerrado por SOL-051** (criterios 12, 13 y greps de 6/8/14 en el §5 de SOL-051); SOL-049 no se edita (opción A) y sigue `pendiente` en el tablero.
2. **SOL-050** (pantalla de prueba de Compose con `@Preview` interactivo): recién registrada, prioridad baja; se entrega como código en el chat y Hernán la pega en un archivo nuevo cuando termine el build de SOL-049.
3. **SOL-038** (pantalla de bloqueo): falta probarla en el Xiaomi 12 (permisos MIUI por ADB + bloquear) y la aprobación de Hernán; con eso se cierra SOL-040.
4. **SOL-034 (YT Music):** G0 parcial (medición de Metrolist; faltan cola, letras, artista, ecualizador y ajustes) → G1 (módulos `:core:innertube` y `:feature:music` ya creados y compilados) → M → N → O → P → Q.
5. Después: bloques H → I → J → L → K.
6. Pendientes de bloques anteriores cuando el teléfono esté conectado: B5, D1, D3–D5, D7–D8, E4, F4.
7. **Git:** el reskin de SpotyRip (SOL-059) y el expediente se suben a `origin/master` (`wonk3210123-ship-it/VaultTube`) con commits `feat(ui): ...` y `docs(reportes): SOL-059` (ver SOL-059 §5).
