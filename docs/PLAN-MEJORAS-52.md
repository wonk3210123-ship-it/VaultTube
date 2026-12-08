# VaultTube — Decisiones de las 52 mejoras (entrevista cerrada)

> Entrevista hecha con Hernán el 2026-12-06. Cada mejora tiene su decisión.
> Estado de implementación: ver `docs/BACKLOG-52.md`.
> Regla del proyecto: se edita, compila, instala y sube **en la misma PC** donde se hace el cambio.

## Bloque A — Diseño visual, estética y UX

| # | Mejora | Decisión tomada |
|---|---|---|
| 1 | Color dinámico por carátula | **Solo reproductor y mini-player**; el resto de la app mantiene el tema elegido |
| 2 | Fondo líquido (mesh gradient) | **Animado y reactivo al ritmo** de la canción |
| 3 | Modo OLED pitch black | **Automático según pantalla AMOLED**; sin interruptor manual |
| 4 | Liquid Glass en barras flotantes | **Sí, con la librería haze** (ya está en el proyecto) en mini-player y barra inferior |
| 5 | Transiciones de elementos compartidos | **La portada vuela** del mini-player al reproductor completo |
| 6 | Carrusel 3D de carátulas | **Modo opcional de prueba** dentro del reproductor; no reemplaza la navegación |
| 7 | Visualizador / waveform | **Onda real del archivo local** (cacheada, tocable para saltar); streaming usa barra normal |
| 8 | Barra de progreso | **Un único estilo por defecto** (preciso y háptico) **+ estilos elegibles** en Ajustes |
| 9 | Tipografía expresiva y tabular | **Números tabulares + fuente nueva** para títulos |
| 10 | Marquesina inteligente | **Solo si el título no cabe**; se detiene al tocarlo |
| 11 | Bento Grid en el perfil | **Bento completo** con tarjetas modulares y bordes de 1 px |
| 12 | Ilustraciones de estado vacío | **Ilustraciones vectoriales propias** de la mascota VaultTube |
| 13 | Háptica calibrada | **Sí, con ajuste** para desactivarla |
| 14 | Paletas curadas | **Añadir las 5 paletas** a los 45 temas existentes (no se quita ninguno) |
| 15 | Modo Focus / Zen | **Ocultar interfaz con salida simple** de un toque o gesto |

## Bloque B — Motor de reproducción y audio

| # | Mejora | Decisión tomada |
|---|---|---|
| 16 | Cola con drag & drop | **Arrastrar + menú** "Reproducir a continuación" |
| 17 | Crossfade | **Configurable 0-12 s**, apagado por defecto |
| 18 | Velocidad y tono | **Velocidad 0.5x-2x + ajuste de tono** separado |
| 19 | Bookmarks por pista | **Marcas con nombre y tiempo**, guardadas en la base local |
| 20 | Bucle A-B | **Sí, activo**, pero el botón va dentro del **menú de tres puntos** |
| 21 | Ecualizador | **5 bandas reales con presets** (Rap, Rock, Pop, Bajos, Voz) |
| 22 | ReplayGain | **Sí, opcional**, entre local y YouTube |
| 23 | Sleep timer | **Con fade-out** progresivo en los últimos 30 s |
| 24 | Letras | **Online palabra por palabra** (LRCLIB y similares) + **opción de guardar la letra localmente** |
| 25 | Audio only en YouTube | **Sí, con botón** en el reproductor |
| 26 | Recorte de silencios | **Saltar silencios automáticamente**, solo archivos locales |

## Bloque C — Biblioteca, archivos y búsqueda

| # | Mejora | Decisión tomada |
|---|---|---|
| 27 | Limpiador de nombres | **Automático al mostrar** en toda la app; nunca modifica el archivo |
| 28 | Editor ID3 | **Editor completo** (título, artista, álbum, año, carátula) con confirmación |
| 29 | Filtro multifuente | **Solo selector de fuente** (Local / YouTube) y el resto por texto |
| 30 | Notas de voz | **Sección separada**, activable/desactivable en Ajustes |
| 31 | Duplicados | **Revisar antes de borrar**; nunca borra solo |
| 32 | Smart playlists | **4 listas**: Lo más escuchado, Añadidas recientemente, Nunca reproducidas, Favoritas de la semana |
| 33 | Carpetas incluidas/excluidas | **Selección manual** desde Ajustes, guardada |
| 34 | Densidad de lista | **3 vistas**: compacta, lista detallada y cuadrícula; recordada por pestaña |
| 35 | Swipe actions | **Configurables** por el usuario en Ajustes |

## Bloque D — Estadísticas, ADN y gamificación

| # | Mejora | Decisión tomada |
|---|---|---|
| 36 | Historias Wrapped | **Animadas con efectos y transiciones modernas**, auto-avance, compartir como imagen y **presentación automática al cumplir semana/mes/año**. Apartado de lucimiento |
| 37 | Evolución del ADN | **Comparativa semanal** con gráfica de subida/bajada por rasgo |
| 38 | Mapa de calor | **Heatmap por hora y día**, con detalle al tocar cada celda |
| 39 | Joyas olvidadas | **Sección propia** con canciones de 3+ semanas sin escuchar y botón para armar cola |
| 40 | Rachas + sistema de niveles | **Rachas + logros + sistema de 100 niveles**: XP por minutos escuchados, canciones, rachas y artistas distintos. Cada nivel desbloquea **íconos, efectos, transiciones y temas** |
| 41 | Desglose de fuentes | **Gráfica de reparto** local / YouTube / YouTube Music |
| 42 | Mezcla sorpresa | **Botón propio**; no reemplaza al aleatorio |
| 43 | Mood pills | **Chips que filtran la cola** (Entreno, Estudio, Madrugada, Relax) |
| 44 | Descubrimiento cruzado | **Local → YouTube**: estante "Desde tu música" |
| 45 | Widgets | **2 widgets**: pequeño (carátula + play/pausa) y mediano (controles completos) |
| 46 | Notificación y lockscreen | **Completa**: carátula HD, título, artista, controles y barra de progreso |
| 47 | Backup JSON | **Exportar e importar** ajustes, listas, historial, marcadores, perfil y progreso de niveles |
| 48 | M3U | **Importar y exportar** listas .m3u/.m3u8 |
| 49 | Controles externos | **Teclado, auriculares Bluetooth y mandos de juego** |
| 50 | Caché | **Límite configurable** con limpieza automática de lo más viejo y contador de uso |
| 51 | Historial por fecha | **Calendario** para elegir un día y ver qué se escuchó |
| 52 | Modo fiesta | **Completo**: botones gigantes y cola abierta; biblioteca bloqueada mientras está activo |

## Reglas transversales nacidas de la entrevista

1. El color por carátula **no** reemplaza los temas: solo tiñe el reproductor.
2. El limpiador de nombres y las smart playlists **nunca** tocan archivos ni borran nada solos.
3. El nivel y las recompensas son **locales**, sin cuenta ni nube.
4. Las historias deben **presentarse solas** al cerrar una semana, un mes o un año.
5. Prioridad de implementación: **bugs reportados primero**, después la ola visual.
