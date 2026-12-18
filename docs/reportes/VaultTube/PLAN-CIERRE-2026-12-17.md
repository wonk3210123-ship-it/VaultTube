# VaultTube — Plan de cierre de todo lo pendiente (2026-12-17)

**Origen:** SOL-2026-12-17-041 («todo lo incompleto y pendiente») y SOL-2026-12-17-043 («orden de cierre»).
**Fuente de verdad del estado:** `REPORTES.md` y las fichas de `solicitudes/`.
**Regla de cada tramo:** se agrupan los cambios, se compila una vez (daemon de Android Studio), se instala
(`adb install -r`) y se prueba en el Xiaomi 12; solo pasa a `hecho` con aprobación de Hernán.

**Lo que necesito en cada tramo:**
- Xiaomi 12 conectado por USB y desbloqueado (para `adb`).
- Android Studio abierto en `C:\Users\USER\VaultTube` (daemon caliente: el build sale en ~15 s).
- La aprobación de Hernán al cerrar cada tramo.
- Cuando haya una decisión de diseño (lo marco con «decisión»), que Hernán elija una opción.

---

## Tramo 0 — Cierres de validación sin código (ahora)

| # | Punto | ID | Qué falta | Necesito |
|---|---|---|---|---|
| 0.1 | Pantalla de bloqueo | SOL-038 → SOL-040 | probar en el Xiaomi 12 y aprobar | teléfono + OK de Hernán |
| 0.2 | SOL-032: criterios `[ ]` 5 (4 acciones de ≡+), 7 (perfilado de recomposición), 10 (casos extremos), 11 (regresión pieles/mini reproductor) | SOL-032 | verificar en teléfono | teléfono + OK |
| 0.3 | SOL-033: criterios `[ ]` 1 (vídeo apaisado en vertical), 6 (duración >1 h), 10 (bloqueo en horizontal), 12 (casos extremos), 13 (regresión YouTube/PiP) | SOL-033 | verificar en teléfono | teléfono + OK |
| 0.4 | Bloque A (4/4): aprobación; SOL-030/031: ver las previews en Android Studio | SOL-024, SOL-030, SOL-031 | aprobar | Android Studio + OK |
| 0.5 | Bloque B: B5 prueba en el teléfono; Bloque C: prueba del feed | SOL-025, SOL-026 | probar y aprobar | teléfono + OK |
| 0.6 | Cierre de SOL-041/043 cuando terminen todos los tramos | SOL-041, SOL-043 | al final | — |

## Tramo 1 — Shorts (compilar + instalar + probar + aprobar)

| Punto | ID |
|---|---|
| Shorts sin botones duplicados | SOL-001 |
| Mini reproductor no aparece en Shorts | SOL-004 |
| Shorts: negro, carga lenta y audio desincronizado | SOL-007 |
| Shorts: animación al subir | SOL-009 |
| Confirmación visual de cada acción en Shorts | SOL-010 |
| Bloque F: F4 (release y prueba) | bloque F |

## Tramo 2 — Audio, biblioteca y búsqueda

| Punto | ID |
|---|---|
| Cero vídeos en la pestaña Audio | SOL-002 |
| YouTube Music solo música, cero vídeos | SOL-003 |
| Cambio de sección solo desde los bordes | SOL-005 |
| Controles del reproductor de música simétricos | SOL-006 |
| Hueco negro al quitar el mini reproductor | SOL-011 |
| Lista del reproductor más amplia y con más canciones | SOL-012 |
| Controles del reproductor configurables (decisión) | SOL-013 |
| Miniaturas vacías en la pestaña Videos | SOL-015 |
| Biblioteca: igualar estructura y medidas a Lark (colores propios) | SOL-016 |

## Tramo 3 — Reproductor: temas y control tipo Lark

| Punto | ID |
|---|---|
| Control de reproductor súper completo (como Lark) (decisión) | SOL-014 |
| Reproductor: iniciar trabajo en la sección Reproductor | SOL-017 |
| Resolver todo el documento de decisiones y errores | SOL-018 |
| Trabajar todo el reporte abierto | SOL-019 |
| Reproductor: 3 temas con vista previa + paquete de correcciones (decisión) | SOL-020 |

## Tramo 4 — YouTube

| Punto | ID |
|---|---|
| Vídeos largos de YouTube inmediatos y completos | SOL-008 |
| Bloque D: D1 Cast, D3 suscriptores, D4 Descargar/Recortar, D5 paginación, D7–D8 | bloque D |
| Bloque E: E4 prueba de la ventana flotante | bloque E |

## Tramo 5 — SOL-028 y bloques H, I, L

| Punto | ID |
|---|---|
| Notificación multimedia (L1) y pantalla de bloqueo HUD (L4) | SOL-028 · mejora 2/3 |
| Descargas por enlace (I1–I10) | SOL-028 · mejora 4 · bloque I |
| Mi Música: H1–H4, H6–H9 (H5 hecho) | SOL-028 · mejora 5 · bloque H |
| Historias Wrapped animadas y compartir (H8–H9) | SOL-028 · mejora 6 |
| Reproductor de vídeo completo (B6–B11, D7–D8) | SOL-028 · mejora 1 |

## Tramo 6 — Onboarding y cierres

| Punto | ID |
|---|---|
| Onboarding con vista previa (J1–J5) (decisión) | bloque J |
| Cierres de expediente (K1–K2) | bloque K |
| Bug `&amp;` en títulos | pendiente |

## Tramo 7 — SOL-034 YouTube Music

1. G0: terminar la medición de Metrolist (cola, letras, artista, ecualizador, ajustes).
2. M1–M11 (inicio, búsqueda, browse, autoplaylist, álbum, artista, lista, podcast…).
3. N1–N4 (reproductor, cola, letras, ecualizador).
4. O1–O4 (biblioteca, historial, descargas, ajustes).
5. P1–P2 (cuenta con cookie aislada).
6. Q1–Q7 (estadísticas, Wrapped, Shazam, integraciones, Auto/TV, respaldo, actualizaciones).
