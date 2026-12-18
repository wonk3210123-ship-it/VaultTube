# VaultTube — Checklist de implementación (Lark Player)

**Creado:** 2026-12-08 · **Repo:** `C:\Users\USER\VaultTube` (`master`)
**Total de actualizaciones:** **59**

> Marca de estado: `[x]` hecho y compilado · `[~]` hecho pero sin compilar · `[ ]` pendiente
> Las pruebas se ejecutan en cada tanda: hoy **81 tests, 0 fallos**.

---

## Resumen de avance

| Estado | Cantidad |
|---|---|
| Hechas y compiladas | **43** |
| Pendientes | **16** |
| **Total** | **59** |

**Última actualización:** 3.2 (2 pistas por carpeta) y 3.4 (distintivo de origen).
`BUILD SUCCESSFUL`.

**Pendientes (16):** 1.1, 1.2, 1.3, 1.4, 1.8, 1.9, 1.10 · 2.5, 2.6 · 3.1, 3.5, 3.6, 3.7, 3.8, 3.9 · 6.3

---

## BLOQUE 1 — Reproductor de música (10)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 1.1 | Fondo con carátula desenfocada | [ ] | Ya existe `MeshGradientBackground`; falta el color plano derivado |
| 1.2 | Carátula grande con esquinas redondeadas | [ ] | Ajustar radio y tamaño relativo |
| 1.3 | Título enorme en 2 líneas | [ ] | Comprobar que no compite con el corazón |
| 1.4 | Fila principal de 3 botones centrados | [ ] | `MusicPlayerControls` ya tiene play centrado |
| 1.5 | Fila secundaria: EQ · Letras · cola | [x] | `secondaryActions`: EQ + píldora "Letras" + cola |
| 1.6 | Barra de progreso fina (4 dp) sin tiempos encima | [x] | `UnifiedSeekBar` ya dibuja línea de 3 dp |
| 1.7 | Corazón de favorito junto al título | [x] | Ya implementado en `5ec66f3` |
| 1.8 | Menú de tres puntos ordenado como Lark | [ ] | Ya existe; falta reorganizar |
| 1.9 | Carátula en vinilo con progreso circular | [ ] | Opcional en Ajustes |
| 1.10 | Lockscreen con carátula y tiempo restante | [ ] | Requiere notificación de medios |

## BLOQUE 2 — Mini-reproductor (8)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 2.1 | Botón de **aleatorio** junto al play | [x] | Añadido en `AudioMiniPlayer` |
| 2.2 | Progreso fino pegado al borde inferior | [x] | Ya existía (2.5 dp arriba) |
| 2.3 | Deslizar abajo para cerrar | [x] | Ya existía en `NowPlayingBar` |
| 2.4 | Deslizar arriba para abrir el reproductor | [x] | Ya existía (dragY < -80) |
| 2.5 | Tocar carátula alterna transcurrido/restante | [ ] | Pendiente |
| 2.6 | **Modo compacto de una línea** | [ ] | Pendiente |
| 2.7 | **Rebote al cambiar de canción** | [x] | Añadido con `spring` + respeta reducir movimiento |
| 2.8 | **Arreglar el recorte por la izquierda** | [x] | `MarqueeBehaviour.ELLIPSIS_ONLY`; antes la marquesina dejaba el texto a medio desplazar |
| — | **Mostrar artista bajo el título** | [x] | Añadido (Lark lo muestra; tú no) |

## BLOQUE 3 — Biblioteca (13)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 3.1 | Chips horizontales en vez de pestañas fijas | [ ] | Videos · Canciones · Playlists · Carpetas · Artistas · Álbumes |
| 3.2 | Filas con 2 pistas de vista previa | [x] | Carpetas muestran 2 títulos, como Lark |
| 3.3 | Contadores numéricos por grupo | [x] | "5 elementos", "12"... ya visibles |
| 3.4 | Carpetas con logo del origen | [x] | Distintivo según nombre: WhatsApp, SnapTube, Descargas, Cámara, Grabaciones |
| 3.5 | Álbumes con color dominante de portada | [ ] | `androidx.palette` |
| 3.6 | Artistas con avatar circular y contador | [ ] | — |
| 3.7 | Archivos ocultos | [ ] | `VT-282` |
| 3.8 | Papelera de 30 días | [ ] | `VT-283`; requiere migración Room |
| 3.9 | Acciones al deslizar la fila | [ ] | `VT-280` |
| 3.10 | Menú contextual con long-press | [x] | Ya existe en las filas |
| 3.11 | Filtros por tipo | [x] | Ya existe el botón de filtro |
| 3.12 | Orden con ascendente/descendente | [x] | `MediaSortOrder` ya tiene variantes ASC y DESC |
| 3.13 | Empty states con ilustración | [x] | `IllustratedEmptyState` ya en uso |

## BLOQUE 4 — Playlists inteligentes (5)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 4.1 | Canciones favoritas automática | [x] | `SmartPlaylistKind.FAVORITES` + `favoriteUris` |
| 4.2 | Recientemente reproducido | [x] | `recent_playback` en la tarjeta |
| 4.3 | Más reproducido | [x] | `getMostPlayedFlow()` agrupa `play_stats` |
| 4.4 | Con letras | [x] | Detecta la caché `.lrc` local |
| 4.5 | Tarjeta con carátula collage 2×2 | [x] | `CollageArtwork` en `SmartPlaylistCard` |

## BLOQUE 5 — Tema con vista previa (9)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 5.1 | Vista previa en vivo con la app real | [x] | `ThemePreviewCard`: `MaterialTheme` + miniaturas de la app real |
| 5.2 | Carrusel con la siguiente tarjeta asomando | [x] | `LazyRow` con `contentPadding` de 40 dp |
| 5.3 | Dos densidades: Medio y Grande | [x] | `ThemePreviewDensity` + chips Medio/Grande |
| 5.4 | Barra Oscuro · Claro · Sistema | [x] | Ya existía en Ajustes › Apariencia |
| 5.5 | Paleta de acentos en círculos | [x] | `AccentSwatchRow` con check en el activo |
| 5.6 | Tema desde imagen | [x] | Ya existía con `androidx.palette` |
| 5.7 | Historial de últimos 5 temas | [x] | `ThemeHistoryPreferences` + "Temas recientes" con restaurar |
| 5.8 | Tema automático por hora | [x] | `paletteForHour` + interruptor "Tema según la hora" |
| 5.9 | Exportar/importar tema | [x] | JSON con `exportTheme()` / `importTheme()` |

## BLOQUE 6 — Ajustes (7)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 6.1 | Valor actual visible en cada fila | [x] | Fila de Apariencia muestra el tema activo |
| 6.2 | Tarjetas redondeadas con icono y chevron | [x] | Ya existía |
| 6.3 | Temporizador con valor en la fila | [ ] | `VT-415`; el sleep timer vive en el reproductor |
| 6.4 | Configuración de notificaciones dedicada | [x] | `SettingsNotificationSection` ya existe |
| 6.5 | Idioma en la lista | [x] | `SettingsPage.LANGUAGE` con valor actual |
| 6.6 | Sobre con versión y licencias GPL | [x] | `version_format` corregido a VaultTube + créditos GPL |
| 6.7 | Respaldo JSON exportar/importar | [x] | `SettingsBackup.kt` |

## BLOQUE 7 — Diagnóstico de reproducción (3)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 7.1 | Comprobaciones con check verde / aviso ámbar | [x] | Tres chequeos en vivo en `SettingsBatteryGuideSection` |
| 7.2 | Botón "Intenta solucionar el problema" | [x] | Botón "Resolver" abre el ajuste del sistema según el fallo |
| 7.3 | Detectar notificaciones bloqueadas | [x] | `NotificationManagerCompat.areNotificationsEnabled()` |

## BLOQUE 8 — Transversales (4)

| # | Ítem | Estado | Nota |
|---|---|---|---|
| 8.1 | Bottom sheets de una columna, tipografía grande | [x] | Ya existen (orden, filtros, menús) |
| 8.2 | Long-press como menú contextual | [x] | Ya existe |
| 8.3 | Contadores por grupo | [x] | La biblioteca ya muestra "5 elementos", "12"... |
| 8.4 | Valor actual a la derecha en Ajustes | [x] | Igual que 6.1 |

---

## BONUS — Bugs corregidos de la auditoría (fuera de los 59)

| Bug | Estado | Detalle |
|---|---|---|
| Spinner infinito en «Reproduciendo ahora» | [x] | `ensureController()` + estado de error |
| Crash `MediaController` en hilo incorrecto | [x] | `recordItemStarted` captura en hilo principal |
| Entidades HTML (`&amp;`) sin decodificar | [x] | `MetadataCleaner.unescapeHtml` + pruebas |
| Sufijo `[251]` en títulos | [x] | `bracketedIdSuffix` + prueba |
| Fechas compactas de grabación | [x] | Solo con prefijo `AUD-/VID-`, no rompe "1984" |
| `<unknown>` como artista | [x] | Se oculta la línea |
| «Mi mÃºsica» en la barra | [x] | Era el APK viejo; el string ya está en UTF-8 correcto |

**Pruebas añadidas:** 7 nuevas en `MetadataCleanerTest`, total **81 tests en verde**.

---

## APK listo para instalar

| Dato | Valor |
|---|---|
| Ruta | `C:\Users\USER\VaultTube\app\build\outputs\apk\release\app-release.apk` |
| Tamaño | 5,9 MB |
| Firma | `dfe2cde0…` — **coincide con la app que ya tenías** |
| Versión | 1.6.0 (`versionCode 8`) |
| Commit | `449f48b` en `origin/master` |
| Pruebas | 81 en verde, 0 fallos |

Instalación: `adb install -r app\build\outputs\apk\release\app-release.apk`

---

## Orden de ejecución acordado

1. ✅ Mini-reproductor (bloque 2) — hecho
2. Datos y nombres — hecho
3. **Tema con vista previa** (bloque 5) — siguiente
4. Playlists inteligentes (bloque 4)
5. Biblioteca con chips y contadores (bloque 3)
6. Papelera (3.8) — migración Room, con cuidado
7. Reproductor (bloque 1) y Ajustes (bloque 6)
8. Diagnóstico (bloque 7)

---

## Regla de compilación vigente

Se compila **en la misma PC donde se hacen los cambios**. La keystore de release ya está
instalada en esta laptop (`~/.vaulttube/vaulttube-release.jks` + `VAULT_*`), así que aquí
se compilan releases firmadas y se instalan con `adb install -r`.
