# VaultTube

Reproductor multimedia **para teléfono Android**, con tu biblioteca local como
centro y **YouTube / YouTube Music** como secciones extra, sin anuncios y sin
WebView.

Sucesor nativo de **YT-Vault**, construido sobre
[O Media Player](https://github.com/mohamedaminelouati/O-Media-Player) (GPL-3.0,
a su vez basado en [OmegaPlayer](https://github.com/arslandaim-hub/OmegaPlayer)).

---

## Secciones

La app se divide en cuatro pestañas que se cambian desde la barra inferior y
conservan su estado:

| Sección | Qué hace |
|---|---|
| **Reproductor** | Biblioteca local (vídeo, audio, playlists, historial), reproductor Media3, PiP, gestos, EQ, cola y mini-player. |
| **YouTube** | Búsqueda nativa de vídeos y reproducción sin WebView (InnerTube + NewPipe Extractor). |
| **YouTube Music** | Búsqueda en YouTube Music y reproducción en audio. |
| **Ajustes** | Tema, reproductor, accesibilidad y ajustes de la app. |

## Temas y personalización

- **45 paletas** organizadas en 15 estilos: gamer, paisajes, rap, rock, jazz,
  reggae, reguetón, vallenato, ranchera, animales, carros, póster, artistas,
  álbum y creativo.
- **Tema desde una imagen**: elige una foto y la app extrae sus colores
  (Palette) para el tema claro y oscuro.
- **Fondo propio** con punto de enfoque de 3×3; se muestra en YouTube y
  YouTube Music con un velo para mantener la legibilidad.
- Ajustes → **Galería de temas**.

## Descargas

Cada resultado de YouTube y YouTube Music tiene un botón de descarga con
selector de calidad:

- **Vídeo**: todos los formatos progresivos disponibles (144p a 4K, con audio).
- **Audio**: todas las pistas de audio disponibles por bitrate.

Las descargas van a la carpeta pública **Descargas** (MediaStore en Android 10+)
y continúan en segundo plano al cambiar de pestaña.

## Estado

- **Release 1.0.0** firmada y publicada.
- Base nativa para teléfono Android (retrato), `minSdk` 26, `targetSdk` 37.
- YouTube y YouTube Music: búsqueda nativa, reproducción y descarga.
- Pendiente: playlists propias de YouTube, historial de búsquedas y sincronía
  de cuenta.

## Requisitos

- JDK 17 o superior.
- Android SDK con la plataforma 37.
- No hace falta instalar Gradle: se usa el wrapper.

## Compilar

```powershell
# Windows — desarrollo
.\gradlew.bat :app:assembleFastDebug

# Windows — release firmada
.\gradlew.bat :app:assembleRelease

# macOS / Linux
./gradlew :app:assembleFastDebug
```

El APK de desarrollo sale en `app/build/outputs/apk/fastDebug/` y el de release
en `app/build/outputs/apk/release/app-release.apk`.

Para firmar, define `VAULT_STORE_FILE`, `VAULT_STORE_PASSWORD`,
`VAULT_KEY_ALIAS` y `VAULT_KEY_PASSWORD` en `~/.gradle/gradle.properties` o en
el entorno. Nunca subas el keystore ni las contraseñas al repositorio.

---

## Licencia y créditos

Este proyecto se distribuye bajo **GPL-3.0**, la misma licencia de la base:

- [O Media Player](https://github.com/mohamedaminelouati/O-Media-Player) —
  Mohamed Amine Louati (GPL-3.0).
- [OmegaPlayer](https://github.com/arslandaim-hub/OmegaPlayer) — Arsalan Daim Shar.
- [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor) (GPL-3.0).
- Partes portadas de YT-Vault (AGPL-3.0) conservarán su licencia y se avisarán en
  `THIRD-PARTY-NOTICES.md` cuando se incorporen.

No está afiliado a YouTube ni a Google. Descarga y reproduce únicamente contenido
con permiso.
