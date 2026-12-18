# VaultTube — Punto de guardado para reanudar

**Guardado:** 2026-12-16 19:47 · **Perfil:** Hernán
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
