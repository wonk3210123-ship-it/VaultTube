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

## Estado

- Base nativa **compilando** (`assembleFastDebug`).
- YouTube: búsqueda y resolución de stream con NewPipe Extractor.
- Pendiente: playlists, historial y descargas con `yt-dlp`, y pulido de YouTube Music.

## Requisitos

- JDK 17 o superior.
- Android SDK con la plataforma 37.
- No hace falta instalar Gradle: se usa el wrapper.

## Compilar

```powershell
# Windows
.\gradlew.bat :app:assembleFastDebug

# macOS / Linux
./gradlew :app:assembleFastDebug
```

El APK sale en `app/build/outputs/apk/fastDebug/`.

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
