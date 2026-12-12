# Reportes — VaultTube

**Última actualización:** 2026-12-12
**Repo:** `C:\Users\USER\VaultTube` · **Rama:** `master`
**App de prueba:** Xiaomi 12 `cupid`, Android 13 · 1.6.0 (`versionCode 8`)
**Pendientes por fase:** `PENDIENTES-POR-FASE-2026-12-11.md` · 177 puntos con casilla para marcar.

## Resumen

| Estado | Cantidad |
|---|---|
| pendiente | 27 |
| en-curso | 4 |
| hecho | 0 |
| bloqueado | 0 |
| descartado | 0 |

> Migración inicial desde `Desktop\HERNAN\VaultTube-DECISIONES-Y-ERRORES-2026-12-09.md`
> (14 decisiones DEC, 12 errores ERR y 1 estudio visual). El documento original se conserva
> como referencia; el expediente es ahora la fuente de verdad.

## Solicitudes

| ID | Fecha | Prioridad | Estado | Resumen | Archivo |
|---|---|---|---|---|---|
| SOL-2026-12-09-001 | 2026-12-09 | máxima / Must | pendiente | Shorts sin botones duplicados | `solicitudes/2026-12-09-001.md` |
| SOL-2026-12-09-002 | 2026-12-09 | máxima / Must | pendiente | Cero vídeos en la pestaña Audio | `solicitudes/2026-12-09-002.md` |
| SOL-2026-12-09-003 | 2026-12-09 | máxima / Must | pendiente | YouTube Music solo música, cero vídeos | `solicitudes/2026-12-09-003.md` |
| SOL-2026-12-09-004 | 2026-12-09 | máxima / Must | pendiente | Mini reproductor no aparece en Shorts | `solicitudes/2026-12-09-004.md` |
| SOL-2026-12-09-005 | 2026-12-09 | máxima / Must | pendiente | Cambio de sección solo desde los bordes | `solicitudes/2026-12-09-005.md` |
| SOL-2026-12-09-006 | 2026-12-09 | máxima / Must | pendiente | Controles del reproductor de música simétricos | `solicitudes/2026-12-09-006.md` |
| SOL-2026-12-09-007 | 2026-12-09 | máxima / Must | pendiente | Shorts: negro, carga lenta y audio desincronizado | `solicitudes/2026-12-09-007.md` |
| SOL-2026-12-09-008 | 2026-12-09 | alta / Should | pendiente | Vídeos largos de YouTube inmediatos y completos | `solicitudes/2026-12-09-008.md` |
| SOL-2026-12-09-009 | 2026-12-09 | media-alta / Should | pendiente | Shorts: animación al subir | `solicitudes/2026-12-09-009.md` |
| SOL-2026-12-09-010 | 2026-12-09 | alta / Should | pendiente | Confirmación visual de cada acción en Shorts | `solicitudes/2026-12-09-010.md` |
| SOL-2026-12-09-011 | 2026-12-09 | alta / Must | pendiente | Hueco negro al quitar el mini reproductor | `solicitudes/2026-12-09-011.md` |
| SOL-2026-12-09-012 | 2026-12-09 | alta / Must | pendiente | Lista del reproductor más amplia y con más canciones | `solicitudes/2026-12-09-012.md` |
| SOL-2026-12-09-013 | 2026-12-09 | media-alta / Should | pendiente | Controles del reproductor configurables | `solicitudes/2026-12-09-013.md` |
| SOL-2026-12-09-014 | 2026-12-09 | alta / Should | pendiente | Control de reproductor súper completo (como Lark) | `solicitudes/2026-12-09-014.md` |
| SOL-2026-12-09-015 | 2026-12-09 | alta / Should | pendiente | Miniaturas vacías en la pestaña Videos | `solicitudes/2026-12-09-015.md` |
| SOL-2026-12-09-016 | 2026-12-09 | alta / Must | pendiente | Biblioteca: igualar estructura y medidas a Lark (colores propios) | `solicitudes/2026-12-09-016.md` |
| SOL-2026-12-11-017 | 2026-12-11 | pendiente de definir / MoSCoW: pendiente | pendiente | Reproductor: iniciar trabajo en la sección Reproductor | `solicitudes/2026-12-11-017.md` |
| SOL-2026-12-11-018 | 2026-12-11 | máxima / Must | pendiente | Resolver todo el documento de decisiones y errores | `solicitudes/2026-12-11-018.md` |
| SOL-2026-12-12-020 | 2026-12-12 | máxima / Must | pendiente | Reproductor: 3 temas con vista previa + paquete de correcciones (Shorts, YT Music, Mi Música, biblioteca solo música, descargas, onboarding) | `solicitudes/2026-12-12-020.md` |
| SOL-2026-12-12-019 | 2026-12-12 | pendiente de definir / MoSCoW: pendiente | pendiente | Trabajar hoy todo el reporte abierto | `solicitudes/2026-12-12-019.md` |

## Estudios

| ID | Fecha | Tema | Archivo |
|---|---|---|---|
| INV-2026-12-09-001 | 2026-12-09 | Estudio visual VaultTube vs Lark Player (medido en el teléfono) | `estudios/2026-12-09-inv-001.md` |

## Bloqueos activos

| ID | Qué falta | Quién desbloquea |
|---|---|---|
| — | Ninguno registrado | — |

## Próximo paso

1. Instalar `app-release.apk` (12:48 del 2026-12-12) cuando el teléfono vuelva a estar conectado y
   validar el bloque: SOL-002, SOL-005 y SOL-007.
2. Validar las pieles Glass / Editorial / Swiss y la píldora Audio | Vídeo (SOL-2026-12-12-020).
3. Decidir qué hacer con el botón de repetir: la fila secundaria ya tiene el botón combinado que
   recorre aleatorio → repetir todo → repetir una → off; añadir otro duplicaría la acción.
4. Pulir SOL-003: `musicOnlyItems()` no filtra `SHORT` y `parseMusicRenderer` puede etiquetar un
   vídeo musical como canción.
5. Siguientes frentes de SOL-020: Shorts (botones abajo y precarga), YT Music, Mi Música,
   descargas y onboarding con sugerencias en vivo.
