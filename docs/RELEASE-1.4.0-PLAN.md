# Plan de compilación y release — VaultTube 1.4.0

> Estado: **pendiente de ejecutar**. Preparado el 2026-12-06 sin compilar.
> Commit de partida: `6b0e9f4` (`versionCode 6`, `versionName 1.4.0`).
> Repo de build obligatorio: `C:\vt` (ruta corta).

## 0. Entorno (verificado)

- JDK: usar el 21, **no** el 25 que está en `JAVA_HOME`.
  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot`
- Firma: `~/.vaulttube/vaulttube-release.jks` + `VAULT_*` en
  `~/.gradle/gradle.properties`.
- `local.properties` con `sdk.dir` ya presente.
- Gradle 9.8.2 · AGP 9.5.1 · Kotlin 2.4.21 · compileSdk 37.

## 1. Compilar (en este orden, parando al primer fallo)

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot"
Remove-Item Env:VAULT_STORE_FILE -ErrorAction SilentlyContinue  # no: se lee de ~/.gradle
cd C:\vt
.\gradlew.bat :app:compileFastDebugKotlin
.\gradlew.bat :app:test
.\gradlew.bat :app:assembleRelease
```

Si la firma no se detecta, comprobar con:
`.\gradlew.bat :app:signingReport`

## 2. Puntos calientes a revisar si falla

1. **`YouTubeScreen.play()`** — reescrito en `6b0e9f4`: `firstUrl` ahora es
   `val` no nulo, `return@launch` temprano y `asMusic` calculado a partir de
   `StreamResult.Success.audioOnlyFallback`.
2. **`MainActivity`** — `RemoteQueueHandoff.take()` dentro de `LaunchedEffect`
   y las firmas de 4 argumentos de `onPlay`/`onPlayMusic`.
3. **Migraciones Room 14→16** (`14_15` download_tasks/sizeBytes, `15_16`
   track_bookmarks): escritas a mano; probar con base existente, no solo limpia.
4. **`EqManager.applyCustomPreset`** con `runCatching`: en dispositivos sin
   ecualizador no debe romper.
5. **`LyricsClient`** (lrclib.net): sin red debe devolver null.

## 3. Verificar el APK

```powershell
$apk = "C:\vt\app\build\outputs\apk\release\app-release.apk"
Get-Item $apk | Select-Object Length, LastWriteTime
(Get-FileHash $apk -Algorithm SHA256).Hash
# versionCode/versionName reales dentro del APK:
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\<ver>\aapt2.exe" dump badging $apk | Select-String "versionCode|versionName"
# firma:
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\<ver>\apksigner.bat" verify --print-certs $apk
```

Comprobar: `versionCode=6`, `versionName=1.4.0`, firmado con
`CN=VaultTube` (la release key), no con debug.

## 4. Prueba en el teléfono (regla del proyecto: no publicar si YouTube no va)

- Inicio de YouTube nunca en negro; búsqueda devuelve resultados.
- **Reproducir un vídeo en cola**: anterior/siguiente cambia de pista y al
  terminar pasa a la siguiente (VT-113).
- **Vídeo sin stream progresivo**: abre el reproductor de música, no una
  pantalla de vídeo negra (D-32).
- YouTube Music: reproducir, saltar, verificar que no repite sola.
- Descarga: cola, progreso real y sin falso "sin espacio".
- Arrancar tras actualizar desde 1.3.0 (migraciones Room).

## 5. Publicar el release

```powershell
cd C:\vt
git tag -a v1.4.0 -m "VaultTube 1.4.0: ronda de las 52 mejoras + cola remota"
git push origin v1.4.0

gh release create v1.4.0 "C:\vt\app\build\outputs\apk\release\app-release.apk#VaultTube-1.4.0.apk" `
  --repo wonk3210123-ship-it/VaultTube `
  --title "VaultTube 1.4.0" `
  --notes-file "C:\Users\herna\VaultTube\docs\RELEASE-NOTES-1.4.0.md"
```

Después: descargar el APK del propio release y verificar el sha256.

## 6. Cerrar la documentación

- `docs/00-MEMORIA-EFICIENTE.md`: `Estado` y `Calidad` con el resultado real
  (tests en verde, APK verificado).
- `docs/MEMORIA.md`: resultado de la compilación y de la prueba en teléfono.
- `CHANGELOG.md`: si la compilación obliga a corregir algo, añadirlo.
- `docs/BACKLOG-52.md`: mover VT-83…VT-107 a la siguiente ronda.
- Commit + push.
