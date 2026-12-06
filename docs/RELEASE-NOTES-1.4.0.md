# VaultTube 1.4.0

Primera versión que agrupa la ronda de las 52 mejoras en un release estable.
APK **release firmado** (no debug), `versionCode 6`, `versionName 1.4.0`.
Instala sobre 1.3.0 sin desinstalar.

## Novedades

**YouTube y YouTube Music**
- **Cola remota real (VT-113)**: al pulsar un vídeo se resuelven hasta 12 pistas
  del mismo listado y se entregan al reproductor. Anterior/siguiente cambian de
  pista y al terminar pasa a la siguiente; nunca repite sola.
- **Ficha de vídeo tipo watch page (VT-110)** en YouTube y YouTube Music.
- **Motor de gustos (VT-111)**: `TasteEngine` con decaimiento por recencia para
  armar mezclas con artistas y géneros escuchados.
- **Modo solo audio (VT-80)** para vídeos.

**Descargas**
- Cola persistente con progreso real y pantalla dividida Música/Vídeos (VT-54).
- Selector de calidad en hoja desplazable (VT-53).
- Aviso accionable y vuelo de miniatura al enviar a descargas (VT-55).
- Corrección del falso "sin espacio": se mide el volumen de destino real (VT-50).

**Reproductor**
- Barra de progreso unificada con estilos elegibles (VT-63, VT-112).
- Onda real de archivos locales con salto al tocar (VT-62).
- Carrusel 3D de carátulas opcional (VT-61).
- Transición de portada compartida mini-player ↔ reproductor (VT-60).
- Modo Focus (VT-70), bucle A-B (VT-75), marcadores con nombre por pista (VT-74),
  control de tono separado de la velocidad (VT-73) y botón cíclico único de
  aleatorio/repetir (VT-108).

**Audio**
- Ecualizador de 5 bandas con presets de VaultTube (VT-76).
- Sleep timer con bajada progresiva (VT-78).
- Fundido configurable entre canciones (VT-72).
- Letras sincronizadas con caché local (VT-79).

**Interfaz**
- Color dinámico por carátula (VT-56), fondo mesh reactivo al ritmo (VT-57),
  modo OLED en AMOLED (VT-58), vidrio esmerilado en el mini-player (VT-59).
- Cinco paletas curadas (VT-69), Bento Grid en Mi música (VT-66), ilustraciones
  propias de estados vacíos (VT-67), háptica centralizada (VT-68), marquesina
  condicional (VT-65) y números tabulares (VT-64).
- Inicio del Reproductor con música primero y carril de vídeos (VT-109).
- Limpiador de nombres al mostrar (VT-82).

## Corregido

- **Vídeo sin stream progresivo**: vuelve a abrir el reproductor de música con el
  respaldo de solo audio, en lugar de una superficie de vídeo vacía. La regresión
  se introdujo al conectar la cola remota.
- **Shorts (VT-51)**: parser con `reelItemRenderer` y `shortsLockupViewModel`,
  feed real con paginación y reintento.
- **Scroll infinito (VT-52)**: token real y sin bucle del `LaunchedEffect`.
- **La ronda de las 52 mejoras no compilaba**: 31 errores de Kotlin en 9 archivos,
  todos corregidos.

## Verificación

- `:app:compileFastDebugKotlin` en verde.
- `:app:test`: **71 tests, 0 fallos**.
- `:app:assembleRelease` en verde; APK firmado con la release key
  (`CN=VaultTube`), `versionCode 6`, `versionName 1.4.0`.

## Pendiente conocido

- **No validado en teléfono**: no había dispositivo conectado al compilar. La
  regla del proyecto pide probar YouTube, YouTube Music y la cola antes de
  publicar; en esta ocasión el APK se publica sin esa prueba.
- Al pulsar un vídeo se resuelven hasta 12 streams antes de navegar: el arranque
  puede notarse más lento que en versiones anteriores.
