# VaultTube — Pendientes por fase (2026-12-11)

> **Cómo se usa:** cada punto tiene su casilla. `[ ]` = pendiente · `[x]` = listo y verificado.
> Un punto solo pasa a `[x]` cuando está conectado a la UI, compila, está instalado y Hernán lo
> aprueba en el teléfono.
> **Regla de compilación acordada:** acumular **10 o más cambios** antes de compilar.

---

## 0. Pendientes del documento de decisiones y errores (2026-12-09)

- [ ] **DEC-01 / ERR-07** · Hueco negro al quitar el mini reproductor. Falta reproducirlo con
      captura (con y sin mini reproductor) y corregir el padding/altura que lo deja.
- [ ] **DEC-11 (parte que falta)** · Aplicar el estilo clásico/compacto al overlay del
      reproductor de vídeo. Hoy solo se aplica en Reproductor y YT Music.

---

## Fase 3 — Preferencias de apariencia y onboarding

- [x] **VT-507** · Onboarding de 9 pasos (nombre, música, artistas, YouTube, tema, carátula, controles, barra y resumen).
- [x] **VT-508** · `ThemePreviewCard` reutilizable, usado en la galería y en el onboarding.
- [x] **VT-509** · Forma de la carátula (cuadrada/redondeada/circular/vinilo).
- [x] **VT-510** · Estilo de controles (clásico/compacto) aplicado en los reproductores.
- [x] **VT-511** · Acceso al ecualizador desde el panel de volumen del reproductor.
- [x] **VT-512** · Tabla `favorites` + `AnimatedHeart` conectado en el reproductor.
- [x] **VT-513** · Refuerzo de volumen hasta 300 % (motor y textos).
- [x] **VT-514** · La pestaña activa de la biblioteca se conserva al cambiar de sección (`rememberSaveable` + `SaveableStateHolder`).

---

## Fase 4 — Reproductor de música (34 puntos)

- [ ] **VT-220** · Paridad YT Music ↔ local: faltan letras, EQ, marcadores y A-B (cola, temporizador, compartir, velocidad, favorito y «a continuación» ya están).
- [x] **VT-221** · Tres botones en fila principal y utilidades en fila secundaria.
- [x] **VT-222** · Refuerzo de volumen visible 0–300 %.
- [x] **VT-223** · Corazón de favorito en la cabecera.
- [x] **VT-224** · Menú «Más» con cola, temporizador y compartir.
- [ ] **VT-225** · Selector Canción | Video sin perder la posición.
- [x] **VT-226** · Cola («TU FILA») desde el reproductor.
- [ ] **VT-227** · Fila de acciones con contadores (me gusta, comentarios, más).
- [x] **VT-228** · Editar metadatos (título/artista/álbum) desde el menú Más, con sobrescritura local persistente.
- [ ] **VT-229** · Poner tono de llamada (solo archivos locales).
- [x] **VT-230** · Modo ahorro de energía: con el ahorro del sistema activo se congelan las animaciones del fondo.
- [ ] **VT-231** · Ocultar pista (`hidden_media` + restauración).
- [x] **VT-232** · Vinilo: la carátula gira con la forma «vinilo» cuando hay reproducción.
- [ ] **VT-233** · Lockscreen enriquecido con carátula grande y 3 botones.
- [ ] **VT-234** · Vídeo en segundo plano (audio, PiP y «Volver al vídeo»).
- [x] **VT-240** · Fondo con carátula desenfocada detrás del contenido.
- [x] **VT-241** · Chip de velocidad bajo los controles.
- [x] **VT-242** · «A continuación» con el título de la siguiente pista.
- [x] **VT-243** · Deslizar la carátula para anterior/siguiente.
- [x] **VT-244** · Doble toque en la carátula = favorito.
- [ ] **VT-245** · Selector de salida de audio (Bluetooth, altavoz, auriculares).
- [ ] **VT-246** · Radio/Mix desde la pista actual.
- [ ] **VT-247** · Ir al artista desde el reproductor.
- [ ] **VT-248** · Contador de me gusta junto al pulgar.
- [ ] **VT-249** · Contador de comentarios junto al bocadillo.
- [ ] **VT-250** · Compartir como tarjeta (render a imagen + FileProvider).
- [ ] **VT-251** · Traducir la letra y cachear el resultado.
- [x] **VT-252** · Overlay de volumen al cambiar el volumen del sistema, con acceso al ecualizador.
- [x] **VT-253** · Fundido de volumen al play/pausa en `PlaybackConnection` (los botones que llaman al controlador directamente aún no lo usan).

---

## Fase 5 — Mini reproductor (7 puntos)

- [x] **VT-260** · Progreso en el borde inferior (2.5 dp).
- [x] **VT-261** · Deslizar abajo para cerrar.
- [x] **VT-262** · Deslizar arriba para abrir el reproductor.
- [x] **VT-263** · Aleatorio y play a la derecha.
- [x] **VT-264** · Alternar transcurrido/restante al tocar el tiempo.
- [ ] **VT-265** · Modo compacto cuando la barra inferior está visible.
- [x] **VT-266** · Rebote al cambiar de canción.

---

## Fase 6 — Volumen, favoritos y ecualizador

- [x] **VT-511** · Acceso al ecualizador desde el panel de volumen.
- [x] **VT-512** · Tabla `favorites` + `AnimatedHeart`.
- [x] **VT-513** · Volumen hasta 300 %.
- [ ] **VT-245** · Selector de salida de audio en el panel de volumen.

---

## Fase 7 — Biblioteca y menú de archivos (15 puntos)

- [x] **VT-270** · Quitar «Tus vídeos» de la pestaña Audio.
- [x] **VT-271** · Recordar lista/cuadrícula por contexto (botón de vista en la cabecera).
- [ ] **VT-272** · Chips de filtro (Descargas/Playlists/Canciones/Álbumes).
- [x] **VT-273** · Avatar del perfil en la cabecera.
- [x] **VT-274** · Subtítulo con metadatos («Playlist · 11 pistas») en las tarjetas de listas.
- [x] **VT-275** · Botón flotante «＋ Nueva» con diálogo de nombre.
- [x] **VT-276** · Sello «Privado» en listas privadas (almacén propio, sin migración de Room) y opción en el menú de la lista.
- [ ] **VT-277** · Carrusel de Historial con insignia Shorts.
- [ ] **VT-278** · Cabeceras con chevron y «Ver todo».
- [x] **VT-279** · Selección múltiple agrupada con contador (`SelectionFooterBar`).
- [ ] **VT-280** · Acciones al deslizar una fila.
- [ ] **VT-281** · Menú contextual con vista previa al mantener pulsado.
- [x] **VT-282** · Archivos ocultos: almacén propio, filtrado de la biblioteca, acción «Ocultar» y restauración en Ajustes.
- [x] **VT-283** · Papelera con borrado lógico, restauración y vaciado en Ajustes.
- [x] **VT-284** · Órdenes nuevos de biblioteca.

---

## Fase 8 — YouTube (47 puntos)

### Shorts
- [ ] **VT-290** · Precarga del siguiente Short con miniatura y spinner.
- [x] **VT-291** · Quitar botones duplicados (solo rail derecho).
- [ ] **VT-292** · Carga vacía con mensaje real y reintento por semilla.
- [ ] **VT-293** · Directos con HLS/DASH e insignia «EN VIVO».
- [ ] **VT-294** · Feed único paginado con gustos.
- [ ] **VT-295** · Tarjetas 16:9 con duración.
- [ ] **VT-296** · Fila de acciones en cada tarjeta.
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
- [ ] **VT-309** · Hora de actualización.
- [ ] **VT-310** · Modo sin distracciones.
- [ ] **VT-311** · Contadores reales en el rail de Shorts.
- [ ] **VT-312** · Bucle del Short.
- [ ] **VT-313** · Miniatura del siguiente.
- [ ] **VT-314** · Avatar, @handle y Suscribirse.
- [ ] **VT-315** · Subtítulos automáticos.
- [ ] **VT-316** · Lupa de búsqueda en Shorts.
- [ ] **VT-317** · Silenciar solo el Short actual.

### Watch page
- [ ] **VT-320** · Progreso rojo con tiempos.
- [ ] **VT-321** · CC y ajustes.
- [ ] **VT-322** · Título con «…más».
- [ ] **VT-323** · Metadatos (vistas, fecha, canal).
- [ ] **VT-324** · Caja de comentarios con contador.
- [ ] **VT-325** · Chips de filtro de comentarios.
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

---

## Fase 9 — YouTube Music (17 puntos)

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
- [ ] **VT-360** · Módulo propio de música (`ui/feature/music/`).
- [ ] **VT-361** · Ficha de artista con foto y biografía.
- [ ] **VT-362** · Reproducir/Aleatorio/Seguir.
- [ ] **VT-363** · Discografía por año.
- [ ] **VT-364** · «Aparece en».
- [ ] **VT-365** · Álbum con duración total.
- [ ] **VT-366** · Ordenar pistas por duración/popularidad.

---

## Fase 10 — Búsqueda (7 puntos)

- [x] **VT-370** · Historial de búsquedas reutilizable.
- [x] **VT-371** · Búsqueda por voz.
- [x] **VT-372** · Búsqueda por sonido con aviso de no disponible.
- [x] **VT-373** · Tarjetas de acceso (Nuevos · Rankings · Estados de ánimo).
- [x] **VT-374** · Sugerencias en vivo con debounce y términos del historial.
- [x] **VT-375** · Filtros por tipo (Vídeos, Canales, Listas).
- [x] **VT-376** · Buscar dentro de una lista (la búsqueda de la biblioteca filtra el contexto actual).

---

## Fase 11 — Mi música y Recuerdos (18 puntos)

- [ ] **VT-380** · Portada de temporada.
- [ ] **VT-381** · 10 capítulos de historias.
- [ ] **VT-382** · Carátulas reales en las historias.
- [ ] **VT-383** · Tríada de color interpolada.
- [ ] **VT-384** · Tipografía expresiva.
- [ ] **VT-385** · Trazo a mano alzada animado.
- [ ] **VT-386** · Contador NN/10 y letterbox.
- [ ] **VT-387** · Créditos y confeti.
- [ ] **VT-388** · Compartir como imagen.
- [ ] **VT-389** · Pausa y navegación por toque.
- [ ] **VT-390** · Top 100 del periodo.
- [ ] **VT-391** · Álbum del año.
- [ ] **VT-392** · Canción más repetida en un día.
- [ ] **VT-393** · Género que más creció.
- [ ] **VT-394** · Calendario de escucha.
- [ ] **VT-395** · Recuerdo favorito.
- [ ] **VT-396** · Exportar como vídeo corto.
- [ ] **VT-397** · Comparar dos periodos.

---

## Fase 12 — Barras de progreso y subtítulos

- [x] **VT-420…VT-426** · Efectos de barra (agua, fuego, electricidad, gases, humo), freno de partículas y selector.
- [ ] **VT-427** · Subtítulos en la franja de la barra (texto de subtítulos o letra actual).

---

## Fase 13 — Temas y Ajustes (19 puntos)

- [ ] **VT-400** · Nueva paleta base.
- [ ] **VT-401** · Esquema completo (tertiary, containers, outline).
- [ ] **VT-402** · Color de error real (no `error = primary`).
- [ ] **VT-403** · Toggle explícito de Material You.
- [ ] **VT-404** · Vista previa en vivo del tema.
- [ ] **VT-405** · Carrusel de temas.
- [ ] **VT-406** · Fila rápida de acentos.
- [ ] **VT-407** · Lista/cuadrícula de paletas.
- [ ] **VT-408** · Historial de 5 temas.
- [ ] **VT-409** · Tema por hora.
- [ ] **VT-410** · Exportar/importar tema.
- [ ] **VT-411** · Densidad de interfaz.
- [ ] **VT-412** · Tamaño de fuente global.
- [ ] **VT-413** · Acento por sección.
- [ ] **VT-414** · Tiempo total música/vídeo.
- [ ] **VT-415** · Temporizador con resumen en Ajustes.
- [ ] **VT-416** · Sección de notificaciones.
- [ ] **VT-417** · Backup JSON local.
- [ ] **VT-418** · Sobre: versión y licencias.

---

## Fase 14 — Sistema y accesibilidad

- [ ] **VT-430** · «Volver al vídeo» en la notificación.
- [ ] **VT-431** · EQ por dispositivo Bluetooth.
- [ ] **VT-432** · Modo coche.
- [ ] **VT-433** · Escalado de texto al 200 %.
- [ ] **VT-434** · Alto contraste y daltonismo.
- [x] **VT-435** · Reducir movimiento.
- [x] **VT-436** · Área táctil de 48 dp.
- [ ] **VT-437** · Descripciones de accesibilidad.
- [ ] **VT-438** · Aviso de consumo de datos.

---

## Resumen

| Fase | Pendientes |
|---|---|
| Documento 2026-12-09 | 2 |
| Fase 3 | 0 |
| Fase 4 | 14 |
| Fase 5 | 1 |
| Fase 6 | 1 |
| Fase 7 | 5 |
| Fase 8 | 46 |
| Fase 9 | 17 |
| Fase 10 | 0 |
| Fase 11 | 18 |
| Fase 12 | 1 |
| Fase 13 | 19 |
| Fase 14 | 7 |
| **Total** | **148** |
