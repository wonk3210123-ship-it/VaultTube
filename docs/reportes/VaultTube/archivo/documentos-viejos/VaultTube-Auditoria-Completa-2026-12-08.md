# VaultTube — Auditoría completa (2026-12-08)

> Revisión hecha **en el teléfono real** (Xiaomi 12, Android 13, 1080×2400, `arm64-v8a`)
> sobre la versión **1.6.0 (versionCode 8)** y sobre un APK de prueba con dos correcciones.
> Cada defecto está verificado con captura o con log; lo que no se pudo comprobar se marca
> como «verificar».

---

## 1. Cómo se hizo

| Elemento | Detalle |
|---|---|
| Dispositivo | `2201123G` / `cupid`, Android 13 (SDK 33) |
| App auditada | `com.vaulttube.app` 1.6.0 (la instalada, firmada) |
| App de prueba | `com.vaulttube.app.debugtest` (firma debug, convive sin borrar datos) |
| Herramientas | `adb` (logcat, dumpsys, screencap, uiautomator), lectura de código |
| Método | Navegación manual por las 5 secciones y sus subpantallas, captura de cada una |
| Límite | **No se compiló ni se ejecutaron los tests** en esta ronda |

---

## 2. Resumen ejecutivo

| Severidad | Cantidad |
|---|---|
| Críticos (bloquean uso o pierden datos) | 3 |
| Altos (función visible rota) | 6 |
| Medios (UX o datos incorrectos) | 9 |
| Bajos (pulido visual) | 7 |

El producto **funciona**: arranca, indexa la biblioteca, reproduce audio y vídeo, resuelve
YouTube con InnerTube/NewPipe y muestra YT Music. Los problemas son de acabado, de datos y
de robustez, no de arquitectura.

---

## 3. Críticos

### C-1 · Reproductor colgado con spinner infinito — **CORREGIDO**
- **Qué pasa:** al abrir «Reproduciendo ahora» sin haber pulsado play, la pantalla se queda
  con un spinner para siempre y la app se ve muerta.
- **Causa:** `PlaybackService` no arranca porque `initializeController()` solo se invoca desde
  los métodos `play*()`. Si entras por navegación, el `MediaController` queda `null`.
  `AudioPlayerContent` pintaba `CircularProgressIndicator` sin timeout ni salida.
- **Evidencia:** `dumpsys activity services` vacío + captura con spinner a los 0 y 3 minutos.
- **Arreglo aplicado:** `ensureController()` al montar la pantalla; estado de error con
  «Reintentar» y «Volver» tras 8 s.

### C-2 · Crash al registrar el historial — **CORREGIDO**
- **Qué pasa:** al abrir una pista nueva la app se cierra.
- **Causa:** `recordItemStarted` lanza en `Dispatchers.IO` y dentro lee
  `_mediaController.value?.currentMediaItem`. Media3 prohíbe tocar el controller fuera del
  hilo principal.
- **Evidencia:** `java.lang.IllegalStateException: MediaController method is called from a
  wrong thread` en `AndroidRuntime`, con `getCurrentMediaItem` en la pila.
- **Alcance:** este fallo **está en la 1.6.0 publicada**, no lo introdujo la sesión.
- **Arreglo aplicado:** la carátula se captura en el hilo principal antes de saltar a IO.

### C-3 · La firma de release no está en esta PC
- **Qué pasa:** el APK instalado está firmado por `CN=VaultTube, OU=Android`
  (SHA-1 `dfe2cde0…`). El único keystore local es `~/.ytvault/ytvault-release.jks`, que es
  `CN=YT Vault, OU=Mobile` (SHA-1 `11ACF3BD…`). **No coinciden.**
- **Consecuencia:** `adb install -r` falla con `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Sin el
  keystore correcto no se puede actualizar la app instalada sin desinstalarla (y perder
  historial, estadísticas, listas y ajustes).
- **Riesgo real:** si ese keystore se pierde, **será imposible publicar actualizaciones** de
  la app para quien ya la tenga instalada.
- **Acción:** recuperar el keystore de la PC de casa y **respaldarlo fuera del equipo**.

---

## 4. Altos

### A-1 · El mini-reproductor tapa el contenido
En todas las pestañas de la biblioteca, la última fila queda tapada por el mini-reproductor.
En **Ajustes** ocurre igual: «Normalización de audio» aparece cortado a media frase.
- **Causa:** falta padding inferior equivalente a la altura del mini-reproductor + barra.
- **Impacto:** el usuario no puede leer ni pulsar el último elemento.

### A-2 · El mini-reproductor corta el título por la izquierda
Se ven fragmentos sin sentido: `251].mp3`, `Wisin) [251].mp3`, `D_20261207_224228.m|`,
`ices (Remix) (feat. Arcan`, `.LVE) Prod. 808 GOD [25`.
- **Causa:** el texto se alinea al final y se recorta por el principio en vez de por el final.
- **Impacto:** el mini-reproductor no informa qué suena.

### A-3 · Nombres de archivo crudos en la biblioteca
`VID_20261208_124713.mp4`, `AUD-20261203-WA0175.opus`, `Nota de voz`.
- **Causa:** `MetadataCleaner` limpia fechas `YYYY-MM-DD` pero **no** el formato compacto
  `YYYYMMDD` ni el prefijo `AUD-`/`VID-` de WhatsApp.
- **Impacto:** la biblioteca parece un explorador de archivos, no un reproductor.

### A-4 · Entidades HTML sin decodificar
El título real es `Dices (Remix) (feat. Arcangel & Wisin)`, pero se muestra
`Dices (Remix) (feat. Arcangel & amp; Wisin) [251]`.
- **Causa:** el texto viene escapado desde la fuente y no se decodifica; además `[251]` es
  ruido que no se elimina.

### A-5 · Barras de progreso del historial siempre llenas
En `Historial`, las 3 entradas muestran la barra al 100 % aunque la canción se oyó 11 s de
3:34.
- **Causa probable:** la fracción se calcula con `durationMs` del elemento de la lista y no
  con la duración real, o el progreso guardado se escribe como completado. **Verificar** en
  el cálculo de `livePlaybackProgress`.

### A-6 · Amplificación de volumen anunciada como 200 %, acordada 300 %
En `Ajustes › Reproducción` el interruptor dice «Amplificación de volumen (200 %)». El
backlog acordó **0–300 % con aviso al pasar de 100 %** (`VT-222`).
- **Impacto:** discrepancia entre producto y código.

---

## 5. Medios

| ID | Defecto | Dónde |
|---|---|---|
| M-1 | «Tus vídeos» aparece dentro de la pestaña **Audios**, mezclando tipos | Biblioteca |
| M-2 | En **Vídeos**, dos entradas se llaman «Nota de voz» y no son vídeos | Biblioteca |
| M-3 | Sin carátula: las notas de voz muestran un icono genérico y `<unknown>` como artista | Biblioteca, Historial |
| M-4 | `<unknown>` se muestra literal en vez de «Artista desconocido» | Historial, Mi música |
| M-5 | **Listas** vacía: solo texto, sin ilustración ni botón «Crear lista» | Biblioteca |
| M-6 | Los botones de orden y filtro no indican qué hacen; el de orden desaparece en Listas | Biblioteca |
| M-7 | ADN musical: «Desconocido es el 83 % de lo que oyes» — los datos no son útiles | Mi música |
| M-8 | En **YT Music** el título de la barra superior ocupa 2 líneas y empuja los iconos | YT Music |
| M-9 | Carriles de YouTube/YT Music cortan las tarjetas por la derecha sin indicar que hay más | YouTube, YT Music |

---

## 6. Bajos (pulido)

| ID | Detalle |
|---|---|
| B-1 | «Mi mÃºsica» en la barra inferior: error de codificación de texto |
| B-2 | El acento del último icono de la barra inferior queda teñido del color de la sección |
| B-3 | En **YouTube**, la etiqueta de duración se solapa con el borde de la miniatura |
| B-4 | Títulos de YouTube con `GLO…` cortado en medio de una palabra |
| B-5 | Las tarjetas de «Tendencias» no tienen carátula cuadrada y rompen la retícula |
| B-6 | Iconos de la barra superior (carpeta, campana, lupa, filtro, engranaje) sin etiqueta accesible |
| B-7 | Sin indicador de «cargando» al cambiar de pestaña: el contenido aparece de golpe |

---

## 7. Lo que falta (funciones que el usuario espera y no están)

### 7.1 Reproductor
- **Ecualizador**: el menú lo ofrece, pero no se pudo verificar que abra una pantalla real.
- **Letras sincronizadas**: desplegadas en `5cf95b1`, sin verificar en dispositivo.
- **Sleep timer con bajada progresiva**: implementado, sin verificar.
- **Marcadores por pista y bucle A-B**: en el menú, sin verificar.
- **Selector «Canción | Vídeo»** (`VT-225`): no existe.
- **«TU FILA» bajo los controles** (`VT-226`): no existe; la cola se abre desde la barra.
- **Corazón de favoritos**: existe en la pantalla del reproductor, **no** en las filas de la
  biblioteca.
- **Carátula en vinilo con progreso circular** (`VT-232`): no implementada.
- **Lockscreen con carátula grande** (`VT-233`): no verificable porque
  `POST_NOTIFICATIONS` está denegado.

### 7.2 Mini-reproductor
- Progreso pegado al borde inferior (`VT-260`): existe, pero sin separación visual.
- Deslizar arriba/abajo para abrir/cerrar (`VT-261`, `VT-262`): no implementado.
- Modo compacto de una línea (`VT-265`): no implementado.
- Rebote al cambiar de canción (`VT-266`): no implementado.

### 7.3 Biblioteca
- **Filtros por tipo** (Descargas · Playlists · Canciones · Álbumes): no existen.
- **Papelera con restauración** (`VT-283`): no existe.
- **Archivos ocultos** (`VT-282`): no existe.
- **Selección múltiple con acciones agrupadas** (`VT-279`): no verificada.
- **Editar metadatos** (`VT-228`): no existe.

### 7.4 YouTube / YT Music
- **Páginas de artista y álbum** de YT Music (`VT-361`, `VT-365`): no verificadas.
- **Login de Google**: pendiente por `disallowed_useragent` (`D-19`).
- **Sincronización con Supabase** (`VT-06`): no implementada.
- **Descargas en primer plano** (`VT-17`): mueren si el sistema mata el proceso.
- **Guardados y suscripciones locales**: existen, sin pantalla propia verificada.

### 7.5 Sistema
- **Notificación de reproducción y controles en pantalla bloqueada**: bloqueados por
  `POST_NOTIFICATIONS` denegado.
- **Backup / exportar ajustes**: no existe.
- **Ajustes › Sobre** con versión, licencias y créditos GPL: no verificado.

---

## 8. Deuda de marca y código

| ID | Hallazgo | Ubicación |
|---|---|---|
| D-1 | `namespace = com.mohamedaminelouati.oplayer` frente a `applicationId = com.vaulttube.app` | `app/build.gradle.kts` |
| D-2 | Strings heredados: `"O Media Player v:%1$s"`, `"Authenticate to access O Media Player"`, `developer_info` | `res/values/strings.xml` |
| D-3 | `isMerge` se escribe y nunca se lee | `ui/navigation/Screen.kt` |
| D-4 | ~45 `activity-alias` de iconos con uno solo activo | `AndroidManifest.xml` |
| D-5 | Compose mezcla el BOM con `ui-text 1.11.2`, `foundation-layout 1.11.3`, `animation-core 1.11.3` | `gradle/libs.versions.toml` |
| D-6 | `media3-exoplayer-hls` y `-dash` con versión literal fuera del catálogo | `app/build.gradle.kts` |
| D-7 | `org.gradle.parallel` comentado | `gradle.properties` |
| D-8 | `lint { abortOnError = false }` | `app/build.gradle.kts` |

---

## 9. Infraestructura

| ID | Hallazgo |
|---|---|
| I-1 | **La CI nunca ha corrido**: `actions/runs` = 0 con 4 workflows activos |
| I-2 | `dependabot.yml` existe pero las alertas están deshabilitadas |
| I-3 | El auto-merge de Dependabot falla: Actions no puede autoaprobar PRs |
| I-4 | `release.yml` publicaría `app-release-unsigned.apk` (sin firmar) |
| I-5 | `docs/00-MEMORIA-EFICIENTE.md` se contradice: §0 dice fases cerradas, la tabla dice «Fase 0 casi cerrada (10/12)» |
| I-6 | `docs/TRASPASO-PC-CASA.md` apunta a `17637fc`; el HEAD real es `5ec66f3` |
| I-7 | Existe un repo duplicado en `C:\vt` (en `e19e913`, 8 commits por detrás) |

---

## 10. Prioridad sugerida

1. **Recuperar y respaldar el keystore** — sin él no hay actualizaciones posibles.
2. **Publicar un 1.6.1** con C-1 y C-2: son crashes reales en la versión publicada.
3. **A-1 y A-2**: el mini-reproductor tapa y no informa. Es lo que más se ve.
4. **A-3, A-4, A-5**: higiene de datos. Barato y muy visible.
5. **M-1, M-2, M-4**: coherencia de la biblioteca.
6. **Reparar la CI** antes de cualquier subida de dependencias.
7. Resto según las apps de referencia que quieras comparar.

---

## 11. Lo que no se pudo comprobar

- Reproducción en segundo plano con pantalla apagada 10 minutos.
- Controles en pantalla bloqueada (requiere `POST_NOTIFICATIONS`).
- Migración Room 16→17 sobre datos existentes reales.
- Ecualizador, letras, sleep timer, marcadores y bucle A-B en dispositivo.
- Descarga real desde YouTube hasta el archivo final.
- Tests (75) y compilación limpia en la PC de casa.
