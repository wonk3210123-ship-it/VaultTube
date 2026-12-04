# AGENTS.md — VaultTube

> Contrato de trabajo del proyecto. Léelo antes de tocar código.

## Qué es

Reproductor multimedia Android nativo (**Kotlin + Jetpack Compose + Media3**) para
**teléfono**, con biblioteca local como centro y **YouTube / YouTube Music** como
secciones extra. Sucesor nativo de **YT-Vault** (React Native), construido sobre
**O Media Player**.

> **Plataforma objetivo: teléfono Android** (vertical y horizontal). No es una app
> de TV: si se prueba en un televisor es solo como dispositivo de humo.

- Repo: `https://github.com/wonk3210123-ship-it/VaultTube` (privado, rama `master`).
- Upstream de la base: `https://github.com/mohamedaminelouati/O-Media-Player`.
- Upstream del extractor: `https://github.com/TeamNewPipe/NewPipeExtractor`.
- Ruta local de build: `C:\vt` (ruta corta por el límite de 260 caracteres de Windows).

## Reglas no negociables

- **Sin secretos en Git**: la firma se lee de `gradle.properties` o del entorno
  (`VAULT_STORE_FILE`, `VAULT_STORE_PASSWORD`, `VAULT_KEY_ALIAS`,
  `VAULT_KEY_PASSWORD`). Nunca contraseñas en `build.gradle.kts`.
- **Licencia GPL-3.0**: conservar avisos de O Media Player, OmegaPlayer y NewPipe
  Extractor. Las partes portadas de YT-Vault son AGPL-3.0 y se documentan en
  `THIRD-PARTY-NOTICES.md`.
- **Privacidad del reproductor**: la sección Reproductor no requiere red. Solo
  YouTube / YouTube Music usan Internet.
- **La UI no se bloquea**: red y extracción en `Dispatchers.IO`.
- **Offline primero** para la biblioteca local; la red solo se usa en YouTube.
- Antes de decir «listo»: `compileFastDebugKotlin` y `assembleFastDebug` en verde.
- **No publicar un release si YouTube o YouTube Music no funcionan como se pidió.**
  Verificar inicio (nunca negro), búsqueda, reproducción con sonido y las secciones
  de música antes de compilar o subir la release.
- Cada cambio se documenta en `CHANGELOG.md` y `docs/00-MEMORIA-EFICIENTE.md`.
- No hacer push al upstream de O Media Player ni de NewPipe.

## Secciones

`AppSection { PLAYER, YOUTUBE, YOUTUBE_MUSIC, MY_MUSIC, SETTINGS }` en
`ui/navigation/AppSection.kt`. La barra inferior muestra cuatro pestañas
(Reproductor, YouTube, YT Music, Mi música); Ajustes se abre desde el engranaje
superior de cada sección y se renderiza desde `MainActivity.kt` (`MainScreen`).

## Motor de YouTube

- Búsqueda: `data/youtube/InnerTubeClient.kt` (endpoint InnerTube de YouTube y
  YouTube Music).
- Reproducción: `data/youtube/NewPipeResolver.kt` (NewPipe Extractor v0.27.1 en
  JitPack, GPL-3.0). InnerTube directo devuelve `LOGIN_REQUIRED` por el chequeo
  anti-bot, así que no se usa para resolver streams.

## Comandos

```powershell
$env:PATH = "C:\Program Files\Android\Android Studio\jbr\bin;$env:PATH"   # si hace falta
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:assembleFastDebug
```

APK: `app/build/outputs/apk/fastDebug/app-fastDebug.apk`.

## Memoria

1. Al empezar: leer `docs/00-MEMORIA-EFICIENTE.md`.
2. Al terminar: actualizar estado, hecho, decisiones, pendientes, backlog (`VT-xx`)
   y riesgos; añadir entrada fechada en `docs/MEMORIA.md` si la sesión es grande.
