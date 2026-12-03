# Plan — VaultTube

> Sustituye al plan de `YT-Vault/docs/PLAN-BASE-ECHO.md`. La base deja de ser
> Echo Music y pasa a ser **O Media Player**; YT-Vault queda como referencia de
> funciones a portar.

## Fase 0 — Base nativa (hecha)

- Fork de O Media Player → `wonk3210123-ship-it/VaultTube`, fijado en el commit
  `4110ce1`.
- Rebranding (`com.vaulttube.app`, `app_name`, `rootProject.name`).
- Eliminación de la contraseña del keystore en `build.gradle.kts`.
- Gradle desde el repositorio oficial; desugaring y `minSdk 26`.
- `assembleFastDebug` verde en la PC de casa.

**Aceptación:** APK compila e instala; nombre VaultTube; ningún secreto en Git.

## Fase 1 — Secciones y YouTube nativo (hecha)

- Shell con barra inferior: Reproductor · YouTube · YouTube Music · Ajustes.
- `InnerTubeClient` para búsqueda de YouTube y YouTube Music.
- `NewPipeResolver` (NewPipe Extractor v0.27.1) para resolver streams.
- Reproducción con el `PlaybackService` Media3 existente y PiP.

**Aceptación:** buscar y reproducir un vídeo de YouTube sin WebView; no suena
dos audios; la sección local sigue funcionando sin red.

## Fase 2 — YouTube Music completo (siguiente)

- Playlists, historial y “me gusta”.
- Mini-player específico de música y cola.
- Filtros de búsqueda (canciones, álbumes, artistas).

**Aceptación:** una búsqueda de música ofrece canciones y álbumes; se reproduce
audio en segundo plano con controles.

## Fase 3 — Descargas `yt-dlp` + FFmpeg

- Portar `NouYtDlp.kt` de YT-Vault a un módulo Kotlin.
- Presets (MP4, mejor audio, MP3 con carátula), cookies, proxy y reintentos.
- Cola persistente con Room e integración en la biblioteca.

**Aceptación:** descargar un vídeo y una pista; la cola sobrevive al cierre; el
archivo aparece en el Reproductor.

## Fase 4 — Sync y paridad

- Cliente Supabase en Kotlin con el mismo esquema de YT-Vault.
- Merge, decisiones y tests portados a JUnit.
- i18n es/en, accesibilidad y backup local.

## Fase 5 — Release

- Firma desde `gradle.properties` (`VAULT_*`), versionCode y Fastlane.
- APK firmado y GitHub Release; checklist `pre-release`.

## Riesgos

| Riesgo | Mitigación |
|---|---|
| YouTube cambia y rompe NewPipe | Actualizar el extractor; la búsqueda seguirá funcionando |
| JitPack caído | El artefacto queda en caché local; se puede vendorizar el extractor |
| GPL-3.0 al distribuir | Publicar fuentes y avisos (ya documentado) |
| Dos motores de audio | Reproducción centralizada en `PlaybackConnection`/`PlaybackService` |
