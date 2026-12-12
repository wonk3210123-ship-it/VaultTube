# VaultTube — Plan maestro por bloques

**Creado:** 2026-12-12 · **Origen:** SOL-2026-12-12-023 (YouTube, reproductor, Shorts, YT Music)
**Regla de cierre:** valida el agente (compila + instala + verificado en el Xiaomi 12 + evidencia
en el expediente). Hernán avisa si algo sigue igual y se reabre.
**Cadencia:** un bloque completo = una compilación release + instalación + captura.

---

## Estado por bloque

**Actualizado:** 2026-12-12 18:30 · Las pruebas en el teléfono se hacen al terminar todos los
bloques (decisión de Hernán). **Commit con A–D: `e0dfac5` (push a `origin`, 18:26).**

| Bloque | Contenido | Hecho | Pendiente |
|---|---|---|---|
| A | Biblioteca (SOL-022) | A1, A2 (check), A3, A4 (instalado 18:26 + captura) | Aprobación de Hernán |
| B | Reproductor único | B1, B2, B3, B4 | B5: prueba vertical/horizontal |
| C | YouTube: feed | C1, C2, C3, C4, C5, C6 (release 18:03) | Prueba en el teléfono |
| D | YouTube: reproductor | D2, D6 (release 18:23); D1/D3/D4/D5 parciales | Cast, suscriptores, Descargar/Recortar, paginación y relacionados clicables |
| E | Ventana flotante de vídeo | — | E1–E4 |
| F | Shorts | — | F1–F4 |
| G | YouTube Music / Descubrir | — | G1–G5 |
| H | Mi Música por secciones | — | H1–H4 |
| I | Descargas completas | — | I1–I5 |
| J | Onboarding con vista previa | — | J1–J5 |
| K | Cierres de expediente | — | K1–K2 |

**Bloque en curso:** D — YouTube: reproductor (D2 y D6 hechos; D1, D3, D4 y D5 parciales).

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
- [ ] B5. Compilación release + prueba vertical/horizontal. **Release compilada a las 17:44.**
      Prueba diferida al cierre por decisión de Hernán.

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

**Pendiente inmediato:** probar B5 (vertical/horizontal), C6 y D6 en el teléfono y seguir con el
Bloque E.

**Detectado en la captura:** algunos títulos muestran entidades HTML sin limpiar
(«eat. Arcangel &amp; Wisin)»). Anotado para la pasada de metadatos.
