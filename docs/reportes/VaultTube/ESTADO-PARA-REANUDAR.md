# VaultTube — Punto de guardado para reanudar

**Último guardado:** 2026-12-27 · **Perfil:** Hernán
**Repo:** `C:\Users\USER\VaultTube` · **Rama:** `master`
**Expediente único:** `%USERPROFILE%\Desktop\HERNAN\Reportes\VaultTube\`
**Plan vigente:** `PLAN-MAESTRO-VaultTube-2026-12-16.md` · **Tablero:** `REPORTES.md`

> Regla de Hernán: al llegar al **99 % del límite mensual**, detenerse y guardar todo. El
> porcentaje se consulta con `/usage`; Hernán avisa.

---

## Estado del trabajo de hoy (sin commit ni push)

- Última compilación: `gradlew.bat :app:assembleDebug` → **BUILD SUCCESSFUL**.
- Instalado en el Xiaomi 12 (`7fa52416`, `cupid`, Android 13) con `adb install -r` (APK debug, misma firma que la instalación de hoy).
- Solicitado por Hernán para las 7:50 pm: **guardado**. Hecho.

### Solicitudes de hoy

| ID | Estado | Resumen |
|---|---|---|
| SOL-032 | en-curso | Audio «Reproduciendo ahora» rediseñado en 3 pieles (píldora ecualizador+cola, halo, corazón, ≡+, onda con scrub, atrás deslizante). Verificado en teléfono; falta aprobación. |
| SOL-033 | en-curso | Reproductor de vídeo local rehecho según captura (`LocalVideoPortraitLayout`: marco grande redondeado con halo cian/violeta, píldora 1.0x con icono, barra de progreso, fila expandir·↺10·play degradado·↻10·mute, píldoras inferiores solo icono Audio/Rotar/Bloquear/Vídeos). Verificado; falta aprobación. |
| SOL-034 | pendiente | YouTube Music (Metrolist, 27 apartados). **G0 parcial**: capturadas y medidas Inicio, Buscar, Biblioteca, resultados, ficha de álbum y reproductor a pantalla completa (`estudios/2026-12-16-inv-003.md`, capturas en `estudios/capturas-2026-12-16/`). |
| SOL-035 | en-curso | Audio: quitada píldora Audio/Vídeo; carátula 912×981 recortada (ratio 0.93) y bloque centrado. Verificado; falta aprobación. |
| SOL-036 | en-curso | Audio: quitado dock Ecualizador/Letras; controles 78/36/30 dp; botón play animado (baja 10 dp, oscurece, halo, icono negro). Verificado; falta aprobación. |
| SOL-037 | en-curso | Audio: fondo con la carátula desenfocada (ArtworkBackdrop en Glass/Editorial). Verificado. |
| SOL-038 | en-curso | **Pantalla de bloqueo**: `LockScreenPlayerActivity` (`showWhenLocked`), carátula circular con anillo y paleta/halo de portada, controles, cola como 5.º botón que despliega lista grande (disco a 128 dp), X arriba, deslizar para desbloquear, **huella oculta**: zona táctil invisible abajo al centro que al tocarla muestra el icono 1,6 s y desbloquea; no se muestra con la cola abierta; abre en 1.er arranque ajustes de permisos MIUI (`util/MiuiPermissions.kt`). Verificado a fondo; falta aprobación. |
| SOL-039 | en-curso | Fondo dinámico con la carátula en toda la app (MainActivity + HomeScreen/YouTubeScreen/SettingsScreen transparentes). Verificado. |

### Permisos MIUI (importante al reinstalar)

`PlaybackService` lanza `LockScreenPlayerActivity` con `ACTION_SCREEN_ON` + `keyguard.isKeyguardLocked`. En MIUI hace falta permitir que VaultTube se muestre sobre el bloqueo. En este teléfono se concedió por ADB:
```
adb shell cmd appops set com.vaulttube.app 10008 allow
adb shell cmd appops set com.vaulttube.app 10017 allow
adb shell cmd appops set com.vaulttube.app 10020 allow
adb shell cmd appops set com.vaulttube.app 10021 allow
```
**MIUI los restablece al reinstalar el APK.** La app, en el primer arranque, abre la pantalla de permisos MIUI de VaultTube (pref `vaulttube_permissions/lock_screen_prompted` en SharedPreferences; borrar el pref si se quiere repetir el aviso). También está en ⋮ del reproductor de bloqueo → «Permisos de pantalla de bloqueo». Activar «Mostrar en pantalla de bloqueo» y los permisos de segundo plano.

## Archivos tocados hoy

- `ui/feature/player/skin/PlayerSkinLayouts.kt` (audio, vídeo local, `LocalVideoPortraitLayout`, `ArtworkBackdrop`, `ArtworkHalo` con `spreadFraction`).
- `ui/feature/player/AudioPlayerLayouts.kt`, `AudioPlayerScreen.kt`, `PlayerDialogs.kt`, `PlayerOverlays.kt`, `VideoPlayerScreen.kt`.
- `ui/feature/player/LockScreenPlayerActivity.kt` (**nuevo**), `util/MiuiPermissions.kt` (**nuevo**).
- `service/PlaybackService.kt` (comandos `SEEK_TO_*_MEDIA_ITEM`, PendingIntent a bloqueo, receiver `ACTION_SCREEN_ON`).
- `MainActivity.kt` (fondo dinámico en todas las secciones, aviso de permisos en primer arranque, transiciones audio).
- `ui/feature/library/HomeHeader.kt`, `HomeScreen.kt`, `HomeTabPager.kt`, `components/MediaLists.kt` (WIP previo de SOL-030: se corrigió para que compile).
- `ui/feature/youtube/YouTubeScreen.kt` (TabRow transparente).
- `ui/feature/settings/SettingsScreen.kt` (Scaffold transparente).
- `ui/theme/ArtworkColor.kt`, `res/values/strings.xml`, `res/values-es/strings.xml`, `AndroidManifest.xml` (actividad de bloqueo).
- `app/src/debug/.../ui/preview/LibraryPreviews.kt` (sin versionar; WIP de SOL-030, no tocar).

## Cómo reanudar

1. Leer `REPORTES.md` y `PLAN-MAESTRO-VaultTube-2026-12-16.md` (no re-explorar).
2. **Frente 2 / SOL-034:**
   - Terminar G0: capturar cola, letras, artista, ecualizador y ajustes de Metrolist (los iconos inferiores del reproductor estaban bajo la zona de navegación; usar otra vía de navegación).
   - G1: crear módulos `:core:innertube` (mover `InnerTubeClient`, `NewPipeResolver`, modelos) y `:feature:music`; `compileDebugKotlin` verde sin cambio visible.
3. Después: bloques M, N, O, P, Q (YT Music) y luego bloques viejos A–K.
4. Falta la aprobación de Hernán de SOL-032/033/035/036/037/038/039 (si dice OK, marcar `hecho` con evidencia).

## Comprobaciones hechas

- `assembleDebug` → BUILD SUCCESSFUL tras cada lote; último APK instalado (`adb install -r` Success).
- Verificado en dispositivo: Siguiente/Anterior audio (pasó de «Pa' Que La Pases Bien» a «Dices (Remix)»; Anterior reinicia si >3 s), bloqueo con reproductor sobre keyguard (`isKeyguardShowing=true`, `mCurrentFocus=LockScreenPlayerActivity`), deslizar sobre portada desbloquea (`isKeyguardShowing=false`), tocar zona central de huella desbloquea y cierra la vista, cola abierta con 4+ canciones y disco a 128 dp, primer arranque abre `PermissionsEditorActivity` y el segundo va a `MainActivity`.

## Pendientes generales (tablero: 36 solicitudes → 25 pendientes / 10 en-curso / 1 hecho)

- **SOL-034** YT Music (G0→G1→M–Q) y **SOL-032/033/035/036/037/038/039** solo aprobación.
- Bloques viejos: A2; B5; prueba C; D1/D3/D4/D5/D7–D8; E4; F4; H1–H4/H6–H9; I1–I10; J1–J5; L1/L4; K1–K2; verificación contador/exportación/caché; bug `&amp;` en títulos.
- Solicitudes viejas 001–020 y 028.
- No se creó commit ni push hoy.

---

## 2026-12-17 — cierre parcial R+S y 1.9.0 instalado

- Cerradas como `hecho` con validación en el Xiaomi 12 y aprobación de Hernán: SOL-032, SOL-033, SOL-035, SOL-036, SOL-037 y SOL-039 (ver sus §5).
- Instalado el APK release **1.9.0** (`versionCode 11`) en el Xiaomi 12 (el teléfono quedó sin VaultTube; `adb install` → Success). Primer arranque: permisos MIUI + onboarding; appops 10008/10017/10020/10021 en allow.
- **SOL-038** (pantalla de bloqueo) sigue pendiente de prueba y aprobación; por eso SOL-040 queda `en-curso`.
- Git: `master` con cambios de R+S + G1 en stage (sin commit ni push desde el 2026-12-16).
- Próximo: probar SOL-038 y luego SOL-034 (G0 → G1 → M–Q).

---

## 2026-12-18 — Plan Metrolist: A1 hecho y A2 parcial

- **Plan vigente:** `~/.commandcode/plans/vaulttube-plan-metrolist-2026-12-17.md` (aprobado, con casillas).
- **Solicitudes nuevas:** SOL-044 (reproductores Metrolist en YT Music + nuevo reproductor de YouTube compartido), SOL-045 (Material You desde la portada en toda la app), SOL-046 (onboarding interactivo con live preview).
- **Estudios:** INV-2026-12-17-004 (mejoras), 005 (Inicio de Metrolist), 006 (ajustes de Metrolist: mini reproductor, portada, navegación y gestos, estilo del reproductor, contenido, inicio y biblioteca, letras). G0 capturado (capturas y vídeos en scratchpad; pendiente copiarlos al expediente).
- **Hecho en código (compilado e instalado debug antes de desconectar el teléfono):**
  - A1: tema dinámico desde la paleta de la portada (`OMediaPlayerTheme(artworkPrimary, artworkSecondary)` + `MainActivity` con `ArtworkColors.rememberArtworkColors(artworkUri)`). Falta transición animada 250–300 ms y comprobar vídeo/YouTube.
  - A2 parcial: Glass/Editorial/Swiss con transporte Metrolist (Anterior · Pausar ancho · Siguiente) y fila inferior (Fila · Temporizador · Aleatorio · Letras · Repetir · Añadir a lista · Más) — `PlayerSkinActions.onOpenSleepTimer/onOpenMore` cableados desde AudioPlayerContent/AudioPlayerScreen; mini reproductor «expresivo» (portada circular + anillo de progreso + giro + tap=play/pausa); transporte de vídeo local (Fullscreen · ↺10 · Pausar ancho · ↻10 · mute).
  - **Último cambio SIN compilar:** botón Compartir en `AudioPlayerTopBar` (AudioPlayerLayouts.kt).
- **Shorts:** SOL-001, 004, 007, 009, 010 → `descartado` por ahora (apartado y reproductor propios más adelante). Tablero: 3 pendiente / 8 en-curso / 24 hecho / 5 descartado.
- **Teléfono desconectado** (ADB sin dispositivos). Compilar: `gradlew.bat :app:assembleDebug`; instalar: `adb install -r app\build\outputs\apk\debug\app-debug.apk`.
- **Pendiente de A2/A3:** cabecera con píldora Canción|Vídeo + TV, portada grande, título/compartir/me gusta, estilos de barra (Estándar / buffer / Wavy / Delgado / Ondulado), fila completa; reproductor de YouTube compartido (A3); luego A4 (27 apartados) → A5–A9 → Fase B (B1–B7).

**Frase para reanudar:** «VaultTube: lee el plan vaulttube-plan-metrolist-2026-12-17.md y el ESTADO-PARA-REANUDAR del 2026-12-18; retoma A2: compila el botón Compartir pendiente y termina el reproductor estilo Metrolist.»

---

## 2026-12-18 — guardado y subida a git (SOL-047, SOL-048)

- **SOL-047** (`solicitudes/2026-12-18-047.md`): retomar A2. `gradlew.bat :app:compileDebugKotlin` → **BUILD SUCCESSFUL** (el botón Compartir en `AudioPlayerTopBar` compila). A2 sigue `en-curso`: falta cabecera Canción|Vídeo + TV, portada grande, estilos de barra y comprobar en teléfono.
- **SOL-048** (`solicitudes/2026-12-18-048.md`): Hernán pidió subir al git todo lo trabajado hoy, **sin sacar release ni versión**.
- **Git:** commit + push a `origin/master` (`wonk3210123-ship-it/VaultTube`) con todo el árbol de trabajo pendiente (R+S, pantalla de bloqueo SOL-038, G1 módulos, A1, A2 parcial, previews debug) y copia del expediente en `docs/reportes/VaultTube/`.
- **Sin release:** no se tocó `versionCode`/`versionName` ni se generó APK release. El teléfono está desconectado (ADB sin dispositivos).
- **Mañana:** terminar A2 (cabecera Canción|Vídeo + TV, portada grande, estilos de barra), verificar y luego sacar la versión/release.

---

## 2026-12-18 — cierre de A2 (SOL-051): `hecho`

- **A2 del plan Metrolist CERRADO** — casilla `[x]` en `~/.commandcode/plans/vaulttube-plan-metrolist-2026-12-17.md`, con evidencia en **SOL-051 §5** y **SOL-049 §5**. SOL-051 pasa a `hecho` con **6/6 criterios** evidenciados (vídeo local `vt12_*`; YouTube `vt13_*`; greps de los puntos 6/8/14 re-verificados sobre el repo; aprobación literal de Hernán del 2026-12-18 «Aprobar y cerrar (Recommended)»). APK probado: `versionCode 11` / `versionName 1.9.0`, `lastUpdateTime=2026-12-18 15:42:08`, sin recompilar ni reinstalar.
- **Mini reproductor «expresivo», fila inferior y «Pausar ancho» ya estaban hechos** antes de SOL-049/SOL-051 (ver la entrada del 2026-12-18 «A2 parcial»); decisión de Hernán: se cierran en otra solicitud.
- **SOL-049 intacta:** sigue `pendiente` en el tablero; su bloque A2 queda cubierto por SOL-051 según la nota de remisión de `REPORTES.md` (opción A).
- **Tablero tras el cierre:** 5 pendiente / 8 en-curso / 25 hecho / 0 bloqueado / 5 descartado (43 solicitudes).
- **Siguiente:** **A3** — nuevo reproductor de YouTube inspirado en Metrolist, compartido con el de música (la diferencia es el apartado de la barra inferior). Anotado para A3: `Response code: 403` transitorio de `googlevideo` en un vídeo de YouTube (reprodujo al reintentar; el reproductor de YouTube no se toca en A2).
- **Sin commit ni push en esta fase** (la fase 6 no toca código ni `versionCode`/`versionName`); lo hace el paso siguiente.

---

## 2026-12-18 (tarde/noche) — lote A3–A7 en curso, SOL-053 (`&amp;`) y tramo 0 aprobado

- **Plan vigente:** `~/.commandcode/plans/vaulttube-plan-metrolist-2026-12-17.md` (abierto en VS Code; A1, A2 y A3 `[x]`; A5 6/7; A6/A7 con código hecho y verificación pendiente).
- **SOL-052 (en-curso, 49 criterios):** lote A3+A5+A6+A7, sin versión.
  - **A3: 16/16 `[x]`**, aprobado por Hernán («Aprobar A3 y seguir») y `[x]` en el plan.
  - **A5: 6/7 `[x]`** (17, 18, 19, 20, 21, 23). **22 (háptica)** corregido en código (`Haptics.kt` con el `Vibrator` de la app, permiso `VIBRATE`, ajuste «Vibración al pulsar» en Ajustes > Apariencia) — falta instalar y reverificar.
  - **A6 (24–29) y A7 (30–35):** código hecho y compila; verificación en dispositivo interrumpida (teléfono en uso) → pendiente.
  - **Tramo 0 (43–47):** Hernán aprobó («el tramo 0 lo apruebo»; SOL-031 puntos 10 y 11 → «Sí a las 2»: bastan las 4 piezas y autoriza la Opción B). Falta la evidencia: capturas de teléfono (biblioteca, vertical/horizontal, feed), captura del panel *Compose Preview*, `git status` limpio tras el commit y confirmación del punto 9 de SOL-031.
  - **APK debug del lote:** `app\build\outputs\apk\debug\app-debug.apk` compilado 21:19; `versionCode 11` / `versionName 1.9.0` sin tocar. Último instalado en el Xiaomi 12: `lastUpdateTime 2026-12-18 20:48:36` (sin las correcciones de háptica, mini reproductor y `&amp;`).
- **Cambios de código SIN COMMIT:** 28 archivos modificados + 3 nuevos (`media/RemoteNowPlaying.kt`, `ui/common/MiniPlayerGestures.kt`, `ui/feature/player/MetrolistPlayer.kt`) — ver `git status`. `:app:compileDebugKotlin` y `:app:testDebugUnitTest` en verde.
- **Correcciones de incidencias del día (sin verificar en teléfono):** píldora duplicada (`showModePill`), título de la cola en YouTube (`RemoteNowPlaying`), mini → reproductor compartido, Auto-PiP suscrito, gesto de portada (`pointerInput(Unit)` + `rememberUpdatedState`), háptica (criterio 22), tap del mini reproductor (`MiniPlayerGestures.kt`), título `videoplayback` en el mini (`titleOverride`), bug `&amp;` en títulos (`InnerTubeClient` + `MetadataCleaner` + tests unitarios nuevos).
- **SOL-053 (en-curso):** bug `&amp;` arreglado y documentado; pendiente verificación en teléfono y aprobación.
- **SOL-050 (en-curso):** código de la pantalla de prueba entregado en chat (archivo `ui/preview/PreviewSandbox.kt` ya en repo); falta que Hernán lo vea en Android Studio y apruebe.
- **Teléfono:** desconectado de ADB al final (Hernán lo estaba usando). Ajustes restaurados: `accelerometer_rotation=1`, `user_rotation=0`, `Orientación del reproductor=Bloqueado`, `haptic_feedback_enabled=0`.
- **Qué falta al retomar:**
  1. Conectar el Xiaomi 12 (`7fa52416`), `adb install -r app\build\outputs\apk\debug\app-debug.apk`, reverificar A5-22 (háptica), verificar A6 (24–29) y A7 (30–35), pegar evidencia en SOL-052 §5 y marcar casillas.
  2. Tramo 0: capturas (biblioteca, vertical/horizontal, feed) + panel *Compose Preview*; `git status` limpio tras el commit; confirmar punto 9 de SOL-031 (vio las 4 previews).
  3. Cierre SOL-052: aprobación de Hernán (49) → `hecho`; copiar el expediente a `docs/reportes/VaultTube/`; **un solo commit + push** a `origin/master` (`wonk3210123-ship-it/VaultTube`) sin release ni cambio de versión; actualizar `REPORTES.md`, el plan y esta hoja.
- **Frase para reanudar:** «VaultTube: lee SOL-052 §4/§5 y ESTADO-PARA-REANUDAR (2026-12-18 tarde); conecta el Xiaomi 12, instala el APK debug 21:19 y completa A5-22, A6 y A7; luego tramo 0 y commit».

---

## 2026-12-19 — SOL-054 (prueba en teléfono, parcial) y SOL-055 (Y0 réplica YouTube, en curso) — GUARDADO ANTES DE REINICIAR PC

- **SOL-054** (`solicitudes/2026-12-19-054.md`, título «prueba todo en el telefono») — **parcial, en-curso**:
  - APK debug compilado 11:23 (35 794 677 bytes) e instalado en `7fa52416` (`lastUpdateTime=2026-12-19 11:23:32`, `versionCode=11` / `1.9.0`).
  - Verificado: **A5-22 háptica** (pulsar Anterior → `dumpsys vibrator_manager`: `uid: 10439, opPkg: com.vaulttube.app`, 20 ms; ajuste «Vibración al pulsar» capturado ON); **A6 24–29**; **A7 30–35**; §4 de SOL-052 actualizado en el **plan** (`A5`, `A6`, `A7` → `[x]`, con evidencia 2026-12-19 y nota «pendiente aprobación literal de Hernán (SOL-054)»).
  - Evidencia en `estudios/capturas-2026-12-19/` (00–28 + `a6_*` grabaciones + dumps).
  - **Incidencia abierta:** el mini reproductor de YouTube sigue mostrando `videoplayback` (screenshot 24/26) aunque el reproductor muestra el título correcto; `NowPlayingBar.titleOverride`/`RemoteNowPlaying` no surte efecto en ese caso — investigar (hipótesis: `currentMediaItem.mediaId` no es `vaulttube://youtube/…` en ese punto).
  - Datos sueltos: YouTube crudo devuelve algún título con `& amp;` (dato de YouTube, no del app). Entidades numéricas `&#128184;` sin decodificar en títulos del feed (anotado).
  - **Basura en el teléfono:** sigue activado «Respetar la posición del intérprete» ON y «Familia de fuente (opcional)» = `NoSuchFontXYZ` (de A7-34/35) — **restaurar** a OFF / «Sistema». `animator_duration_scale` ya restaurado a `1`.
  - **Pendiente SOL-054:** aprobación literal de Hernán, pegar evidencia formal en SOL-052 §4/§5 y SOL-053, tramo 0 (capturas biblioteca/feed ya hay; vídeo vertical/horizontal desde `a3d_*`), copy expediente a `docs/reportes/`, commit + push.
- **SOL-055** (`solicitudes/2026-12-19-055.md`, literal: «en el apartado de youtube quiero que tenga la experiencia tal cual la tiene youtube…») — **Y0 en curso**:
  - Decisiones de Hernán: **Shorts incluido**; **por bloques**; **arrancar Y0 + Y1**; **cero publicidad** (no se replican tarjetas «Patrocinado»); **medir cada apartado (px→dp a 440 dpi) y documentar la acción de cada botón**.
  - Capturas de la app oficial (`com.google.android.youtube`) en `estudios/capturas-2026-12-19-youtube-oficial/`: `01_inicio`, `02_inicio_feed`, `03_inicio_scroll2`, `04/05 mix`, `06_inicio_scroll`, `07` (anuncio pre-roll — se ignora), `08_watch_page`, `09_watch_controles`, `10_watch_descripcion`, `11_comentarios`, `11a_cerrado`, `12_compartir` (hecho, sin revisar).
  - Mediciones ya tomadas del watch page (440 dpi → /2.75): reproductor `[0,87][1080,695]` = 393×221 dp (16:9); fila de acciones: youtuber avatar `[33,883][121,1015]` 32×48 dp, pill campanita `[143,907][298,995]` 56×32 dp, 5 botones 👍👎↗✨⋮ `113×132 px = 41×48 dp`; barra de tiempo `[0,643][1080,742]` 36 dp; chips cabecera 132 px = 48 dp; iconos cabecera 132×132 px = 48×48 dp; bottom nav ítems 270 px ancho.
  - `uiautomator dump` **se cuelga** mientras hay vídeo/animación en pantalla: pausar el vídeo antes de dumpear (usar capturas para navegar). Helper: `scratchpad\tapnode.ps1` (toque por texto/desc; usado con la app oficial).
  - **Falta de Y0:** terminar capturas/medidas de: hoja Compartir, menú ⋮ (Más acciones), 👍/👎 estados, mini reproductor (back a inicio), búsqueda (campo, sugerencias, recientes), resultados + filtros (Vídeos/Canales/Listas), canal (pestañas), Suscripciones, Shorts, Tú (Ver más tarde/Me gusta/playlists), notificaciones (campana 9+), menú de avatar/ajustes; gestos/animaciones (grabaciones). Escribir `estudios/2026-12-19-inv-007.md` con todo eso.
  - **Y1 (Inicio/feed) NO iniciado** (ni código).
  - **Telefóno ahora mismo:** en YouTube oficial, hoja «Compartir» abierta (captura 12 tomada), vídeo «10 Años de BATTLEFIELD 1» pausado/abierto.
- **Frase para reanudar:** «VaultTube: lee SOL-055 y el ESTADO 2026-12-19; retoma Y0 de YouTube oficial (capturas 12_compartir en adelante) y luego Y1 feed; recuerda restaurar en el teléfono "Respetar la posición del intérprete" OFF y "Fuente de las letras" Sistema».**
- **PC reiniciada por Hernán el 2026-12-19 (tras este guardado).** Nada en curso: sin builds, sin tareas de background.

---

## 2026-12-24 — SpotyRip 2.0.0: reskin cerrado (SOL-059 `hecho`)

- **SOL-059** (`solicitudes/2026-12-24-059.md`) **`hecho`** con aprobación literal de Hernán «si vale cierralo». Reskin completo de SpotyRip 2.0.0 sobre `ui/`: `ui/theme/spotirip/SpotyRipKit.kt` (8 componentes), `SpotyRipComponents.kt` ampliado, 31 imports en 28 archivos, 0 `Color(0x` heredados fuera de exentos, hex a tokens, 3 pieles con paleta SpotyRip, contador Audios/Vídeos y fila de artista corregidos, 6 defectos visuales corregidos tras la prueba en dispositivo.
- **Builds:** `:app:compileDebugKotlin` OK, `:app:testDebugUnitTest` 89/0, `:app:assembleDebug` OK (33 197 526 B, 11:47:36). APK debug 2.0.0 (`versionCode 12`) instalado en el Xiaomi 12 por USB `7fa52416` (`lastUpdateTime=2026-12-24 11:47:58`). Sin versión ni release nuevos (P-1).
- **Capturas:** `capturas/2026-12-24-sol059/` (01–12, 15 y 21 del build final; 13–14 y 16–20 del build previo; 22–24 de la prueba de interruptores).
- **Seguimientos menores (SOL-059 §5):** re-capturar 13/14 y 16–20; el badge de duración de 5 caracteres se parte en dos líneas; ajenos: títulos en Historial/mini/Cola, botón Volver de Descargas, bloqueo con PIN/patrón, letra de ÓXIDO no hallada en lrclib; probar bloqueo de carpetas, editar perfil y descarga real.
- **SOL-058** queda `en-curso` con la aprobación literal registrada en su §5.
- **Release 2.0.1 publicado** (pedido por Hernán «sube el releases cuando termines»): `versionName 2.0.1` / `versionCode 13`, commit `716a7cc`, tag `v2.0.1`, APK firmado (CN=VaultTube, SHA-256 `881A…`), asset `SpotyRip-2.0.1.apk` en https://github.com/wonk3210123-ship-it/VaultTube/releases/tag/v2.0.1 · `CHANGELOG.md` actualizado.
- **Git:** commits `feat(ui): ...` (`8e2ff64`), `docs(reportes): SOL-059`, `chore(release): SpotyRip 2.0.1` (`716a7cc`) + tag `v2.0.1` y push a `origin/master` (`wonk3210123-ship-it/VaultTube`).

---

## 2026-12-27 — SOL-060 Etapa A parcial (sin Xiaomi 12)

- **SOL-060** (`solicitudes/2026-12-27-060.md`, «vamos con spotyrip de vaultube») **`en-curso`**. P-1 = «la 1 y luego la 2» (Etapa A = cerrar la cola de SpotyRip; después Etapa B = réplica 1:1 de los layouts de `docs/diseno-spotirip/mockup.html`), P-2 = sí (SOL-058 a `hecho`), P-3 = solo commit a `master`, P-4 = Xiaomi 12 por USB (pero **desconectado hoy por decisión de Hernán**: «haz todo lo que puedas y al final haces la prueba en mi fon»).
- **Hecho (sin teléfono):** badge de duración en una línea en `MediaListCards.kt` (`maxLines = 1`, `softWrap = false` en `AudioListItem:673-674` y `VideoListItem:326-327`), commit `0cec81f`; `assembleDebug` → **BUILD SUCCESSFUL** (26 s); `testDebugUnitTest --rerun` → **BUILD SUCCESSFUL**, **89 tests, 0 fallos, 0 errores** (15 XML); diff acotado (solo `MediaListCards.kt`, `app/build.gradle.kts`, `data/**`, `AppSection.kt` y `Color.kt` sin diff; `Color(0x` = 64 en los 3 exentos); **SOL-058 a `hecho`**; SOL-059 §5 anotado; `REPORTES.md`, esta hoja, copia en `docs/reportes/VaultTube/`; commit `docs(reportes): SOL-060` y push. **Versión sin tocar** (`2.0.1` / `13`), sin tag ni release.
- **Pendiente del Xiaomi 12 (puntos 2–8 de SOL-060 §4):** ver el badge en una fila de audio, re-capturas `13_piel_editorial.png`, `14_piel_swiss.png` y `16–20` (`capturas/2026-12-27-sol060/` tiene 3 de las 8: `17_listas_playlists.png`, `18_historial.png`, `19_descargas.png`; `extra_badge_duracion.png` es la pantalla de seguridad de MIUI de «Peanuts Native», no de SpotyRip), y las 3 pruebas (bloqueo de carpetas, editar perfil, descarga real). Después: **Etapa B (puntos 14–25)** — réplica 1:1 del mockup; no se inicia hasta que 1–13 estén `[x]`.
- **Frase para reanudar:** «VaultTube: lee SOL-2026-12-27-060 §4/§5 y este ESTADO (2026-12-27); conecta el Xiaomi 12, instala el APK debug y cierra los puntos 2–8 (badge, re-capturas 13/14 y 16–20, bloqueo de carpetas, editar perfil, descarga real); luego aprueba la Etapa A y arranca la Etapa B (réplica 1:1 del mockup)».

---

## 2026-12-27 (cierre del día) — SOL-060: Etapa A completa en el Xiao + Etapa B en 3 commits (sin push aún)

- **Estado:** `SOL-2026-12-27-060` **`en-curso`** — 18/25 criterios `[x]`, 4 `[~]`, 3 `[ ]`. **Pendiente:** re-capturar `01_inicio.png`, checklist punto 20 en el Xiao, aprobación literal de Hernán; después render `hecho`.
- **APK:** debug de Etapa B compilado 13:47 (34 031 410 B) e instalado en el Xiaomi 12 `7fa52416` a las **14:16:47** (`versionName 2.0.1`, `versionCode 13`). Sin versión, tag ni release nuevos (P-3).

### Commits locales en `master` (pendientes de push al cerrar con `docs(reportes): SOL-060`)
| Commit | Contenido |
|---|---|
| `0cec81f` | `fix(ui): badge de duracion en una linea en filas de audio y video` (Etapa A: `MediaListCards.kt` `AudioListItem:673-674`, `VideoListItem:326-327`) |
| `91e3d02` | `feat(ui): spotyrip replica inicio y biblioteca (SOL-060 etapa B lote 1)` — 14 archivos +390/−32 |
| `b3b9e7d` | `feat(ui): spotyrip replica reproduciendo y ajustes (SOL-060 etapa B lote 2)` — 12 archivos +554/−176 |
| `0d3f2a5` | `feat(ui): spotyrip replica buscar en Explorar de YT Music (SOL-060 etapa B lote 3)` — 9 archivos +383/−11 |

Build `assembleDebug` OK y `testDebugUnitTest` **89/0** tras los 3 lotes; `Color(0x` = 64 en los 3 exentos; sin diff en `build.gradle.kts` (2.0.1/13), `data/**`, `AppSection.kt` (4 secciones), `SectionBottomBar.kt`, `PlayerSkinLayouts.kt`.

### Etapa A en el Xiaomi 12 (puntos 1–13)
- `[x]` 1, 3–13. **`[ ]` 2** (el badge se lee en una línea, pero queda anclado abajo-izquierda sobre la miniatura, no a la derecha).
- Re-capturas en `capturas/2026-12-27-sol060/`: `13_piel_editorial.png` (DEFECTO: título cortado/solapado con el corazón), `14_piel_swiss.png` (ok), `16_mi_musica.png`, `17_listas_playlists.png` (contador «0 elementos» con 4 playlists: preexistente), `18_historial.png`, `19_descargas.png`, `20_cola.png` (nombre crudo: preexistente), `21_letras.png`.
- Pruebas: (a) bloqueo con archivo (`28`–`30d`: PIN 1234, archivo bloqueado, PIN pedido al reabrir, desbloqueado, revertido a `Ninguno`), (b) editar perfil y revertido (`22`–`24`), (c) **descarga real 100 %** (`31_prueba_c_descarga_100.png`, `32_prueba_c_en_biblioteca.png`; `/sdcard/Music/VaultTube/Dices (Remix) (feat. Arcangel & amp; Wisin).m4a`, 4 438 246 B, 14:12:55).
- Teléfono restaurado: bloqueo `Ninguno`, 0 bloqueados, perfil original, piel **Glass**, vista de Vídeos en rejilla. Queda el fichero descargado (no se borra). Temporales `_tmp*` borrados.

### Etapa B (réplica 1:1 de `docs/diseno-spotirip/mockup.html`)
- Decisión P-5 de Hernán: pantalla «Buscar» → pestaña **Explorar** de YT Music (`MusicExplore` en `YouTubeScreen.kt` ~:2615-2792), sin 5.ª sección (`AppSection` sigue en 4).
- **Capturas etapa-b** (`capturas/2026-12-27-sol060/etapa-b/`, build Etapa B instalado): `02_buscar_explorar.png`, `03_biblioteca.png`, `04_reproduciendo.png`, `05_ajustes.png` — verificadas con dump (textos «Buscar», «Explora todo», «Búsquedas recientes», «Tu biblioteca», «SpotyRip · Reproduciendo», «Letra | Cola | Dispositivo», «Reproduciendo en 2201123G», «APARIENCIA», «Biblioteca local · 174 audios»).
- **`01_inicio.png` quedó SOBRESCRITA por error** (último toque de adb cuando el teléfono ya estaba en otra app: Stickify Maker) → **re-capturar**: abrir VaultTube → sección **Reproductor** → chip **Audios** (saludo «Buenas tardes» + «Reproducido recientemente» + «Hecho para ti»).
- Puntos: `[x]` 15, 17, 18, 21, 22, 25 · `[~]` 16 (chips Álbumes/Artistas sin captura; contador «0 elementos»), 19 (8 de 9 componentes en `ui/feature`; `SpotyNavigationBar` en `ui/navigation/SectionBottomBar.kt:170/175`), 20 (7 de 11 funciones con evidencia; faltan vídeo, mini de audio, mini de vídeo y las 4 secciones), 23 (4 de 5 capturas + literal `Color(0x` 64/3) · `[ ]` 14 (`01_inicio.png`), 24 (aprobación literal de Hernán).
- Notas de ejecutores: «Modo Focus» pasó del top a la hoja «Más»; tarjeta de perfil en Ajustes con chevron sin destino; «Dispositivo» del dock es informativo; categorías de Explorar conectadas a búsqueda/filtros/`onOpenDownloads`; «Búsquedas recientes» lee `SharedPreferences("yt_searches"/history)`.

### Cómo reanudar mañana (2026-12-28)
1. Leer `REPORTES.md` (última entrada SOL-060) y `solicitudes/2026-12-27-060.md` §5 (`Próximo (2026-12-28)`).
2. Conectar el Xiaomi 12 (`7fa52416`): APP ya instalada 2.0.1/13 Etapa B (build 13:47, instalado 14:16:47). Re-capturar **`01_inicio.png`** (Reproductor → chip Audios) y guardarla en `capturas/2026-12-27-sol060/etapa-b/`.
3. Checklist del punto 20 en el Xiao: reproducir **vídeo**, **mini de audio**, **mini de vídeo**, **las 4 secciones** (faltan evidencias) + `Color(0x` literal 64/3.
4. Decidir con Hernán el punto 2 (badge a la derecha o dejarlo aceptado) y la errata del punto 17 (el mockup no trae «descarga» en el dock: son Letra, Cola, Dispositivo).
5. Aprobación literal de Hernán → marcar SOL-060 `hecho`, actualizar `REPORTES.md` (recuento: `hecho` 28→29, `en-curso` 16→15, 54 solicitudes), copiar expediente a `docs/reportes/VaultTube/`, commit `docs(reportes): SOL-060` y **push a `origin/master`** (los 3 commits `91e3d02`/`b3b9e7d`/`0d3f2a5` + el commit de docs están en local sin subir).
- **Frase para reanudar:** «VaultTube: lee SOL-2026-12-27-060 §5 y este ESTADO (2026-12-27 cierre); conecta el Xiaomi 12, re-captura `01_inicio.png` (Reproductor → chip Audios), completa el checklist del punto 20 (vídeo, mini de audio, mini de vídeo y 4 secciones) y pide la aprobación de Hernán; luego cierra SOL-060 como `hecho` con push».

---

## 2026-12-30 — SOL-062: F1 completo en código (B/C/D/E/F), instalado, sin F2

- **SOL-062** (`solicitudes/2026-12-29-062.md`) §5.5–§5.6 actualizadas. Checklist `~/.commandcode/plans/vaulttube-rediseno-checklist.md` al día (F1-B..F1-F en `[~]` = en código, falta probar en teléfono).
- **Commits en `origin/master`** (`wonk3210123-ship-it/VaultTube`):
  - `91ddeca` F1-B detalle: ExoPlayer embebido + auto-play, capítulos con seek, velocidad/calidad, «2.º plano», fin de vídeo.
  - `549c3d8` F1-B sesión: login WebView + cookies (SAPISIDHASH), like/dislike reales, comentarios con respuestas y publicación.
  - `4a61431` F1-C búsqueda a pantalla completa (chips Todo/Vídeos/Cortos/Canales/Listas, voz, historial, infinito, debounce 280 ms).
  - `3fffd16` F1-D ficha de canal (pestañas + Suscribir) y página de playlist/mix (Reproducir todo · Aleatorio · Descargar todo).
  - `be56402` F1-E Shorts rail completo (canal, ♥, comentarios, doble toque), Suscripciones/Historial con sesión + respaldo local, Ver más tarde / Mis listas y crear lista.
  - `a0818b6` F1-F rendimiento US-20: caché L1 RAM + L2 disco con SWR, dedupe, prefetch 30 %, miniaturas al slot, instrumentación `VT_PERF` t0→t3.
  - `125f96f` docs(reportes): SOL-062 F1 completa en código.
- **Build/tests:** `assembleDebug` BUILD SUCCESSFUL; `testDebugUnitTest --rerun` → **97 tests / 0 fallos**.
- **Teléfono:** APK debug instalado en Xiaomi 12 `7fa52416` por **USB** (`adb -s 7fa52416 install -r` → Success) el 2026-12-30. **Sin pruebas funcionales nuevas ni capturas todavía** (el teléfono estaba bloqueado al compilar; Hernán se iba).
- **F2 NO ejecutada** por indicación de Hernán («no hagas f2»). Queda pendiente: completar YT Music (Artistas/Historial Spotify, colecciones con pantalla propia, descarga real probada, pulir UI).
- **Frase para reanudar:** «VaultTube: lee SOL-062 §5.5–§5.6 y este ESTADO (2026-12-30); prueba en el Xiaomi 12 F1-B..F1-F (login WebView, likes/comentarios, capítulos, búsqueda, canal/playlist, Shorts, Ver más tarde, `adb logcat -s VT_PERF`) y captura evidencias; si todo pasa, aprobación de Hernán y seguir con F2 (YT Music)».

---

## 2026-12-30 (noche) — SOL-064: barra inferior fija (`hecho`)

- **SOL-064** (`solicitudes/2026-12-30-064.md`): la barra de 4 secciones queda fija y visible (sin auto-ocultarse); se oculta solo con el mini reproductor activo, en Shorts y dentro del reproductor a pantalla completa (`showSectionBar = false` en `AudioPlayerLayouts.kt` y `VideoPlayerScreen.kt`); fix de `MiniPlayerGestures.kt` para que X/♥/play del mini no abran también el reproductor. Build OK, `testDebugUnitTest` **97/0**, instalado en el Xiaomi 12 por Wi-Fi, capturas en `capturas/2026-12-30-sol063/`; aprobación literal «Aprobar y cerrar SOL-064 (Recommended)».
- **SOL-063** (`solicitudes/2026-12-30-063.md`, «spotyrip»): registrada; prueba de F1 iniciada en el Xiaomi 12 y **en pausa** (sin resultados concluyentes todavía; el teléfono está conectado por Wi-Fi `adb-7fa52416-lYS8us…`).
