# VaultTube — Backlog de reconstrucción

> Inventario de todo lo observado en **Lark Player**, **YouTube Music 9.47.52** y
> **YouTube 21.47.483**, más las mejoras acordadas con Hernán.
> Cada ítem tiene ID, sección de origen y **fase de reconstrucción**.
> Estado: `Nueva` · `En curso` · `Hecha` · `Bloqueada`.

Regla: al terminar cada ítem → entrada en `CHANGELOG.md`,
`docs/00-MEMORIA-EFICIENTE.md`, commit y push a `master`. Sin compilar en esta PC.

## Orden de ejecución por dependencias (fuente de verdad)

Las fases de este archivo son **agrupaciones temáticas del inventario**. El **orden en
que se ejecutan** está en `docs/PLAN-IMPLEMENTACION-POR-MEJORA.md` y es:

```
0 Cimientos → 1 Identidad visual → 2 Navegación → 3 Preferencias+onboarding
→ 4 Reproductor → 5 Mini → 6 Volumen/favoritos/EQ → 7 Biblioteca → 8 YouTube
→ 9 YT Music → 10 Búsqueda → 11 Mi música → 12 Barras → 13 Temas avanzados → 14 Sistema
```

Correspondencia entre las fases temáticas de abajo y el orden real:

| Fase temática (este archivo) | Va en el orden real en |
|---|---|
| FASE 0 — Cimientos | **0** |
| FASE 1 — Reproductor | **4** (su modelo de datos va en **3**) |
| FASE 2 — Mini reproductor | **5** |
| FASE 3 — Biblioteca | **7** |
| FASE 4 — YouTube | **8** |
| FASE 5 — YouTube Music | **9** |
| FASE 6 — Búsqueda | **10** |
| FASE 7 — Mi música | **11** |
| FASE 8 — Temas y Ajustes | **1** (paleta base) y **13** (avanzados) |
| FASE 9 — Barras y subtítulos | **12** (el modelo de datos en **3**) |
| FASE 10 — Sistema y accesibilidad | **14** |
| FASE 11 — Navegación y apariencia | se descompone entre **2**, **3** y **6** |
| FASE 12 — Identidad visual | **1** |

---

## FASE 0 — Cimientos técnicos (hacer antes de cualquier UI)

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-200 | Reproducción en segundo plano: quitar `stopSelf()` de `onTaskRemoved`, `START_STICKY` | Diagnóstico propio | **Hecha** |
| VT-201 | `player.setWakeMode(C.WAKE_MODE_NETWORK)` + permiso `WAKE_LOCK` | Diagnóstico propio | **Hecha** |
| VT-202 | `WifiLock` para streams de YouTube con pantalla apagada | Diagnóstico propio | **Hecha** (cubierto por `WAKE_MODE_NETWORK`) |
| VT-203 | Guardar/restaurar cola completa al morir el proceso | Diagnóstico propio | **Hecha** |
| VT-204 | Componente único `MusicPlayerControls` (play centrado ±2 px, insets) | M-09 | **Hecha** |
| VT-205 | `SeekBarStyle` tipado en vez de `String`; selector en Ajustes | M-04 | **Hecha** (enum y setter; selector visual en fase 9) |
| VT-206 | `PlayStat` guarda `artworkUri` y `albumId` (migración Room 16→17) | M-16 | **Hecha** |
| VT-207 | `MediaSortOrder`: A-Z y duración ya existían; añadido "más reproducido" | M-12 | **Hecha** |
| VT-208 | Foco de audio configurable + gapless (`setPauseAtEndOfMediaItems(false)`) | M-12 | **Hecha** |
| VT-209 | Guía de batería del fabricante ("Evitar que se detenga") | M-17 | **Hecha** |
| VT-210 | Dividir `YouTubeScreen.kt`: 22 funciones a `internal`; traslado físico en fase 8 | M-07 | **Hecha** (parcial) |
| VT-211 | Tokens de diseño: `heroNumber`, `posterTitle`, `chapterTag`; tríada en fase 11 | M-14/M-15 | **Hecha** |

---

## FASE 1 — Reproductor de música (local y YT Music unificados)

Ver M-09, M-10, M-11, M-20.

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-220 | Paridad total YT Music ↔ local: cola, Más, letras, velocidad, EQ, marcadores, A-B, temporizador | M-09.1 | Nueva |
| VT-221 | Solo 3 botones en fila principal; utilidades en fila secundaria (EQ · Letras · Aleatorio) | M-10 | Nueva |
| VT-222 | Refuerzo de volumen visible 0–300 % con aviso al pasar de 100 % | M-11 | Nueva |
| VT-223 | Corazón de favorito en el reproductor | M-10 | Nueva |
| VT-224 | Menú con 3 botones grandes + acciones (estilo YouTube Music) | M-18 | Nueva |
| VT-225 | Selector "Canción \| Video" en el reproductor | M-18 | Nueva |
| VT-226 | "TU FILA" visible bajo los controles, abre la cola | M-18 | Nueva |
| VT-227 | Fila de acciones con contadores (me gusta, comentarios) y botón "más" | M-18 | Nueva |
| VT-228 | Editar metadatos (lápiz) desde el menú | M-10 | Nueva |
| VT-229 | Establecer como tono de llamada | M-10 | Nueva |
| VT-230 | Modo ahorro de energía en reproducción | M-10 | Nueva |
| VT-231 | Ocultar pista | M-10 | Nueva |
| VT-232 | Carátula en disco de vinilo con progreso circular | M-02 | Nueva |
| VT-233 | Lockscreen con carátula grande, tarjeta de vidrio y tiempo restante | M-01 | Nueva |
| VT-234 | Reproducir en segundo plano con audio + PiP opcional | M-20 | Nueva |

### Reproductor — 14 adicionales (Lark / YT Music)
| ID | Mejora | Estado |
|---|---|---|
| VT-240 | Fondo con carátula desenfocada a sangre | Nueva |
| VT-241 | Chip de velocidad visible bajo los controles | Nueva |
| VT-242 | "A continuación" con carátula de la siguiente pista | Nueva |
| VT-243 | Deslizar la carátula para cambiar de pista | Nueva |
| VT-244 | Doble toque en carátula = favorito | Nueva |
| VT-245 | Selector de salida de audio (altavoz/BT/auriculares) | Nueva |
| VT-246 | Botón Radio/Mix desde la pista actual | Nueva |
| VT-247 | "Ir al artista" desde el reproductor | Nueva |
| VT-248 | Contador en el botón de me gusta | Nueva |
| VT-249 | Contador en el botón de comentarios | Nueva |
| VT-250 | Compartir como tarjeta con carátula y enlace | Nueva |
| VT-251 | Traducción de la letra | Nueva |
| VT-252 | Overlay de volumen con teclas físicas | Nueva |
| VT-253 | Fundido corto al pulsar play/pausa | Nueva |

---

## FASE 2 — Mini reproductor

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-260 | Progreso fino pegado al borde inferior | Lark | Nueva |
| VT-261 | Deslizar abajo para cerrar | Lark | Nueva |
| VT-262 | Deslizar arriba para abrir el reproductor | Lark | Nueva |
| VT-263 | Aleatorio y play agrupados a la derecha | Lark | Nueva |
| VT-264 | Tocar carátula alterna transcurrido/restante | YT Music | Nueva |
| VT-265 | Modo compacto de una línea | Propio | Nueva |
| VT-266 | Rebote al cambiar de canción | Propio | Nueva |

---

## FASE 3 — Biblioteca y menú de archivos

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-270 | Quitar el carril "Tus vídeos" de la pestaña Audio | M-05 | Nueva |
| VT-271 | Lista/cuadrícula recordada por pestaña | Lark | Nueva |
| VT-272 | Chips de filtro: Descargas · Playlists · Canciones · Álbumes | YT Music | Nueva |
| VT-273 | Encabezado con avatar de perfil | YT Music | Nueva |
| VT-274 | Subtítulo con tipo y metadatos ("Playlist · 11 pistas") | YT Music | Nueva |
| VT-275 | Botón flotante "＋ Nueva" | YT Music | Nueva |
| VT-276 | Sello "Privado" en listas privadas | YT Music | Nueva |
| VT-277 | Carrusel Historial con insignia Shorts | YouTube | Nueva |
| VT-278 | Cabeceras de sección con chevron "ver todo" | YouTube | Nueva |
| VT-279 | Selección múltiple con acciones agrupadas | Lark | Nueva |
| VT-280 | Acciones al deslizar la fila | Propio | Nueva |
| VT-281 | Menú contextual con vista previa de carátula | Propio | Nueva |
| VT-282 | Archivos ocultos con lista persistente | Lark | Nueva |
| VT-283 | Papelera / eliminado recientemente con restauración | Lark | Nueva |
| VT-284 | Orden: más reproducido, A-Z, duración más larga | Lark | Nueva |

---

## FASE 4 — YouTube (sección vídeo)

Ver M-07 y M-19. **Sin publicidad** (regla del proyecto).

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-290 | Shorts: precargar el stream de la página siguiente | M-07.1 | Nueva |
| VT-291 | Shorts: eliminar los botones duplicados (rail + fila) | M-07.2 | Nueva |
| VT-292 | Shorts: reparar carga vacía y capturar el error real | M-07.3 | Nueva |
| VT-293 | Directos: HLS/DASH + insignia EN VIVO | M-07.5 | Nueva |
| VT-294 | Inicio: feed único paginado + algoritmo de gustos real | M-07.4 | Nueva |
| VT-295 | Inicio: tarjetas 16:9 con duración y metadatos en una línea | YouTube | Nueva |
| VT-296 | Inicio: fila de acciones por tarjeta (👍 💬 🔖 ⋯) | YouTube | Nueva |
| VT-297 | Inicio: carrusel "Mix" con insignia | YouTube | Nueva |
| VT-298 | Inicio: campana con contador de novedades | YouTube | Nueva |
| VT-299 | Inicio: pestañas deslizables bajo la barra | YouTube | Nueva |
| VT-300 | Inicio: pull-to-refresh con indicador propio | YouTube | Nueva |
| VT-301 | Inicio: esqueletos de carga en vez de spinner central | YouTube | Nueva |
| VT-302 | Inicio: precarga de miniaturas siguientes | YouTube | Nueva |
| VT-303 | Inicio: "No recomendar este canal" | YouTube | Nueva |
| VT-304 | Inicio: "Ver más tarde" en cabecera | YouTube | Nueva |
| VT-305 | Inicio: reordenar secciones arrastrando | YouTube | Nueva |
| VT-306 | Inicio: separador visual Shorts/vídeos | YouTube | Nueva |
| VT-307 | Inicio: chips de categoría recordados | YouTube | Nueva |
| VT-308 | Inicio: contador de vídeos nuevos por suscripción | YouTube | Nueva |
| VT-309 | Inicio: hora de última actualización del feed | YouTube | Nueva |
| VT-310 | Inicio: modo sin distracciones (solo suscripciones) | Propio | Nueva |
| VT-311 | Shorts: contadores reales en el rail | YouTube | Nueva |
| VT-312 | Shorts: bucle/remix | YouTube | Nueva |
| VT-313 | Shorts: miniatura del siguiente | YouTube | Nueva |
| VT-314 | Shorts: avatar, @handle y botón Suscribirse | YouTube | Nueva |
| VT-315 | Shorts: subtítulos automáticos con opción | YouTube | Nueva |
| VT-316 | Shorts: lupa de búsqueda | YouTube | Nueva |
| VT-317 | Shorts: silenciar solo el actual | Propio | Nueva |

### Watch page
| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-320 | Progreso rojo fino con tiempos a la izquierda | YouTube | Nueva |
| VT-321 | CC y ajustes superpuestos al tocar | YouTube | Nueva |
| VT-322 | Título a 2 líneas con "…más" | YouTube | Nueva |
| VT-323 | Metadatos: canal · me gusta · vistas · hace X | YouTube | Nueva |
| VT-324 | Caja de comentarios con contador y vista previa | YouTube | Nueva |
| VT-325 | Chips de filtro en recomendados | YouTube | Nueva |
| VT-326 | Pellizcar para hacer zoom | YouTube | Nueva |
| VT-327 | Bloquear controles (candado) | YouTube | Nueva |
| VT-328 | Rotación automática a horizontal | YouTube | Nueva |
| VT-329 | Estadísticas para nerds (resolución, bitrate, fps, códec) | YouTube | Nueva |
| VT-330 | Abrir la cola desde la watch page | YouTube | Nueva |
| VT-331 | Guardar en "Ver más tarde" | YouTube | Nueva |
| VT-332 | Compartir con marca de tiempo | YouTube | Nueva |
| VT-333 | Capítulos/secciones sobre la barra de progreso | YouTube | Nueva |
| VT-334 | Atajos de teclado y mando | YouTube | Nueva |
| VT-335 | Historial de velocidades usadas | Propio | Nueva |

### Pestaña "Tú"
| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-340 | Cabecera de perfil con avatar, nombre y @handle | YouTube | Nueva |
| VT-341 | Historial y biblioteca con chips | YouTube | Nueva |

---

## FASE 5 — YouTube Music

Ver M-08 y M-18.

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-350 | Inicio: cuadrícula 3×3 paginable con etiqueta y chevron | YT Music | Nueva |
| VT-351 | Barra superior translúcida sobre arte desenfocado | YT Music | Nueva |
| VT-352 | Chips de estado de ánimo | YT Music | Nueva |
| VT-353 | Etiqueta de sección ("ESTACIÓN") | YT Music | Nueva |
| VT-354 | Biblioteca: actividad reciente con tipo y metadatos | YT Music | Nueva |
| VT-355 | Biblioteca: botón flotante "＋ Nueva" | YT Music | Nueva |
| VT-356 | Menú: Comenzar mix · Ir al artista · Fijar en accesos | YT Music | Nueva |
| VT-357 | Menú: Descartar fila | YT Music | Nueva |
| VT-358 | Menú: Reproducir a continuación · Guardar en playlist · Compartir (3 botones) | YT Music | Nueva |
| VT-359 | Contador de vistas del canal en resultados | YT Music | Nueva |
| VT-360 | Pantalla propia de música (no reutilizar la de YouTube) | M-08 | Nueva |
| VT-361 | Fichas: artista con cabecera, foto, degradado y biografía expandible | YT Music | Nueva |
| VT-362 | Ficha de artista: Reproducir · Aleatorio · Seguir | YT Music | Nueva |
| VT-363 | Discografía en carrusel agrupada por año | YT Music | Nueva |
| VT-364 | Bloque "Aparece en" | YT Music | Nueva |
| VT-365 | Álbum: duración total y número de pistas | YT Music | Nueva |
| VT-366 | Ordenar pistas por duración o popularidad | Propio | Nueva |

---

## FASE 6 — Búsqueda

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-370 | Historial con flecha para reutilizar el término | YT Music | Nueva |
| VT-371 | Búsqueda por voz (micrófono) | YT Music | Nueva |
| VT-372 | Búsqueda por sonido | — | **Eliminada** (decisión de Hernán) |
| VT-373 | Tarjetas de acceso: Nuevos · Rankings · Estados de ánimo | YT Music | Nueva |
| VT-374 | Sugerencias en vivo mientras se escribe | Propio | Nueva |
| VT-375 | Filtros por tipo: canción, vídeo, playlist, álbum, artista | Propio | Nueva |
| VT-376 | Buscar dentro de una lista o carpeta concreta | Propio | Nueva |

---

## FASE 7 — Mi música y Recuerdos

Ver M-13, M-13.1, M-14, M-15, M-16.

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-380 | Página de portada de temporada con año dinámico | M-14 | Nueva |
| VT-381 | 10 capítulos con una idea cada uno | M-15 | Nueva |
| VT-382 | Carátulas reales en cada capítulo | M-16 | Nueva |
| VT-383 | Tríada de color extraída de la carátula, interpolada 600 ms | M-15 | Nueva |
| VT-384 | Tipografía expresiva (heroNumber, poster, chapterTag) | M-14 | Nueva |
| VT-385 | Trazo a mano alzada animado, uno por capítulo | M-15 | Nueva |
| VT-386 | Contador de fotogramas NN/10 y banda letterbox | M-15 | Nueva |
| VT-387 | Créditos finales + confeti con la tríada | M-15 | Nueva |
| VT-388 | Compartir el recuerdo como imagen 1080×1920 | M-15 | Nueva |
| VT-389 | Pausa al mantener pulsado; navegación por toque | M-15 | Nueva |
| VT-390 | Playlist automática "Top 100 del periodo" | Propio | Nueva |
| VT-391 | "Álbum del año" por minutos | Propio | Nueva |
| VT-392 | "Canción más repetida en un solo día" | Propio | Nueva |
| VT-393 | "Género que más creció" vs periodo anterior | Propio | Nueva |
| VT-394 | Calendario de escucha con intensidad de color | Propio | Nueva |
| VT-395 | Marcar un Recuerdo como favorito | Propio | Nueva |
| VT-396 | Exportar el Recuerdo como vídeo corto | Propio | Nueva |
| VT-397 | Comparar dos periodos lado a lado | Propio | Nueva |

---

## FASE 8 — Temas y Ajustes

Ver M-06 y M-17.

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-400 | Nueva paleta base moderna (sustituir el naranja Omega) | M-06 | Nueva |
| VT-401 | Esquema completo: primary, secondary, tertiary, containers, outline | M-06 | Nueva |
| VT-402 | Color de error real (dejar de reutilizar primary) | M-06 | **Hecha** |
| VT-403 | Decidir Material You por defecto | M-06 | Nueva |
| VT-404 | Vista previa EN VIVO del tema con la app real | Lark | Nueva |
| VT-405 | Carrusel de temas con la siguiente tarjeta asomando | Lark | Nueva |
| VT-406 | Fila rápida de acentos + "tema desde imagen" | Lark | Nueva |
| VT-407 | Alternar lista/cuadrícula en la galería de 45 paletas | Lark | Nueva |
| VT-408 | Historial de los últimos 5 temas | Propio | Nueva |
| VT-409 | Tema automático por hora del día | Propio | Nueva |
| VT-410 | Exportar/importar el tema como archivo | Propio | Nueva |
| VT-411 | Densidad de interfaz: compacta, normal, amplia | Propio | Nueva |
| VT-412 | Tamaño de fuente global | Propio | Nueva |
| VT-413 | Acento distinto por sección | Propio | Nueva |
| VT-414 | Pantalla de tiempo total música/vídeo con desglose | Lark | Nueva |
| VT-415 | Temporizador con resumen en la fila de Ajustes | Lark | Nueva |
| VT-416 | Sección de notificaciones dedicada | Lark | Nueva |
| VT-417 | Backup JSON exportar/importar local | Lark | Nueva |
| VT-418 | Ajustes > Sobre: versión, licencias y créditos GPL | Lark | Nueva |

---

## FASE 9 — Estilos de barra de progreso y subtítulos

Ver M-04.

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-420 | Estilo Agua | M-04 | **Hecha** (onda doble + burbujas) |
| VT-421 | Estilo Fuego | M-04 | **Hecha** (lenguas con fase propia) |
| VT-422 | Estilo Electricidad | M-04 | **Hecha** (rayo con destello) |
| VT-423 | Estilo Gases | M-04 | **Hecha** (nubes translúcidas) |
| VT-424 | Estilo Humo | M-04 | **Hecha** (hebras onduladas) |
| VT-425 | Partículas acotadas con `withFrameNanos`, freno en pausa | M-04 | **Hecha** (8/18/14 elementos fijos; tope 50 ms por fotograma) |
| VT-426 | Selector con vista previa animada | M-04 | **Hecha** (Ajustes > Reproducción) |
| VT-427 | Modo "subtítulos en la franja de la barra" | M-04 | Nueva |

---

## FASE 10 — Sistema, accesibilidad y extras

| ID | Mejora | Origen | Estado |
|---|---|---|---|
| VT-430 | "Volver al vídeo" en la notificación | Propio | Nueva |
| VT-431 | Perfiles de ecualizador por dispositivo Bluetooth | Propio | Nueva |
| VT-432 | Modo coche con botones grandes y voz | Propio | Nueva |
| VT-433 | Respetar escalado de texto del sistema | Accesibilidad | Nueva |
| VT-434 | Modo alto contraste y variante para daltonismo | Accesibilidad | Nueva |
| VT-435 | Respetar "reducir movimiento" del sistema | Accesibilidad | **Hecha** (`ui/common/ReduceMotion.kt`; mini reproductor ya no anima) |
| VT-436 | Área táctil mínima de 48 dp en todos los controles | Accesibilidad | **Hecha** (botones anteriores/siguiente del reproductor) |
| VT-437 | Descripciones de accesibilidad en carátulas e iconos | Accesibilidad | Nueva |
| VT-438 | Aviso de consumo de datos por calidad | Propio | Nueva |

---

## PENDIENTE DE RECIBIR

- **Implementación extra que Hernán considera revolucionaria** para el control de la
  interfaz. Aún no explicada. Debe reservarse un bloque propio (FASE 11) cuando se
  conozca, y puede afectar a las fases 1-10 si cambia el modelo de interacción.
