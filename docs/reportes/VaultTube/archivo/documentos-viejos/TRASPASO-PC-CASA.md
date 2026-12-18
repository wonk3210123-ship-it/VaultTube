# Traspaso — continuar en la PC de casa

> Estado al cerrar la sesión del 7 de diciembre de 2026.
> HEAD en `origin/master`: `17637fc`. Todo commiteado y pusheado, sin divergencia.

> **Actualización 2026-12-07 (PC de trabajo):** el primer paso (`compileFastDebugKotlin`)
> **fallaba** en `e19e913`. Ya está corregido: import de `longPreferencesKey`, rama
> `MOST_PLAYED` en `HomeScreen`, y `weight` fuera de `Row` en `MusicPlayerControls`.
> En esta PC —con JDK 21 y Gradle 9.8.2— compilación en verde y **75/75 tests**.
> Queda pendiente en la PC de casa solo la prueba en teléfono (instalar `-r` encima y
> comprobar historial/estadísticas por la migración Room 16→17).

## 1. Primer paso obligatorio: compilar

```powershell
cd C:\vt
git pull origin master
$env:PATH = "C:\Program Files\Android\Android Studio\jbr\bin;$env:PATH"
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:test
```

Si algo falla, el orden de sospecha de esta sesión es:

1. **`PlaybackService.kt`** — se añadieron `setWakeMode`, `setPauseAtEndOfMediaItems`,
   `setAudioAttributes` en caliente y la persistencia de la cola.
2. **`AppDatabase.kt`** — migración Room 16→17. Si falla, revisar primero aquí.
3. **`MusicPlayerControls.kt`** (nuevo) — usa `PlaybackModeButton` con el parámetro
   nuevo `activeColor`.
4. **`ui/navigation/*.kt`** (cuatro archivos nuevos) — no están conectados a nada
   todavía, así que si fallan es un problema de imports, no de lógica.
5. **`Type.kt`** — `DisplayType` y `formatCompactCount`, aditivos.

## 2. Prueba de datos (la única que puede romper algo)

**Instalar la actualización ENCIMA de la app existente, nunca instalación limpia.**

```powershell
.\gradlew.bat :app:assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
```

Comprobar después de abrir: el **historial** y las **estadísticas** anteriores siguen
ahí. Si desaparecen, la migración 16→17 está mal y hay que revisarla antes de seguir.

## 3. Pruebas de la Fase 0

| Qué | Cómo |
|---|---|
| Segundo plano | Reproducir, salir de la app, deslizarla fuera de recientes → sigue sonando |
| Pantalla apagada | Bloquear 10 minutos → no se corta |
| Cola restaurada | Matar la app desde ajustes y reabrir → vuelve la pista y la posición |
| Play centrado | Abrir reproductor local y de YT Music → el play queda al centro, no corrido |
| Error real | Provocar un error cualquiera → el rojo es rojo, no el acento |
| Logo | Ver el icono en el launcher, en Ajustes y en la barra de estado |
| Guía de batería | Ajustes → Batería y segundo plano → el botón abre los ajustes del sistema |

## 4. Qué está hecho

### Fase 0 — Cimientos (12/12)
- **VT-200** `onTaskRemoved` ya no mata el servicio con reproducción; `START_STICKY`.
- **VT-201** `setWakeMode(WAKE_MODE_NETWORK)` + permiso `WAKE_LOCK`.
- **VT-202** Wi-Fi lock descartado: el wake mode ya lo cubre (verificado en la doc de
  Media3 1.11).
- **VT-203** Cola completa, índice y posición persistidos y restaurados.
- **VT-204** `MusicPlayerControls` único, play centrado en un `Box`.
- **VT-205** `SeekBarStyle` tipado + `setSeekBarStyle` que no existía.
- **VT-206** `play_stats` con `artworkUri` y `albumId`, migración 16→17.
- **VT-207** Orden «más reproducido» (A-Z y duración ya estaban).
- **VT-208** Foco de audio configurable y gapless.
- **VT-209** Guía de batería por marca.
- **VT-210** 22 funciones de YouTube a `internal` (traslado físico en fase 8).
- **VT-211** `DisplayType` y `formatCompactCount`.

### Fase 1 — Identidad visual (completa)
- Paleta `VaultPalette` en OKLCH: violeta `#6D5AE6`, cian `#22D3EE`, magenta `#E0479E`.
- Logo bóveda-vinilo en `ic_launcher_foreground.xml` y `ic_vault_symbol.xml`.
- Fondo del icono con degradado armónico.
- Color de error real (antes se sobrescribía con el acento).

### Fase 2 — Navegación (parcial)
- Creados: `AppSection` con `paged`, `SectionScrollGate`, `SectionBottomBar`,
  `SectionSwitcherSheet`, `SectionPager`.
- **Falta:** conectarlos en `MainActivity`, sustituyendo el `when (section)` y el
  `NavigationBar` actual.

## 5. Qué falta, en orden

| Fase | Ítems | Riesgo sin compilar |
|---|---|---|
| 2 (cerrar) | conectar piezas en `MainActivity` | Alto: 100+ líneas, llaves ya desalineadas |
| 3 | Preferencias + onboarding | Medio: archivos nuevos |
| 4 | Reproductor | Alto: toca 3 pantallas grandes |
| 5 | Mini reproductor | Medio |
| 6 | Volumen, favoritos, EQ | Medio + migración Room 17→18 |
| 7 | Biblioteca | Alto: `HomeTabPager` es grande |
| 8 | YouTube | Muy alto: 2359 líneas |
| 9 | YT Music | Alto |
| 10 | Búsqueda | Medio |
| 11 | Mi música / Recuerdos | Alto: diseño nuevo |
| 12 | Barras de progreso | **Bajo**: archivos nuevos aislados |
| 13 | Temas avanzados | Medio |
| 14 | Accesibilidad | Bajo |

## 6. Recomendación de continuación

Empezar por las de **riesgo bajo** mientras se gana confianza en la compilación:
**12 (barras)** y **14 (accesibilidad)**. Después **3** (preferencias y onboarding),
que desbloquea la **4** (reproductor).

Las fases 8 y 9 no deben tocarse sin compilar entre cada archivo extraído.

## 7. Reglas acordadas con Hernán

- Un commit por ítem, en `master`, con push al terminar.
- Esta PC (la del trabajo) solo edita, documenta y sube. La compilación es aquí.
- Nada se marca como terminado sin compilación en verde.
- Cero publicidad en toda la app.
- Búsqueda por sonido: **eliminada** del alcance.
- `docs/00-MEMORIA-EFICIENTE.md` se actualiza en cada sesión.
