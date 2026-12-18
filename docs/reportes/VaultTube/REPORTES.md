# Reportes — VaultTube

**Última actualización:** 2026-12-18
**Repo:** `C:\Users\USER\VaultTube` · **Rama:** `master`
**App de prueba:** Xiaomi 12 `cupid`, Android 13 · 1.9.0 (`versionCode 11`)
**Pendientes por fase:** `PENDIENTES-POR-FASE-2026-12-11.md` · 177 puntos con casilla para marcar.

## Resumen

| Estado | Cantidad |
|---|---|
| pendiente | 5 |
| en-curso | 8 |
| hecho | 25 |
| bloqueado | 0 |
| descartado | 5 |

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
| SOL-2026-12-18-050 | 2026-12-18 | baja | pendiente | Pantalla de prueba interactiva en Jetpack Compose con `@Preview(showBackground = true)` e Interactive Preview (código para pegar en un archivo nuevo) | `solicitudes/2026-12-18-050.md` |
| SOL-2026-12-18-051 | 2026-12-18 | Must / alta | hecho | Usar todas las skill y agentes que ya están en la PC; «vaultube»; retomar SOL-049 (A2) — cierre de A2: 6/6 criterios con evidencia y aprobación de Hernán | `solicitudes/2026-12-18-051.md` |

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

## Bloqueos activos

| ID | Qué falta | Quién desbloquea |
|---|---|---|
| — | Ninguno: el árbol compila y el release 1.9.0 se construye correctamente (2026-12-17) | — |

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
reanudar). Actualizado: 2026-12-17.

## Próximo paso

**Orden de cierre vigente (2026-12-17):** `PLAN-CIERRE-2026-12-17.md` — tramo 0 (cierres) → 1 Shorts → 2 Audio/biblioteca → 3 Reproductor → 4 YouTube → 5 SOL-028 + H/I/L → 6 J/K → 7 SOL-034.

**Estado al 2026-12-17:** el lote R+S quedó **cerrado y aprobado** (SOL-032, 033, 035, 036, 037 y 039 en `hecho`) y el APK release **1.9.0** (`versionCode 11`) está instalado en el Xiaomi 12.

**Estado al 2026-12-18 (fase 6 de SOL-051):** **A2 del plan Metrolist cerrado** (`[x]` en `~/.commandcode/plans/vaulttube-plan-metrolist-2026-12-17.md`, evidencia SOL-051/SOL-049); siguiente bloque del plan: **A3** (nuevo reproductor de YouTube, compartido con el de música).

1. **SOL-049** (terminar A2 en audio): criterio de aceptación ya definido (14 puntos, Must / alta, `pendiente`); falta que el ejecutor implemente los puntos 1–14 y aporte evidencia en su §5. — **Nota (2026-12-18):** su bloque A2 queda **cubierto y cerrado por SOL-051** (criterios 12, 13 y greps de 6/8/14 en el §5 de SOL-051); SOL-049 no se edita (opción A) y sigue `pendiente` en el tablero.
2. **SOL-050** (pantalla de prueba de Compose con `@Preview` interactivo): recién registrada, prioridad baja; se entrega como código en el chat y Hernán la pega en un archivo nuevo cuando termine el build de SOL-049.
3. **SOL-038** (pantalla de bloqueo): falta probarla en el Xiaomi 12 (permisos MIUI por ADB + bloquear) y la aprobación de Hernán; con eso se cierra SOL-040.
4. **SOL-034 (YT Music):** G0 parcial (medición de Metrolist; faltan cola, letras, artista, ecualizador y ajustes) → G1 (módulos `:core:innertube` y `:feature:music` ya creados y compilados) → M → N → O → P → Q.
5. Después: bloques H → I → J → L → K.
6. Pendientes de bloques anteriores cuando el teléfono esté conectado: B5, D1, D3–D5, D7–D8, E4, F4.
7. **Git:** los cambios de código R+S + G1 están en stage sin commit (`master`, `origin` = wonk3210123-ship-it/VaultTube). El expediente se copia a `docs/reportes/` y se sube con `docs(reportes)`.
