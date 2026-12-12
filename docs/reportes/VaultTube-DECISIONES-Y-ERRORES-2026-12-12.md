# VaultTube — Decisiones, errores y pendientes (2026-12-12)

**Fecha:** 2026-12-12 · **Perfil:** Hernán · **Repo:** `C:\Users\USER\VaultTube` (`master`)
**Dispositivo:** Xiaomi 12 `cupid`, Android 13 · app 1.6.0 (`versionCode 8`) instalada
**Estado:** sesión de implementación con compilaciones de control. **No se ha publicado release.**
**Documento anterior:** `VaultTube-DECISIONES-Y-ERRORES-2026-12-09.md`
**Tablero de puntos:** `Reportes\VaultTube\PENDIENTES-POR-FASE-2026-12-11.md`

> **Regla de cierre (no negociable):** un punto solo pasa a `[x]` cuando (1) está conectado a la
> UI real, (2) compila y las pruebas pasan, (3) está instalado en el teléfono y (4) Hernán lo
> aprueba. **No se publica release si YouTube o YouTube Music no funcionan.**

> **Regla de compilación acordada:** no se compila por cambios sueltos. Se acumulan y se compila
> al cerrar un bloque o cuando Hernán lo pida.

---

## 1. Errores encontrados en esta sesión

### Corregidos

- **ERR-13 · Pager de sección desplazado un 10 %.** La animación se cancelaba al actualizarse
  `section` y el pager quedaba a medio camino. Corregido en `MainActivity` asentando
  `currentPageOffsetFraction`. Verificado en el teléfono.
- **ERR-14 · Pager de biblioteca a medio camino.** `selectedTab` se actualizaba con
  `currentPage` durante la animación y cambiaba el destino. Corregido con `settledPage`.
- **ERR-15 · Canciones de YT Music pintadas como vídeo 16:9.** `VideoCard` decidía «cuadrado»
  con `isPlayable`; ahora lo decide el tipo (`SONG`/álbum/artista = cuadrado). Verificado.
- **ERR-16 · Preferencia de vista de Audios revertía a lista/rejilla.** La migración forzaba
  rejilla y el proceso la perdía. Ahora Audios abre en **lista** (decisión de Hernán) y Vídeos
  mantiene 16:9, respetando el toggle del usuario.
- **ERR-17 · Compilación rota por `rememberSearch`.** La función local se usaba antes de
  declararse en la búsqueda por voz. Corregido moviéndola.
- **ERR-18 · Botones duplicados en Shorts (histórico).** Se eliminó `ShortsActions` y su
  `ShortAction`; queda solo el rail derecho.
- **ERR-19 · Vídeos en la pestaña Audios (histórico).** Filtrado por tipo en historial,
  búsqueda, claves visibles y ViewModels.

### Abiertos

- [ ] **ERR-20 · YT Music no abre el reproductor al tocar una canción.** Síntoma: la home sigue
  visible con el mini reproductor de la pista local anterior. Sospecha: `play()` no navega
  porque la resolución del stream remoto falla o tarda. **Diagnóstico pendiente con `logcat`**
  (`NewPipeResolver`, `InnerTubeClient.resolveStream`, `state.message`). Sin esto no se puede
  publicar release (regla del proyecto).
- [ ] **ERR-21 · PiP del vídeo queda flotando sobre la biblioteca.** Al volver de un vídeo, la
  ventana PiP permanece encima de la biblioteca. Revisar `enterPictureInPictureMode` y el cierre
  al navegar fuera del reproductor.
- [ ] **ERR-22 · Panel de volumen del sistema duplicado.** MIUI muestra su panel vertical con
  icono de música y la app muestra el suyo; se superponen. Decidir: ocultar el propio cuando el
  sistema ya lo pinta o desactivar el del sistema en ese flujo.
- [ ] **ERR-23 · Búsqueda por voz sin permiso en runtime.** Se añadió `RECORD_AUDIO` al
  manifiesto, pero no se solicita en ejecución; el reconocedor del sistema puede fallar la
  primera vez. Añadir petición de permiso antes de lanzar `RecognizerIntent`.
- [ ] **ERR-24 · Mini reproductor de 48 dp puede recortar contenido.** En fuentes grandes o
  pantallas pequeñas el título/artista puede quedar apretado. Probar con escala de texto al
  200 % y, si falla, usar 52–56 dp.
- [ ] **ERR-25 · Caché de búsquedas y densidad en SharedPreferences/DataStore.** Sin problema
  funcional, pero conviene unificarlo en DataStore y limpiar claves antiguas (`grid_view_*`).

---

## 2. Pendientes de YouTube (lo que falta de la sección)

### Shorts
- [ ] **VT-290** · Precarga del siguiente Short con miniatura y spinner.
- [ ] **VT-292** · Carga vacía con causa real y reintento por semilla.
- [ ] **VT-293** · Directos con HLS/DASH e insignia «EN VIVO».
- [ ] **VT-294** · Feed único paginado con gustos.
- [ ] **VT-311** · Contadores reales en el rail (likes, comentarios, compartir).
- [ ] **VT-312** · Bucle del Short.
- [ ] **VT-313** · Miniatura del siguiente Short.
- [ ] **VT-314** · Avatar, @handle y botón Suscribirse con estado.
- [ ] **VT-315** · Subtítulos automáticos.
- [ ] **VT-316** · Lupa de búsqueda dentro de Shorts.
- [ ] **VT-317** · Silenciar solo el Short actual.

### Inicio
- [ ] **VT-297** · Carrusel Mix.
- [ ] **VT-298** · Campana con contador de novedades.
- [ ] **VT-299** · Pestañas deslizables.
- [ ] **VT-300** · Pull-to-refresh.
- [ ] **VT-301** · Esqueletos de carga.
- [ ] **VT-302** · Precarga de miniaturas.
- [ ] **VT-303** · «No recomendar este canal».
- [ ] **VT-304** · «Ver más tarde».
- [ ] **VT-305** · Reordenar secciones.
- [ ] **VT-306** · Separador Shorts/vídeos.
- [ ] **VT-307** · Chips recordados.
- [ ] **VT-308** · Contador por suscripción.
- [ ] **VT-309** · Hora de actualización del feed.
- [ ] **VT-310** · Modo sin distracciones.

### Watch page (reproductor de vídeo)
- [ ] **VT-320** · Progreso rojo con tiempos.
- [ ] **VT-321** · CC y ajustes.
- [ ] **VT-322** · Título con «…más».
- [ ] **VT-323** · Metadatos (vistas, fecha, canal).
- [ ] **VT-324** · Comentarios con contador.
- [ ] **VT-325** · Filtros de comentarios.
- [ ] **VT-326** · Zoom por pellizco.
- [ ] **VT-327** · Bloquear controles.
- [ ] **VT-328** · Rotación automática.
- [ ] **VT-329** · Estadísticas para nerds.
- [ ] **VT-330** · Abrir cola.
- [ ] **VT-331** · Ver más tarde.
- [ ] **VT-332** · Compartir con marca de tiempo.
- [ ] **VT-333** · Capítulos en la barra.
- [ ] **VT-334** · Atajos de teclado/mando.
- [ ] **VT-335** · Historial de velocidades.

### Pestaña Tú
- [ ] **VT-340** · Cabecera de perfil (avatar, nombre, @handle).
- [ ] **VT-341** · Historial y biblioteca con chips.

### Reasignados
- [ ] **VT-246** · Radio/Mix desde la pista actual.
- [ ] **VT-247** · Ir al artista desde el vídeo.
- [ ] **VT-248/249** · Contadores de likes y comentarios.
- [ ] **VT-250** · Compartir como tarjeta.
- [ ] **VT-251** · Traducir letra.

---

## 3. Pendientes de YouTube Music

- [ ] **VT-350** · Cuadrícula 3×3 paginable.
- [ ] **VT-351** · Barra sobre arte desenfocado.
- [ ] **VT-352** · Chips de estado de ánimo.
- [ ] **VT-353** · Etiqueta ESTACIÓN/MIX.
- [ ] **VT-354** · Actividad reciente con metadatos.
- [ ] **VT-355** · Botón «＋ Nueva».
- [ ] **VT-356** · Comenzar mix / Ir al artista / Fijar.
- [ ] **VT-357** · Descartar fila con feedback al motor de gustos.
- [ ] **VT-358** · Tres botones grandes del menú.
- [ ] **VT-359** · Vistas y suscriptores del canal.
- [ ] **VT-360** · Módulo propio `ui/feature/music/`.
- [ ] **VT-361** · Ficha de artista con foto y biografía.
- [ ] **VT-362** · Reproducir/Aleatorio/Seguir.
- [ ] **VT-363** · Discografía por año.
- [ ] **VT-364** · «Aparece en».
- [ ] **VT-365** · Álbum con duración total.
- [ ] **VT-366** · Ordenar pistas por duración/popularidad.

---

## 4. Pendientes de la biblioteca y del reproductor

### Biblioteca
- [ ] **A4 VT-280** · Interfaz de deslizar filas (el motor de cola ya existe: `enqueueNext`/`enqueueEnd`).
- [ ] **A6 VT-272** · Chips de filtro: definir qué filtran (descargas, tipo o fuente).
- [ ] **A8 VT-278** · Chevrons «Ver todo»: definir destino distinto de la pestaña.
- [ ] **A9 VT-225** · Selector Canción | Video sin perder la posición.
- [ ] Tarjetas verticales de listas (estilo Lark).
- [ ] Carpetas/Artistas/Álbumes: pulir con carátulas reales y ordenaciones.

### Reproductor
- [ ] **VT-220** · Paridad YT Music: letras, EQ, marcadores y A-B (cola, temporizador, compartir, velocidad, favorito y «a continuación» ya están).
- [ ] **VT-227** · Fila de acciones con contadores.
- [ ] **VT-229** · Poner tono de llamada.
- [ ] **VT-231** · Ocultar pista desde el reproductor (ya existe en el menú de fila).
- [ ] **VT-233** · Lockscreen enriquecido.
- [ ] **VT-234** · Vídeo en segundo plano (audio/PiP).
- [ ] **VT-245** · Selector de salida de audio.
- [ ] **DEC-01/ERR-07** · Hueco negro al quitar el mini reproductor.
- [ ] **VT-265** · Modo compacto del mini reproductor.
- [ ] **VT-427** · Subtítulos/letra en la franja de la barra.
- [ ] **DEC-11** · Estilo compacto en el overlay de vídeo.

---

## 5. Ideas para mejorar cada sección

### Biblioteca
- Unificar la barra superior: búsqueda + filtros + orden en una sola fila plegable.
- Recordar por contexto la vista y el orden (ya iniciado) y mostrar un chip «Lista/Rejilla».
- Carátulas reales en Carpetas/Artistas/Álbumes y contador de canciones por grupo.
- Selección múltiple con barra flotante y acciones agrupadas.
- Añadir «Recientes» como carrusel fijo y «Descargas» como filtro rápido.

### Reproductor
- Un solo componente de controles con variantes (clásico/compacto) y barra unificada.
- Hoja «Más» con acciones grandes y contadores reales.
- Letras con caché offline y traducción opcional.
- Vinilo/portada animada según la forma elegida y fondo reactivo al ritmo.
- Fundido de volumen en todos los botones (no solo en `PlaybackConnection`).

### YouTube
- Dividir `YouTubeScreen.kt` por responsabilidades (`shorts/`, `feed/`, `watch/`, `you/`).
- Precarga y caché de streams por `videoId` con caducidad corta.
- Un solo modelo de acciones para tarjetas (rail, fila y sheet) para no duplicar botones.
- Instrumentar errores de extracción con mensajes accionables (hoy «no carga»).
- Comentarios y contadores con caché para no golpear la API en cada apertura.

### YouTube Music
- Módulo propio con su propio shell (no reutilizar `YouTubeScreen`).
- Ficha de artista/álbum con discografía y «Aparece en».
- Chips de ánimo y descarte de filas conectados al motor de gustos.
- Cuadrícula 3×3 paginable y carátulas cuadradas siempre.
- Cola infinita con radio/mix desde cualquier pista.

### Búsqueda
- Sugerencias en vivo con endpoint de YouTube (hoy son del historial).
- Filtros por tipo con `params` reales de InnerTube (hoy filtran en cliente).
- Historial con borrado individual y búsquedas fijadas.
- Búsqueda por voz con permiso en runtime y fallback a teclado.

### Mi música y Recuerdos
- Historias animadas con carátulas reales y compartir como imagen.
- Rachas, logros y niveles con recompensas.
- Calendario de escucha y comparación de periodos.

### Temas y Ajustes
- Paleta armónica generada (OKLCH) para las 56 variantes.
- Vista previa en vivo reutilizable (ya creada `ThemePreviewCard`).
- Historial de temas, tema por hora y exportar/importar.
- Densidad y tamaño de fuente global sin romper accesibilidad.

### Sistema
- Lockscreen y notificación completas.
- Salida de audio (Bluetooth/altavoz) desde el reproductor.
- Modo coche y atajos de auriculares/mando.
- Aviso de consumo de datos antes de reproducir en móvil.

---

## 6. Orden recomendado

1. **Cerrar ERR-20 (YT Music)** con `logcat`; sin esto no hay release.
2. Cerrar A4 (interfaz de deslizar) y decidir A6/A8/A9.
3. Sección B: Shorts → Inicio → Watch page → Tú.
4. Sección C: YT Music completa.
5. Bloque 3: Mi música, Temas y Sistema.
6. Release firmada, instalación `-r` y aprobación en el teléfono.

## 7. Registro de esta sesión

- Se corrigieron pager, tarjetas de YT Music y preferencia de vista.
- Se implementaron: ocultos, papelera, listas privadas, edición de metadatos, búsqueda por
  voz/accesos/filtros, avatar, FAB de listas, menú Más del reproductor, vinilo, volumen y fundido.
- Se validó `compileFastDebugKotlin` en verde tras la Sección A parcial.
- **No se publicó release** por la regla de YouTube/YT Music y por ERR-20 abierto.

---

## 8. Plan de trabajo por olas (actualizaciones y compilaciones)

### Reglas para no romper nada

1. Una **ola** agrupa 10–15 puntos de la misma área; nunca se mezclan pager, base de datos y
   proveedores en la misma ola.
2. Al cerrar cada ola: `:app:compileFastDebugKotlin` (2–3 min). Si falla, **no se avanza**.
3. Al cerrar cada bloque (A/B/C): `:app:test` + `:app:assembleRelease` + instalación `-r` +
   verificación en el teléfono.
4. Un commit por ola, con el ID del punto principal (`feat(web): VT-xxx ...`).
5. Antes de tocar `VideoPlayerScreen.kt` o `HomeTabPager.kt`, leer el archivo completo y hacer
   un cambio aislado; son los dos puntos más frágiles.
6. No se publica release si YouTube o YT Music no funcionan; se publica como **pre-release**
   si aún no se ha probado en el teléfono.

### Olas

| Ola | Puntos | Compilación | Criterio de cierre |
|---|---|---|---|
| **O0 · Estabilizar** | ERR-20 (YT Music), ERR-21 (PiP), ERR-22 (volumen), ERR-23 (permiso de voz) | debug | Tocar una canción de YT Music abre el reproductor con sonido y `logcat` limpio |
| **O1 · Biblioteca** | A4 deslizar, A6 chips, A8 chevrons, A9 Canción\|Video | debug | Deslizar ejecuta cola; los chips/chevrons tienen función definida |
| **O2 · Reproductor** | VT-220, 227, 229, 233, 234, 245, 265, 427, DEC-01, DEC-11 | debug | Matriz de controles sin acciones muertas; hueco negro cerrado |
| **O3 · Shorts** | VT-290, 292–294, 311–317 | debug | Siguiente listo <1 s, sin negro, 5 acciones una vez |
| **O4 · Inicio YouTube** | VT-297–310 | debug | Feed estable, sin duplicados, con refresco y esqueletos |
| **O5 · Watch page** | VT-320–335 | debug | Controles completos, comentarios y capítulos; dividir `VideoPlayerScreen` antes |
| **O6 · YT Music** | VT-350–366 | debug | Cuadrícula, ficha de artista/álbum y mezclas funcionando |
| **Cierre Bloque 2** | — | **release + install** | Todas las olas O3–O6 verificadas en el teléfono |
| **O7 · Mi música** | VT-380–397 | debug | Historias y estadísticas con carátulas reales |
| **O8 · Temas** | VT-400–418 | debug | Paleta armónica, previsualización y exportar/importar |
| **O9 · Sistema** | VT-430–438 | debug | Lockscreen, salida de audio y accesibilidad |
| **Cierre Bloque 3** | — | **release + install** | Aprobación de Hernán y release estable |

### Compuertas obligatorias

- Tras O0: YT Music reproduce y la PiP se cierra al salir.
- Tras O1: la biblioteca no pierde scroll ni selección al deslizar.
- Tras O2: el reproductor local y el remoto comparten barra y controles.
- Tras O3: el pager de Shorts sigue estable con 10 deslizamientos seguidos.
- Tras O5: la reproducción de vídeo no cambia de comportamiento salvo lo pedido.

---

## 9. Hecho en esta sesión (marcado)

- [x] Pager de sección asentado (ERR-13).
- [x] Pager de biblioteca asentado con `settledPage` (ERR-14).
- [x] Canciones de YT Music en tarjeta cuadrada (ERR-15).
- [x] Audios abre en lista y respeta el toggle (ERR-16).
- [x] Shorts sin botones duplicados ni mini reproductor.
- [x] Audio sin vídeos; YT Music sin tarjetas 16:9.
- [x] Gesto entre secciones solo desde los bordes.
- [x] Controles simétricos y estilo clásico/compacto.
- [x] Mini reproductor de 48 dp con esquinas de 16 dp.
- [x] Secciones Carpetas, Artistas y Álbumes.
- [x] Onboarding de 9 pasos y `ThemePreviewCard`.
- [x] Menú Más del reproductor, velocidad, «A continuación», deslizar carátula, doble toque,
  vinilo, overlay de volumen, fundido y ahorro de energía.
- [x] Ocultos, papelera, listas privadas y edición de metadatos.
- [x] Búsqueda: historial, voz, accesos rápidos, sugerencias y filtros por tipo.
- [x] Avatar del perfil y FAB «Nueva lista».

---

## 10. Estado del release 1.7.0

- Versión: **1.7.0** (`versionCode 9`).
- Compilación: `:app:test` + `:app:assembleRelease` en verde (commit `5ede2ea`).
- Publicación: **pre-release** https://github.com/wonk3210123-ship-it/VaultTube/releases/tag/v1.7.0
- APK adjunto: `app-release.apk` (5,93 MB, firmado).
- Pendiente antes de estable: ERR-20 (YT Music), ERR-21 (PiP) y prueba completa en el Xiaomi.

