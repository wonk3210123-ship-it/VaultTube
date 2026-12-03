# Changelog — VaultTube

Formato [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y SemVer.

## [1.0.0] - 2026-12-03

Primera release pública, firmada, para teléfono Android.

### Añadido
- **Galería de temas** con 45 paletas en 15 estilos (gamer, paisajes, rap, rock,
  jazz, reggae, reguetón, vallenato, ranchera, animales, carros, póster,
  artistas, álbum y creativo), seleccionables desde Ajustes.
- **Tema a partir de una imagen** con `androidx.palette`: extrae color vibrante
  y dominante y los aplica al tema claro y oscuro.
- **Fondo personalizado** con punto de enfoque 3×3, persistido en DataStore y
  dibujado con velo en YouTube y YouTube Music.
- **Descarga de vídeo y audio con selector de calidad** en cada resultado de
  YouTube y YouTube Music:
  - Vídeo: formatos progresivos disponibles, ordenados de mayor a menor
    resolución.
  - Audio: pistas disponibles ordenadas por bitrate.
  - Progreso en vivo y descarga en segundo plano (MediaStore en Android 10+).
- El estado de búsqueda y resultados de YouTube/YouTube Music se conserva al
  cambiar de pestaña.
- El reproductor remoto recibe título, canal y miniatura del vídeo.

### Corregido
- La navegación al reproductor remoto decodifica un payload Base64 con metadatos
  en lugar de una URL suelta.

### Notas
- Release firmada con un keystore propio; las credenciales viven fuera del
  repositorio.
- En Android 8–9 las descargas van al almacenamiento privado de la app; en
  Android 10+ a la carpeta pública Descargas.

## [1.0.0-base] - 2026-12-02

Primera base nativa de VaultTube, creada desde O Media Player.

### Añadido
- Fork de O Media Player como nuevo repositorio (`wonk3210123-ship-it/VaultTube`).
- Rebranding: `applicationId = com.vaulttube.app` y `app_name = VaultTube` en los
  8 idiomas.
- Shell de cuatro secciones con barra inferior: Reproductor, YouTube,
  YouTube Music y Ajustes.
- Sección YouTube nativa:
  - Búsqueda de vídeos con el endpoint InnerTube (`InnerTubeClient`).
  - Búsqueda de YouTube Music (`music.youtube.com/youtubei/v1/search`).
  - Resolución de streams con **NewPipe Extractor v0.27.1** (`NewPipeResolver`).
  - Reproducción con el `PlaybackService`/Media3 existente.
- Permisos `INTERNET` y `ACCESS_NETWORK_STATE` para las secciones de YouTube.
- JitPack, OkHttp, `media3-exoplayer-hls`/`dash` y core library desugaring.

### Corregido
- Crash al arrancar en Android TV: algunos frameworks lanzan `NoSuchMethodError`
  en `TaskDescription.Builder.setIcon(Icon)`. `AppIconManager` ahora captura
  `Throwable` y el arranque continúa.
- Reproducción remota: la URL firmada de YouTube se pasa en **Base64 URL-safe**
  (`Screen.Remote`) para no romper sus escapes `%3D`/`%2F`, y
  `PlaybackConnection.playRemote()` inicializa el controlador Media3 antes de
  preparar el `MediaItem`.

### Seguridad
- **Eliminada** la contraseña del keystore escrita en `app/build.gradle.kts`.
  La firma ahora se lee de `gradle.properties` o del entorno (`VAULT_*`).

### Cambiado
- `minSdk` 25 → 26 por las APIs Java que usa NewPipe Extractor.
- Distribución de Gradle desde `services.gradle.org` en lugar del mirror de Tencent.
- `rootProject.name` → `VaultTube`.

### Notas
- El README original de O Media Player se conserva en `docs/UPSTREAM-README.md`.
- Licencia GPL-3.0 con créditos a O Media Player, OmegaPlayer y NewPipe Extractor.
