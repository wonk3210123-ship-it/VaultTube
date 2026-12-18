# VaultTube — Reporte de hallazgos y plan de implementación

**Fecha:** 2026-12-08 · **Perfil:** Hernán · **Equipo:** laptop del trabajo (i5-5300U, 8 GB)
**Repo de trabajo:** `C:\Users\USER\VaultTube` (`master`, HEAD `4d12771`)
**Teléfono:** Xiaomi 12 `cupid`, Android 13, 1080×2400

> Este reporte consolida **todo** lo encontrado en esta sesión: la auditoría de VaultTube
> en dispositivo, la lectura de código, y el análisis de Lark Player como referencia.
> Incluye el plan de mejoras con el **cómo técnico** de cada una para que sean ejecutables.

---

## PARTE 1 — Estado de la sesión

### 1.1 Trabajo realizado y verificado

| # | Cambio | Archivos | Estado |
|---|---|---|---|
| 1 | `ensureController()` al entrar al reproductor | `PlaybackConnection.kt`, `AudioViewModel.kt`, `AudioPlayerScreen.kt` | Compilado y probado en dispositivo |
| 2 | Estado de error con reintento tras 8 s (en vez de spinner infinito) | `AudioPlayerLayouts.kt` | Compilado y probado |
| 3 | Corrección del crash de hilo en `recordItemStarted` | `PlaybackConnection.kt` | Compilado y probado |
| 4 | `applicationIdSuffix = ".debugtest"` para instalar en paralelo | `app/build.gradle.kts` | **Temporal, no debe ir a producción** |
| 5 | Informe de actualizaciones pendientes (commit `4d12771`) | `docs/INFORME-AUDITORIA-2026-12-08.md` | Subido a `origin/master` |

**Verificación real:** APK `fastDebug` compilado (5,9 MB), instalado como
`com.vaulttube.app.debugtest`, reproducción confirmada con avance de pista, cambio de carátula
y metadatos, y log sin `FATAL EXCEPTION`.

### 1.2 Cambios sin commitear

```
 M app/build.gradle.kts
 M app/src/main/java/.../media/PlaybackConnection.kt
 M app/src/main/java/.../ui/feature/player/AudioPlayerLayouts.kt
 M app/src/main/java/.../ui/feature/player/AudioPlayerScreen.kt
 M app/src/main/java/.../viewmodel/AudioViewModel.kt
```

`git diff --stat`: 5 archivos, +58 / −3.

**Decisión pendiente:** el `applicationIdSuffix` es andamiaje de prueba. Antes de commitear hay
que separarlo en un commit propio o revertirlo, y dejar los arreglos en un commit funcional.

---

## PARTE 2 — Bloqueos que hay que resolver primero

### B-1 · Firma de release ausente en esta laptop (CRÍTICO)

| Dato | Valor |
|---|---|
| APK instalado en el teléfono | firmado por `CN=VaultTube, OU=Android`, SHA-1 `dfe2cde0…` |
| Keystore disponible aquí (`~/.ytvault/ytvault-release.jks`) | `CN=YT Vault, OU=Mobile`, SHA-1 `11ACF3BD…` |
| APK compilado aquí (`fastDebug`) | `CN=Android Debug` |

**Consecuencia:** `adb install -r` falla con `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.
Sin el keystore de la PC de casa **no se puede actualizar la app instalada sin desinstalarla**,
y desinstalar borra historial, estadísticas, playlists y ajustes.

**Riesgo mayor:** si ese keystore se pierde, **ningún usuario con la app instalada podrá
actualizarla nunca**. Es el activo más frágil del proyecto.

**Acciones:**
1. Copiar el keystore de la PC de casa y respaldarlo en dos sitios (nube + físico).
2. Documentar sus datos en `gradle.properties` con las claves `VAULT_*` que ya espera
   `app/build.gradle.kts`.
3. Mientras tanto, seguir trabajando con el paquete de prueba `.debugtest`.

### B-2 · Entorno de compilación lento

- CPU: **i5-5300U** (2 núcleos / 4 hilos, 2015).
- RAM: 8 GB, con ~3.5 GB libres; Gradle pide `-Xmx4096m`.
- Primera compilación de la máquina: **~8 minutos**. No es incremental.

**Mitigación acordada:** agrupar cambios por tanda y compilar **una vez por tanda**.

**Optimizaciones disponibles sin tocar código de app** (en `gradle.properties`):
```properties
org.gradle.jvmargs=-Xmx3072m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
kotlin.incremental=true
```
Bajar la memoria a 3 GB evita el paginado a disco que es lo que más frena en 8 GB.

### B-3 · Repositorio duplicado

- `C:\vt` → en `e19e913`, **8 commits por detrás**, sin `gradle.properties` de firma.
- `C:\Users\USER\VaultTube` → al día, `master`, con los cambios de esta sesión.

**Acción:** quedarse con `C:\Users\USER\VaultTube` y archivar/eliminar `C:\vt`.

### B-4 · Infraestructura de CI muerta

| Problema | Evidencia |
|---|---|
| La CI nunca ha corrido | `actions/runs` = 0 con 4 workflows activos |
| `lint` no puede fallar | `abortOnError = false` |
| Dependabot inactivo | Alertas deshabilitadas; 0 PRs propias |
| Auto-merge roto | Actions no puede autoaprobar PRs |
| `release.yml` sube APK sin firmar | apunta a `app-release-unsigned.apk` |

---

## PARTE 3 — Hallazgos de VaultTube (auditoría en dispositivo)

### 3.1 Críticos

| ID | Hallazgo | Estado |
|---|---|---|
| C-1 | Spinner infinito en «Reproduciendo ahora» | **Corregido** |
| C-2 | Crash `MediaController` fuera del hilo principal al registrar historial | **Corregido** |
| C-3 | Firma de release ausente en la laptop | Abierto (B-1) |

### 3.2 Altos

| ID | Hallazgo | Detalle |
|---|---|---|
| A-1 | El mini-reproductor tapa la última fila | Falta padding inferior en listas y Ajustes; el texto se corta a media frase |
| A-2 | El mini-reproductor recorta el título por la izquierda | Se ven `251].mp3`, `D_20261207_224228.m|`; debe recortar por la derecha |
| A-3 | Nombres de archivo crudos | `VID_20261208_124713.mp4`, `AUD-20261203-WA0175.opus`; falta limpiar `YYYYMMDD` y prefijos `AUD-`/`VID-` |
| A-4 | Entidades HTML sin decodificar | `& amp;` literal en títulos |
| A-5 | Barras del historial siempre al 100 % | Se oyó 11 s de 3:34 y la barra aparece llena |
| A-6 | Amplificación de volumen dice 200 % | El backlog acordó 0–300 % (`VT-222`) |

### 3.3 Medios

| ID | Hallazgo |
|---|---|
| M-1 | «Tus vídeos» aparece dentro de la pestaña **Audios** |
| M-2 | En **Vídeos** hay entradas llamadas «Nota de voz» |
| M-3 | Sin carátula para notas de voz; icono genérico |
| M-4 | `<unknown>` literal en vez de «Artista desconocido» |
| M-5 | **Listas** vacía: solo texto, sin ilustración ni botón de crear |
| M-6 | Botones de orden y filtro sin indicar qué hacen |
| M-7 | ADN musical inútil: «Desconocido es el 83 % de lo que oyes» |
| M-8 | En **YT Music** el título ocupa 2 líneas y empuja los iconos |
| M-9 | Carriles cortan tarjetas sin indicar que hay más |

### 3.4 Bajos

| ID | Hallazgo |
|---|---|
| B-1 | «Mi mÃºsica» en la barra inferior (error de codificación) |
| B-2 | El acento del último icono queda teñido del color de la sección |
| B-3 | La etiqueta de duración se solapa con la miniatura en YouTube |
| B-4 | Títulos cortados a media palabra (`GLO…`) |
| B-5 | Tarjetas de «Tendencias» rompen la retícula |
| B-6 | Iconos superiores sin etiqueta accesible |
| B-7 | Sin indicador de carga al cambiar de pestaña |

### 3.5 Deuda de marca y código

| ID | Hallazgo | Ubicación |
|---|---|---|
| D-1 | `namespace` sigue siendo `com.mohamedaminelouati.oplayer` | `app/build.gradle.kts` |
| D-2 | Strings `"O Media Player v:%1$s"`, `"Authenticate to access O Media Player"` | `res/values/strings.xml` |
| D-3 | `isMerge` se escribe y nadie lo lee | `ui/navigation/Screen.kt` |
| D-4 | ~45 `activity-alias` de iconos, uno activo | `AndroidManifest.xml` |
| D-5 | Compose mezcla BOM con versiones sueltas | `gradle/libs.versions.toml` |
| D-6 | Media3 HLS/DASH con versión literal | `app/build.gradle.kts` |
| D-7 | `org.gradle.parallel` comentado | `gradle.properties` |
| D-8 | `lint { abortOnError = false }` | `app/build.gradle.kts` |

---

## PARTE 4 — Patrones de Lark Player que conviene adoptar

Resumen de lo documentado en `LarkPlayer-Notas-Para-Replicar-2026-12-08.md`.
**Se adoptan patrones de interfaz y funcionalidad con diseño propio**, no recursos gráficos.

| # | Patrón | Qué aporta |
|---|---|---|
| P-1 | Chips horizontales en vez de barra inferior para la biblioteca | Más categorías en el mismo alto |
| P-2 | **Playlists inteligentes automáticas** | Valor inmediato sin trabajo del usuario |
| P-3 | Filas con 2 pistas de vista previa | Muestra contenido sin entrar |
| P-4 | Color dominante de la carátula como marco | Acabado premium con `Palette` |
| P-5 | Contadores numéricos por grupo | Sensación de control |
| P-6 | Valor actual visible en cada fila de Ajustes | Menos toques |
| P-7 | Bottom sheets de una columna con tipografía grande | Lectura rápida |
| P-8 | Empty states con ilustración | Ya existen, pero sin ilustración |
| P-9 | **Papelera de 30 días** | Evita pérdidas accidentales |
| P-10 | **Botón de auto-diagnóstico de reproducción** | Resuelve el fallo #1 en MIUI |
| P-11 | **Tema con vista previa real y dos densidades** | Lo que pediste |
| P-12 | Long-press para el menú, sin tres puntos | Lista más limpia |

---

## PARTE 5 — Plan de implementación

Ordenado por **dependencias y valor**, no por dificultad. Cada bloque es una tanda de
compilación para no pagar 8 minutos por cambio.

---

### TANDA 0 — Cerrar lo abierto (sin compilar)

**Objetivo:** dejar el repo limpio y los arreglos de esta sesión versionados.

| Paso | Acción |
|---|---|
| 0.1 | Separar el `applicationIdSuffix` en su propio commit o revertirlo |
| 0.2 | Commit `fix(reproductor): inicializar controller y evitar crash de hilo` |
| 0.3 | Push a `origin master` |
| 0.4 | Actualizar `CHANGELOG.md` y `docs/00-MEMORIA-EFICIENTE.md` |

**Criterio de aceptación:** `git status` limpio salvo el sufijo de prueba, y los dos arreglos
documentados.

---

### TANDA 1 — Higiene visual inmediata (1 compilación)

Todo son cambios de layout y texto. Alto impacto visual, riesgo bajo.

#### 1.1 · A-1: padding inferior global
**Cómo:** crear un `Modifier` reutilizable o un valor en `ThemePreferences`:

```kotlin
// ui/common/Insets.kt
val MiniPlayerHeight = 64.dp
val ContentBottomPadding = MiniPlayerHeight + 16.dp
```
Aplicar `contentPadding = PaddingValues(bottom = ContentBottomPadding)` en:
- `ui/feature/home/HomeTabPager.kt` (listas de Audios/Vídeos/Listas/Historial)
- `ui/feature/settings/*` (todas las pantallas de Ajustes)
- `ui/feature/youtube/*` y `ui/feature/youtubeMusic/*`

**Verificación:** la última fila debe verse completa con el mini-reproductor visible.

#### 1.2 · A-2: recorte del título en el mini-reproductor
**Cómo:** en `ui/common/AudioMiniPlayer.kt` y `VideoMiniPlayer.kt`, el `Text` debe llevar
`maxLines = 1`, `overflow = TextOverflow.Ellipsis` y `textAlign = TextAlign.Start`, y el `Row`
debe darle `Modifier.weight(1f, fill = false)`.

**Causa raíz:** el contenedor tiene ancho fijo y el texto se alinea al final; al desbordar
recorta por el inicio. Con `weight` y alineación inicial, recorta por el final.

**Verificación:** un título largo debe terminar en `…`, nunca empezar cortado.

#### 1.3 · B-1: «Mi mÃºsica»
**Cómo:** el texto está mal codificado en `res/values/strings.xml`.
- Buscar la cadena de la barra inferior (`my_music` o similar).
- Escribirla en UTF-8 correcto: `Mi música`.
- Añadir `-Xlint` o una prueba que valide codificación si se quiere prevenir.

**Verificación:** la barra inferior muestra «Mi música».

#### 1.4 · A-6: 200 % → 300 %
**Cómo:** en la pantalla de Ajustes de reproducción, cambiar el texto a
`Amplificación de volumen (hasta 300 %)` y revisar el límite real en
`EqManager`/`setVolumeBoostScale`. Si el motor solo llega a 2.0, primero subir el límite a 3.0
con aviso al pasar de 100 % (`VT-222`).

---

### TANDA 2 — Datos y nombres (1 compilación)

#### 2.1 · A-3: limpiar nombres de archivo
**Cómo:** ampliar `util/MetadataCleaner.kt`:

```kotlin
private val compactDateStamp = Regex("\\b(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\b")
private val waPrefix = Regex("(?i)^(AUD|VID|PTT)[-_]")
private val waSuffix = Regex("(?i)[-_](WA)\\d{4}")
```
Aplicar en `clean()` **después** de quitar la extensión y antes de colapsar espacios.

**Riesgo:** no eliminar años legítimos del título (`"1984"`, `"Blink-182"`). Mitigación:
solo borrar el patrón compacto cuando aparezca **junto** a un prefijo `AUD-`/`VID-` o cuando el
resultado quede vacío.

**Pruebas:** añadir casos a `util/MetadataCleanerTest.kt`:
- `"VID_20261208_124713.mp4"` → `"Video"` o el título real del medio
- `"AUD-20261203-WA0175.opus"` → `"Audio"` o vacío controlado
- `"1984 - Van Halen.mp3"` → `"1984 - Van Halen"` (no debe perder el año)

#### 2.2 · A-4: decodificar entidades HTML
**Cómo:** en `MetadataCleaner.clean()`, antes de limpiar:
```kotlin
private fun unescapeHtml(value: String): String = value
    .replace("&amp;", "&").replace("&quot;", "\"")
    .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")
```
**Prueba:** `"Dices (Remix) (feat. Arcangel &amp; Wisin)"` → `"Dices (Remix) (feat. Arcangel & Wisin)"`.

#### 2.3 · M-4: `<unknown>` literal
**Cómo:** en la capa de datos, cuando el artista venga `null`, `""` o `"<unknown>"`, mapearlo a
`null` para que la UI oculte la línea. En la UI, usar `if (!artist.isNullOrBlank())`.

#### 2.4 · A-5: barras del historial
**Cómo:** revisar cómo se calcula `livePlaybackProgress`. Si el valor guardado no tiene
posición, debe mostrar **barra vacía**, no llena:
```kotlin
val fraction = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
```
**Verificación:** una pista oída 11 s de 3:34 debe mostrar ~5 %.

---

### TANDA 3 — Coherencia de la biblioteca (1 compilación)

#### 3.1 · M-1 y M-2: separación audio/vídeo
**Cómo:**
- Quitar el carril «Tus vídeos» de la pestaña Audios (`VT-270`).
- Filtrar por `MediaStore` de origen: en Vídeos solo `MEDIA_TYPE_VIDEO` con duración > 5 s y
  con pista de vídeo real; excluir audios con extensión de audio.
- Renombrar «Nota de voz» → detectar audio de WhatsApp y mostrar título limpio.

#### 3.2 · M-5: Listas vacía
**Cómo:** reutilizar el patrón de `EmptyState` ya existente y añadir:
- Ilustración vectorial propia (un `drawable` simple).
- Botón primario `Crear lista` que abra un diálogo con nombre.
- Botón secundario `Importar`.

#### 3.3 · M-6: iconos de orden y filtro
**Cómo:** añadir `contentDescription` reales y, en la hoja de orden, mostrar la opción activa en
color de acento con un check, como hace Lark.

#### 3.4 · B-3, B-4, B-5: retícula de YouTube
**Cómo:** en las tarjetas de `ui/feature/youtube/`:
- `Modifier.aspectRatio(16f/9f)` fijo en la miniatura.
- `maxLines = 2` + elipsis en título.
- Ancho de tarjeta calculado desde `BoxWithConstraints` para que quepan enteras.

---

### TANDA 4 — Tema con vista previa (2 compilaciones, prioridad alta)

Es lo que más pediste. Es `VT-404`, `VT-405`, `VT-406` y `VT-407`.

#### 4.1 · Motor de vista previa
**Cómo:** crear `ui/feature/theme/ThemePreview.kt` con un composable que reutilice los
componentes reales en miniatura:

```kotlin
@Composable
fun ThemePreviewCard(
    palette: ColorPalette,
    density: ThemeDensity,   // MEDIUM | LARGE
    modifier: Modifier = Modifier,
) {
    Box(modifier.scale(0.42f)) {   // escala real, no mockup
        MaterialTheme(colorScheme = palette.toColorScheme()) {
            MiniLibraryPreview(density = density)
        }
    }
}
```
**Clave:** envolver en `MaterialTheme(colorScheme = ...)` y `Modifier.scale()`, no dibujar una
maqueta. Así la vista previa **siempre** coincide con la app real.

#### 4.2 · Carrusel con asomo
**Cómo:** `LazyRow(contentPadding = PaddingValues(horizontal = 24.dp))` con tarjetas de ancho
fijo (~300 dp) y `Arrangement.spacedBy(12.dp)`. El padding lateral deja ver la siguiente.

#### 4.3 · Dos densidades
**Cómo:** `enum class ThemeDensity { MEDIUM, LARGE }` y un `SegmentedButton` arriba a la derecha
que cambia entre lista de filas y cuadrícula 2×2.

#### 4.4 · Modos y acentos
**Cómo:**
- Barra segmentada `Oscuro · Claro · Sistema` (ya existe el patrón en Ajustes).
- Fila de círculos de acento: `LazyRow` de `Box` circulares de 40 dp con borde en el activo.
- Primer círculo: `PhotoPalette` con icono de imagen; abre el selector de fotos y extrae la
  paleta con `androidx.palette` (ya es dependencia).

**Riesgo:** renderizar la app real en miniatura consume memoria. Mitigación: la vista previa
usa datos de muestra estáticos, no la biblioteca real.

---

### TANDA 5 — Playlists inteligentes y papelera (2 compilaciones)

#### 5.1 · Playlists automáticas (P-2)
**Cómo:** no requiere tabla nueva. Derivar en tiempo de consulta:

| Playlist | Consulta Room |
|---|---|
| Canciones favoritas | `favorites` (ya existe) |
| Recientemente reproducido | `recent_playbacks ORDER BY lastPlayed DESC LIMIT 100` |
| Más reproducido | `play_stats GROUP BY mediaUri ORDER BY SUM(playCount) DESC LIMIT 100` |
| Con letras | unir con la tabla de letras |

**UI:** tarjeta grande con carátula compuesta (2×2 de las 4 primeras portadas), título, contador
y 2 pistas de vista previa. Reutilizar el `Row` de canción en modo compacto.

#### 5.2 · Papelera de 30 días (P-9)
**Cómo:**
1. Tabla Room nueva `trash_entries(id, uri, displayName, deletedAt, isVideo, originalPath)`.
2. Migración **Room 17 → 18** (sigue el patrón existente en `AppDatabase.kt`).
3. Al borrar: mover el archivo a `Android/media/<pkg>/.trash/` y registrar la fila, en vez de
   borrar de inmediato.
4. Pantalla con pestañas `Audio | Vídeo`, vaciado automático a los 30 días al abrir.
5. Acciones: `Restaurar` y `Eliminar definitivamente`.

**Riesgo alto:** toca datos del usuario. Mitigación: migración probada instalando `-r` encima,
nunca instalación limpia. Es exactamente el tipo de cambio que la memoria advierte.

---

### TANDA 6 — Diagnóstico de reproducción (1 compilación)

#### 6.1 · Botón de auto-diagnóstico (P-10)
**Cómo:** pantalla `ui/feature/settings/BatteryGuideScreen.kt` ya existe (`VT-209`). Extenderla:

| Comprobación | Implementación |
|---|---|
| Optimización de batería activa | `PowerManager.isIgnoringBatteryOptimizations` |
| Autoinicio MIUI | abrir `Intent` a la pantalla de autostart del fabricante |
| Notificaciones bloqueadas | `NotificationManagerCompat.areNotificationsEnabled()` |
| Servicio en primer plano vivo | consultar `PlaybackService` |
| Ahorro de datos | `ConnectivityManager.restrictBackgroundStatus` |

**UI:** lista de comprobaciones con check verde / aviso ámbar y un botón por cada una que abre
el ajuste del sistema correspondiente.

---

### TANDA 7 — Infraestructura (sin compilar app)

| Paso | Acción concreta |
|---|---|
| 7.1 | `abortOnError = true` en `lint` y corregir lo que salga |
| 7.2 | Verificar por qué la CI nunca corre; ejecutar un push de prueba y revisar la pestaña Actions |
| 7.3 | Corregir `release.yml`: quitar `app-release-unsigned.apk` o firmar en CI con secretos |
| 7.4 | Habilitar alertas de Dependabot |
| 7.5 | Quitar el auto-approve del workflow (GitHub no lo permite con `GITHUB_TOKEN`) |
| 7.6 | Unificar versiones: pasar HLS/DASH al catálogo y quitar `ui-text`/`foundation-layout`/`animation-core` sueltos |
| 7.7 | Activar `org.gradle.parallel` y `caching` |

---

### TANDA 8 — Deuda de marca

| Paso | Acción |
|---|---|
| 8.1 | Decidir si se renombra `namespace` a `com.vaulttube.app`. **Requiere migración** de rutas de código y puede romper referencias; hacerlo en una tanda aislada |
| 8.2 | Corregir los strings heredados de O Media Player |
| 8.3 | Eliminar `isMerge` muerto de `Screen.kt` |
| 8.4 | Reducir los 45 `activity-alias` a los iconos que se usen |

---

## PARTE 6 — Pruebas y verificación

| Nivel | Cómo |
|---|---|
| Unidad | `MetadataCleanerTest`, `MusicInsightsTest`, `MixContainerTest` ampliados con los casos de la §2 |
| Compilación | `:app:compileFastDebugKotlin` en verde |
| Instalación | `adb install -r` del paquete `.debugtest` mientras falte la firma |
| Manual | checklist por sección: biblioteca, reproductor, mini, YouTube, YT Music, Mi música, Ajustes, tema |
| Datos | migración Room probada **instalando encima**, verificando historial y estadísticas |
| Regresión | `:app:test` completo; hoy hay 75 pruebas |

---

## PARTE 7 — Orden recomendado

| Orden | Tanda | Motivo |
|---|---|---|
| 1 | Tanda 0 | Dejar el repo limpio y los arreglos guardados |
| 2 | B-1 (keystore) | Sin él no hay actualizaciones posibles |
| 3 | Tanda 1 | Lo más visible y de menor riesgo |
| 4 | Tanda 2 | Cambios de datos baratos y muy perceptibles |
| 5 | Tanda 4 | El tema con vista previa: lo que pediste |
| 6 | Tanda 3 | Coherencia de biblioteca |
| 7 | Tanda 6 | Auto-diagnóstico |
| 8 | Tanda 5 | Playlists y papelera (toca Room, va con cuidado) |
| 9 | Tanda 7 | Infraestructura |
| 10 | Tanda 8 | Marca |

---

## PARTE 8 — Lo que no se pudo verificar

- Reproducción en segundo plano con pantalla apagada 10 minutos.
- Controles en pantalla bloqueada (`POST_NOTIFICATIONS` denegado en el paquete de prueba).
- Migración Room 16→17 sobre datos reales.
- Ecualizador, letras, sleep timer, marcadores y bucle A-B en dispositivo.
- Descarga real desde YouTube hasta el archivo final.
- Las 75 pruebas y la compilación limpia en la PC de casa.
- En Lark Player: ficha de artista/álbum, letras, ecualizador, temporizador, archivos ocultos,
  selección múltiple, buscador, reproductor de vídeo y estadísticas (el teléfono se retiró).

---

## Anexo — Archivos afectados por tanda

| Tanda | Archivos principales |
|---|---|
| 0 | `app/build.gradle.kts`, `PlaybackConnection.kt`, `AudioPlayerLayouts.kt`, `AudioPlayerScreen.kt`, `AudioViewModel.kt`, `CHANGELOG.md` |
| 1 | `ui/common/AudioMiniPlayer.kt`, `VideoMiniPlayer.kt`, `ui/feature/home/HomeTabPager.kt`, `ui/feature/settings/*`, `res/values/strings.xml`, `res/values-es/strings.xml` |
| 2 | `util/MetadataCleaner.kt`, `util/MetadataCleanerTest.kt`, `ui/feature/history/*` |
| 3 | `ui/feature/home/*`, `ui/feature/youtube/*`, `ui/feature/youtubeMusic/*` |
| 4 | `ui/feature/theme/*` (nuevo), `ui/theme/VaultPalette.kt`, `data/ThemePreferences.kt` |
| 5 | `data/AppDatabase.kt` (migración 17→18), `data/AppDao.kt`, `ui/feature/playlists/*`, `ui/feature/trash/*` (nuevo) |
| 6 | `ui/feature/settings/BatteryGuideScreen.kt`, `service/PlaybackService.kt` |
| 7 | `app/build.gradle.kts`, `.github/workflows/*.yml`, `gradle/libs.versions.toml`, `gradle.properties` |
| 8 | `AndroidManifest.xml`, `res/values/strings.xml`, `ui/navigation/Screen.kt` |
