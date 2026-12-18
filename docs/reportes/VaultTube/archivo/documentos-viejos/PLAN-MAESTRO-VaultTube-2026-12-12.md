# VaultTube — Plan maestro por bloques

**Creado:** 2026-12-12 · **Origen:** SOL-2026-12-12-023 (YouTube, reproductor, Shorts, YT Music)
**Regla de cierre:** valida el agente (compila + instala + verificado en el Xiaomi 12 + evidencia
en el expediente). Hernán avisa si algo sigue igual y se reabre.
**Cadencia:** un bloque completo = una compilación release + instalación + captura.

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

- [ ] A1. Panel de filtros avanzados (origen / calidad / duración) aplicado en `HomeScreen`.
- [ ] A2. Flecha de descarga con estado (descargar → progreso → check) por pista.
- [ ] A3. Indicador de reproducción: título coral + ecualizador animado en la carátula.
- [ ] A4. Compilación + instalación + captura del bloque.

## Bloque B — Reproductor único (audio + vídeo)

- [ ] B1. `VideoPlayerScreen` montado sobre `PlayerSkinBody`; fuera la duplicación de controles.
- [ ] B2. Píldora Audio|Vídeo real sin navegar de pantalla (Solo audio = piel con carátula).
- [ ] B3. CC, calidad, PiP, candado y ⋮ dentro de la piel; gestos conservados.
- [ ] B4. Barra inferior de VaultTube visible fuera de pantalla completa.
- [ ] B5. Compilación + instalación + prueba vertical/horizontal.

## Bloque C — YouTube: feed

- [ ] C1. Cabecera alineada a la referencia (descargas, campana, buscar, filtros, ajustes, R).
- [ ] C2. Subpestañas Inicio · Shorts · Suscripciones · Historial con indicador coral.
- [ ] C3. Chips de filtro con scroll (Todo, Música, En vivo, Cortos, Descargados, Gaming…).
- [ ] C4. Tarjetas 16:9 con duración, título 2 líneas, canal · vistas y 3 acciones rápidas.
- [ ] C5. Scroll infinito: lotes de 15–20, prefetch, anti-duplicados, spinner y Reintentar.
- [ ] C6. Compilación + instalación + captura del bloque.

## Bloque D — YouTube: reproductor

- [ ] D1. Cabecera: atrás, título 2 líneas, canal · vistas · fecha, Cast, CC, calidad, PiP, ⋮.
- [ ] D2. 16:9 con resolución, CC, play coral, anterior/siguiente, fullscreen, candado y scrubber.
- [ ] D3. Ficha con canal, suscriptores y Suscribirse.
- [ ] D4. Me gusta/No me gusta con contador, comentarios y píldoras Descargar · Compartir ·
      Guardar · Recortar · Solo audio.
- [ ] D5. Comentarios reales (`next` de InnerTube) y recomendados con scroll infinito.
- [ ] D6. Compilación + instalación + captura del bloque.

## Bloque E — Ventana flotante de vídeo

- [ ] E1. Mini ventana arrastrable dentro de la app con vídeo vivo, play/pausa, expandir y cerrar.
- [ ] E2. PiP del sistema al salir de la app y restauración al volver.
- [ ] E3. Coordinación con el reproductor de audio (nunca dos fuentes sonando).
- [ ] E4. Compilación + instalación + prueba fuera de la app.

## Bloque F — Shorts

- [ ] F1. Cabecera limpia (< · Shorts · Para ti/Siguiendo · Buscar · Cast · ⋮).
- [ ] F2. Rail derecho completo y tarjeta inferior translúcida con scrubber.
- [ ] F3. Precarga N-1/N/N+1, transición spring/snap y microanimaciones.
- [ ] F4. Compilación + instalación + captura del bloque.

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

## Bloque I — Descargas completas

- [ ] I1. Hoja previa: tipo, calidad, peso estimado y velocidad.
- [ ] I2. Cola con progreso, pausa/reanudación y reintento con red inestable.
- [ ] I3. Reanudación tras cerrar la app.
- [ ] I4. Pulido visual y accesos desde biblioteca, YouTube y Mi Música.
- [ ] I5. Compilación + instalación + captura del bloque.

## Bloque J — Onboarding con vista previa real

- [ ] J1. Tema con preview de reproductor, biblioteca, YouTube y YT Music.
- [ ] J2. Colores de acento, icono y tamaño de fuente desde el onboarding.
- [ ] J3. Previews de carátula, controles y barra de progreso.
- [ ] J4. Sugerencias al escribir artistas.
- [ ] J5. Compilación + instalación + captura del bloque.

## Bloque K — Cierres de expediente

- [ ] K1. Cerrar SOL-001, SOL-003, SOL-004 y SOL-006 con evidencia en dispositivo.
- [ ] K2. Sincronizar `docs/reportes/` y commit `docs(reportes): …`.

---

## Orden

A → B → C → D → E → F → G → H → I → J → K
