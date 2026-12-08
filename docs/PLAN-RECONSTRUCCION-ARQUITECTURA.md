# VaultTube — Reconstrucción: navegación por gestos, barra por sección y apariencia configurable

> Plan derivado de la entrevista con Hernán (2026-12-07) y del estudio de campo de
> **Lark Player**, **YouTube Music 9.47.52** y **YouTube 21.47.483** en su Xiaomi 12.
> Backlog completo de 187 ítems: `docs/BACKLOG-RECONSTRUCCION.md`.

---

## 1. Objetivo

Cinco cambios de fondo que convierten VaultTube en una app de un solo gesto:

1. **Swipe horizontal global** entre las 4 secciones (Reproductor · YouTube · YT Music · Mi música).
2. **Barra de navegación inferior propia de cada sección**, en lugar de la barra única actual.
3. **Onboarding extendido** que permite elegir paleta, tipo de carátula, estilo de barra de
   progreso, estilo de controles y panel de volumen, con vista previa en vivo.
4. **Panel de volumen** con acceso directo al ecualizador.
5. **Corazón de favoritos** con animación, en reproductor, mini reproductor y listas,
   más su apartado en Mi música.

Además: cabecera y barra de estado limpias, y refuerzo de volumen hasta 300 %.

---

## 2. Estado actual (verificado en código)

| Pieza | Hoy |
|---|---|
| Secciones | `enum AppSection { PLAYER, YOUTUBE, YOUTUBE_MUSIC, MY_MUSIC, SETTINGS }` en `ui/navigation/AppSection.kt:7-13` |
| Cambio de sección | `var section by rememberSaveable` en `MainActivity.kt:649`; render con `when (section)` en `:742-848` |
| Barra inferior | Inline en `MainActivity.kt:653-712`: `Scaffold(bottomBar = { Column { NowPlayingBar + NavigationBar(4) } })` |
| Mini reproductor | `NowPlayingBar` global en el `bottomBar`, visible en las 4 secciones (`:656-670`) |
| NavHost | Solo para segundo nivel (`MainActivity.kt:232`): Main, Player, AudioPlayer, Remote, MusicRemote, Settings (muerto), Downloads |
| Pagers existentes | `HomeTabPager.kt:313` (pestañas biblioteca), `YouTubeScreen.kt:1614` (Shorts), `MusicProfileScreen.kt:623` (historias), `CoverFlowDialog.kt:64` |
| Swipe entre secciones | **No existe** |
| Onboarding | 5 pasos en `OnboardingScreen.kt`; guarda en SharedPreferences `user_profile` (`UserProfilePreferences.kt:36,48`) |
| `seekBarStyle` | Getter existe (`ThemePreferences.kt:228`, default `"line"`), **setter nunca llamado**, solo lo lee `MusicNowPlayingScreen.kt:101`. Reproductor local y vídeo lo ignoran |
| Paletas | 56 en 17 categorías (`ThemeGallery.kt:65-136`); guarda 4 ints ARGB + `dynamicColor=false`, **sin guardar el nombre** |
| Carátula / controles configurables | **No existe ninguna preferencia** |
| Favoritos | **No existe nada**: solo bookmarks de posición y vídeos guardados de YouTube |
| Panel de volumen | Solo gesto vertical + `VerticalIndicator` (`PlayerOverlays.kt:258-307`); sin panel dedicado |
| EQ | `EqManager` completo; UI en `AudioEqualizerDialog` (`PlayerDialogs.kt:196-308`) |
| Volumen máx. | `setVolumeBoostScale` acota a **2.0** (`EqManager.kt:99-102`) |

---

## 3. Decisiones tomadas con Hernán

| Tema | Decisión |
|---|---|
| Cuándo actúa el swipe | **Solo en la raíz** de cada sección. En carpeta, búsqueda, selección múltiple o Shorts manda el gesto interno. |
| Cambio de sección | **Swipe** + **long-press en la barra** abre el selector de las 4 secciones. |
| Onboarding | **Entrevista completa con vista previa en vivo** de cada elección. |
| Favoritos | **Corazón en reproductor, mini reproductor y filas de listas**, con apartado en Mi música. |
| Identidad visual | Estructura del YouTube oficial con **paleta y tipografía propias** (decidido en M-18). |
| Vídeo en segundo plano | Sigue el audio; PiP si está disponible. Reproducción continúa al deslizar fuera de recientes. |
| Volumen | Deslizador visible **hasta 300 %** con aviso al pasar de 100 %. |
| Publicidad | **Cero**, en toda la app. |

---

## 4. Arquitectura propuesta

### 4.1 Nuevo shell con pager de secciones

Crear `ui/navigation/MainShell.kt`. Sustituye el `when (section)` por un
`HorizontalPager` de 4 páginas, manteniendo el `Scaffold` y el mini reproductor global.

```kotlin
// ui/navigation/SectionPager.kt
@Composable
fun SectionPager(
    pagerState: PagerState,
    youtubeState: YouTubeSectionState,
    youtubeMusicState: YouTubeSectionState,
    ...
)
```

- `rememberPagerState(pageCount = { 4 })`, orden fijo:
  `PLAYER(0) · YOUTUBE(1) · YOUTUBE_MUSIC(2) · MY_MUSIC(3)`.
- `userScrollEnabled = swipeGate.enabled`.
- `beyondViewportPageCount = 0` para no componer secciones no visibles (ahorro de memoria;
  YouTube ya es pesado).
- **Conservación de estado**: envolver cada página en `SaveableStateHolder.SaveableStateProvider(key)`
  para que el scroll de cada sección sobreviva al swipe. Hoy se pierde
  (`rememberSaveableStateHolder` no se usa en ningún punto).
- `AppSection.SETTINGS` sale del pager: sigue siendo una pantalla a pantalla completa
  abierta desde el engranaje, y vuelve a la sección desde la que se abrió
  (`lastSectionBeforeSettings`).

### 4.2 Puerta de gesto (`SectionScrollGate`)

```kotlin
// ui/navigation/SectionScrollGate.kt
class SectionScrollGate { var enabled by mutableStateOf(true) }
val LocalSectionScrollGate = compositionLocalOf<SectionScrollGate?> { null }
```

Cada pantalla declara cuándo **cede** el swipe a su propio gesto:

| Pantalla | Pone `enabled = false` cuando… |
|---|---|
| `HomeScreen` (Reproductor) | hay carpeta abierta, playlist abierta, búsqueda activa o selección múltiple (mismas condiciones que ya usa `HomeTabPager.kt:313` para `userScrollEnabled`) |
| `YouTubeScreen` | pestaña Shorts activa, búsqueda expandida, o hay un bottom sheet abierto |
| `YouTubeScreen` (music) | búsqueda expandida o ficha de artista/álbum abierta |
| `MusicProfileScreen` | hay un `StoryDialog` abierto |

Patrón de uso, dentro de cada pantalla:

```kotlin
val gate = LocalSectionScrollGate.current
val inInnerScreen = selectedFolder != null || isSearching || isSelectionMode
DisposableEffect(inInnerScreen) {
    gate?.enabled = !inInnerScreen
    onDispose { gate?.enabled = true }   // siempre se restaura
}
```

Regla dura: `onDispose` restaura `true`, para que ninguna pantalla deje el swipe bloqueado.

### 4.3 Barra inferior por sección

Sustituir el `NavigationBar` de 4 ítems por `SectionBottomBar`:

```kotlin
@Composable
fun SectionBottomBar(
    section: AppSection,
    onItemSelected: (Int) -> Unit,
    onLongPress: () -> Unit,
    selectedIndex: Int,
)
```

Contenido por sección (4 ítems cada una):

| Sección | Ítems de su barra | Fuente del índice |
|---|---|---|
| **Reproductor** | Vídeos · Audios · Listas · Historial | `MediaTab` (`HomeScreen.kt:62`) |
| **YouTube** | Inicio · Shorts · Suscripciones · Historial | `state.selectedTab` (`YouTubeScreen.kt:175-179`) |
| **YT Music** | Inicio · Explorar · Artistas · Historial | `state.selectedTab` (`:176-177`) |
| **Mi música** | Resumen · Canciones · Artistas · Recuerdos | nuevo (`ProfileTab`) |

- Los ítems **no navegan a otra pantalla**: mueven el índice interno de la sección. Eso es
  exactamente lo que hoy hacen los chips, así que se reutiliza la lógica existente.
- **Long-press en cualquier ítem** abre `SectionSwitcherSheet`: hoja con las 4 secciones,
  su icono y un resumen ("Reproductor · 128 canciones"), más el botón Ajustes.
- Se conserva el separador degradado y el `NowPlayingBar` encima.
- Accesibilidad: cada ítem con `contentDescription` y área táctil de 48 dp.
- **Mi música** gana pestañas reales: `Resumen` (lo que hay hoy), `Canciones` y `Artistas`
  (listas de top), `Recuerdos` (la historia/película de M-15). Hoy todo está en una sola
  pantalla larga.

### 4.4 Cabecera y barra de estado

- `enableEdgeToEdge()` + `WindowInsets.statusBars` respetados en cada sección.
- Barra de estado **transparente** con iconos claros/oscuros según el fondo
  (`WindowCompat.getInsetsController(...).isAppearanceLightStatusBars`), ya presente en
  `Theme.kt:194-195`: extenderlo a las secciones con fondo propio (YouTube y reproductor).
- Cabecera con altura consistente de 56 dp, título en `titleLarge`, acciones a la derecha y
  **sin duplicar** el título de la app (hoy "VaultTube" aparece en la biblioteca y
  "YouTube" en su sección).

---

## 5. Onboarding extendido (el pedido "de la entrevista")

### 5.1 Estructura final: 9 pasos

Mantener los 5 actuales y añadir 4 de apariencia **con vista previa en vivo**.

| # | Paso | Contenido | Clave donde guarda |
|---|---|---|---|
| 0 | Nombre + mascota | Igual que hoy | `user_profile` |
| 1 | Géneros | Igual que hoy | `user_profile` |
| 2 | Artistas | Igual que hoy | `user_profile` |
| 3 | Intereses de YouTube | Igual que hoy | `user_profile` |
| **4** | **Paleta de tema** | Rejilla de las 56 paletas + tarjeta de **vista previa real** (mini biblioteca con carátulas reales, estilo Lark) | `dark_primary_color`, `dark_secondary_color`, `light_*`, `theme_palette_name` *(nueva)* |
| **5** | **Tipo de carátula** | Cuadrada · Redondeada (32 dp) · Circular · **Vinilo** (M-02) | `artwork_shape` *(nueva)* |
| **6** | **Barra de progreso** | Línea · Puntos · Onda · Agua · Fuego · Electricidad · Gases · Humo, con animación de muestra | `seek_bar_style` *(ya existe, se activa)* |
| **7** | **Controles de reproducción** | Clásico (3 botones) · Compacto · Extendido | `controls_style` *(nueva)* |
| **8** | **Volumen y ecualizador** | Activar panel de volumen, refuerzo hasta 300 %, abrir EQ de muestra | `volume_panel_enabled` *(nueva)*, `volume_boost_enabled`, `volume_boost_max` |
| 9 | Todo listo | Resumen con **vista previa del reproductor** ya con lo elegido | — |

Todos los pasos nuevos son **omitibles** con "Omitir" y **reeditables** después desde
Ajustes y desde Mi música (el botón de lápiz ya abre el onboarding: `MusicProfileScreen.kt:279-293`).

### 5.2 Nuevas preferencias (DataStore `settings`)

```kotlin
// data/ThemePreferences.kt — añadir
private val THEME_PALETTE_NAME = stringPreferencesKey("theme_palette_name")
private val ARTWORK_SHAPE     = stringPreferencesKey("artwork_shape")      // SQUARE|ROUNDED|CIRCLE|VINYL
private val CONTROLS_STYLE    = stringPreferencesKey("controls_style")     // CLASSIC|COMPACT|EXTENDED
private val VOLUME_PANEL      = booleanPreferencesKey("volume_panel_enabled")
private val VOLUME_BOOST_MAX  = intPreferencesKey("volume_boost_max")      // 200..300
private val SECTION_INDEX_*   = intPreferencesKey("section_index_<seccion>") // recordar pestaña
```

`seek_bar_style` ya existe; solo hay que **darle setter y UI** (hoy `saveSeekBarStyle` no se
llama nunca).

### 5.3 Vista previa en vivo del tema

Componente reutilizable `ThemePreviewCard(palette, artworkShape, seekBarStyle, controlsStyle)`:
- Renderiza una mini-biblioteca con **3 filas usando las carátulas reales del usuario**
  (si no hay, degradado + inicial).
- Al tocar una paleta cambia colores en el acto, sin aplicar hasta confirmar.
- Es el mismo componente en Onboarding y en Ajustes → un solo sitio que mantener.

---

## 6. Panel de volumen con ecualizador

Componente `VolumePanel` accesible desde:
- botón de volumen en el reproductor y en el mini reproductor;
- gesto vertical (mantiene el comportamiento actual);
- acción "Volumen" del menú de reproducción.

Contenido:
- Deslizador vertical 0 → **300 %** con marcas en 100 % y 200 %.
- Número grande con el porcentaje actual.
- Botón **"Ecualizador"** que abre `AudioEqualizerDialog` (ya existe).
- Botón "Silenciar" y estado del dispositivo de salida.
- Aviso de riesgo auditivo la primera vez que se supera 100 %.

Cambio de motor: `EqManager.setVolumeBoostScale` debe aceptar hasta **3.0**
(`EqManager.kt:99-102` hoy acota a 2.0). Verificar que `LoudnessEnhancer` no sature por
encima de 2× y, si satura, aplicar ganancia escalonada.

---

## 7. Favoritos con corazón animado

### 7.1 Datos (Room, migración)

```kotlin
@Entity(tableName = "favorites", indices = [Index("mediaUri", unique = true)])
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mediaUri: String,
    val title: String,
    val artist: String?,
    val artworkUri: String?,   // resuelto al guardar (ver M-16)
    val isVideo: Boolean,
    val addedAt: Long = System.currentTimeMillis(),
)
```

- Migración `17_18` (la versión actual de Room debe confirmarse al implementar; el
  proyecto advierte que las migraciones son el punto frágil).
- DAO: `observeFavorites()`, `isFavorite(uri)`, `toggle(uri)`.
- `FavoriteRepository` en `data/repository/`.

### 7.2 Componente `AnimatedHeart`

- Estados: vacío (`FavoriteBorder`) y lleno (`Favorite`).
- Animación al marcar: escala 1 → 1.35 → 1 con rebote, **partículas de 6-8 destellos** que
  salen en abanico y se desvanecen (Canvas + `Animatable`), háptica `TextHandleMove`.
- Animación al desmarcar: encogido suave 1 → 0.85 → 1.
- 60 fps: partículas acotadas y canceladas al terminar; nada de animación infinita.

### 7.3 Dónde aparece

| Sitio | Archivo |
|---|---|
| Reproductor de música | `AudioPlayerLayouts.kt` (fila de acciones) |
| Reproductor de YT Music | `MusicNowPlayingScreen.kt` |
| Mini reproductor | `AudioMiniPlayer.kt` / `VideoMiniPlayer.kt` |
| Filas de biblioteca | `HomeTabPager.kt` (acción de fila) |
| Detalle de YouTube | `YouTubeVideoSheet.kt` |
| Mi música | nueva pestaña "Canciones" con filtro Favoritos |

Regla: el corazón **no** sustituye a los bookmarks de posición ni a "vídeos guardados de
YouTube"; convive con ellos y usa su propia tabla.

---

## 8. Orden de implementación

### Fase A — Cimientos (sin cambio visible)
1. `SectionScrollGate` + `LocalSectionScrollGate`.
2. `SaveableStateHolder` en el shell para conservar scroll.
3. Nuevas claves de `ThemePreferences` + setters (`seekBarStyle` incluido).

### Fase B — Navegación
4. `SectionPager` con las 4 secciones y `userScrollEnabled` por gate.
5. `SectionBottomBar` con contenido por sección + long-press selector.
6. Pestañas reales de Mi música (`ProfileTab`).
7. Cabecera y barras de estado en las 4 secciones.

### Fase C — Apariencia
8. `ThemePreviewCard` reutilizable.
9. Onboarding de 9 pasos con los 4 nuevos.
10. `artwork_shape` aplicado a la carátula del reproductor (incluye Vinilo de M-02).
11. `controls_style` aplicado al componente único `MusicPlayerControls` (M-09).
12. Estilos de barra: activar línea/puntos/onda y añadir los 5 efectos.

### Fase D — Volumen y favoritos
13. `VolumePanel` + EQ + boost hasta 300 %.
14. Tabla `favorites` + repositorio + `AnimatedHeart` + integración en los 6 sitios.

### Fase E — Cierre
15. Documentar en `CHANGELOG.md` y `docs/00-MEMORIA-EFICIENTE.md`.
16. Marcar en `docs/BACKLOG-RECONSTRUCCION.md` los ítems cerrados.
17. Commit y push a `master`.

> Regla del proyecto: **se edita, documenta, compila, instala, commitea y sube en la misma
> PC** donde se hace el cambio. Antes de decir "listo": `compileFastDebugKotlin` o
> `assembleRelease` en verde y la app instalada en el Xiaomi 12.

---

## 9. Riesgos y mitigación

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Swipe global choca con pager de pestañas | Se siente roto, cambia de sección sin querer | Gate por pantalla (sección 4.2) con `onDispose` que restaura |
| Componer 4 secciones a la vez | Memoria y arranque lentos | `beyondViewportPageCount = 0` + YouTube pesado solo al entrar |
| Pérdida de scroll al volver | Mala sensación | `SaveableStateHolder` por sección |
| Migración Room nueva | Datos corruptos o crash al actualizar | Migración explícita y probar actualización desde la versión instalada |
| Volumen >200 % distorsiona | Audio saturado, riesgo auditivo | Aviso, tope 300 %, probar en el Xiaomi con audífonos |
| Partículas del corazón y de la barra | Calor y bajones de fps | Acotar partículas, cancelar al terminar, respetar "reducir movimiento" |
| MIUI mata el proceso en segundo plano | Se corta la música | VT-200…VT-203 de la Fase 0 del backlog + guía de batería |
| 56 paletas en el onboarding | Paso agotador | Mostrar 12 "recomendadas" primero y "ver todas" después |

---

## 10. Verificación

### En esta PC (solo lectura y documentación)
- Revisión de código y consistencia de imports.
- `docs/BACKLOG-RECONSTRUCCION.md` actualizado con lo cerrado.

### En la PC de casa (obligatorio antes de publicar)
```powershell
Set-Location C:\vt
$env:PATH = "C:\Program Files\Android\Android Studio\jbr\bin;$env:PATH"
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:test
.\gradlew.bat :app:assembleFastDebug
```

### Pruebas manuales en el Xiaomi 12
1. Swipe entre las 4 secciones en la raíz → cambia suavemente.
2. Entrar en una carpeta → el swipe **no** cambia de sección.
3. Pestaña Shorts → el swipe vertical sigue funcionando.
4. Long-press en la barra → abre el selector con las 4 secciones.
5. Cambiar de pestaña dentro de cada sección desde su barra.
6. Volver a una sección y comprobar que conserva el scroll.
7. Onboarding desde cero (datos borrados): los 9 pasos, con vista previa real.
8. Reabrir el onboarding desde Mi música → conserva lo elegido.
9. Corazón: marcar y desmarcar en los 6 sitios; animación fluida; persiste tras reiniciar.
10. Panel de volumen: subir a 300 %, abrir EQ, aviso de riesgo.
11. Barra de estado limpia en las 4 secciones, con fondo claro y oscuro.
12. Reproducción en segundo plano: pantalla apagada 10 min, cambiar de app, deslizar fuera de recientes.

---

## 11. Archivos que se tocan

**Nuevos**
- `ui/navigation/MainShell.kt`
- `ui/navigation/SectionPager.kt`
- `ui/navigation/SectionScrollGate.kt`
- `ui/navigation/SectionBottomBar.kt`
- `ui/navigation/SectionSwitcherSheet.kt`
- `ui/theme/ThemePreviewCard.kt`
- `ui/common/AnimatedHeart.kt`
- `ui/feature/player/VolumePanel.kt`
- `data/Favorite.kt` (entidad + DAO)
- `data/repository/FavoriteRepository.kt`

**Modificados**
- `MainActivity.kt` (sustituir `when(section)` por `SectionPager`, `bottomBar`)
- `ui/navigation/AppSection.kt` (orden y helpers)
- `data/ThemePreferences.kt` (6 claves nuevas + setters)
- `data/AppDatabase.kt` (entidad `favorites`, versión, migración)
- `ui/theme/Theme.kt` (barra de estado por sección)
- `ui/feature/onboarding/OnboardingScreen.kt` (9 pasos)
- `ui/feature/library/HomeScreen.kt` (+ gate, + pestaña favoritos)
- `ui/feature/library/HomeTabPager.kt` (+ corazón en filas, + gate)
- `ui/feature/youtube/YouTubeScreen.kt` (+ gate, + corazón en ficha)
- `ui/feature/musicprofile/MusicProfileScreen.kt` (+ pestañas reales)
- `ui/feature/player/AudioPlayerLayouts.kt`, `MusicNowPlayingScreen.kt` (corazón, formas, controles)
- `ui/common/AudioMiniPlayer.kt`, `VideoMiniPlayer.kt`, `NowPlayingBar.kt` (corazón)
- `ui/common/UnifiedSeekBar.kt` (estilos nuevos)
- `media/EqManager.kt` (boost hasta 3.0)
- `docs/00-MEMORIA-EFICIENTE.md`, `CHANGELOG.md`, `docs/BACKLOG-RECONSTRUCCION.md`
