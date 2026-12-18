# Lark Player — Notas de auditoría para replicar (2026-12-08)

> Anotado sección por sección recorriendo la app en el teléfono (Xiaomi 12, Android 13).
> Versión de Lark auditada: `2026.11.6` (`versionCode 2026110609`).
>
> **Criterio:** aquí se documentan **patrones de interfaz y funcionalidad** para implementar
> en VaultTube con diseño propio. No se copian iconos, ilustraciones, logotipos ni recursos
> gráficos de Lark: esos son suyos. Se replican estructura, jerarquía, gestos y flujos.

---

## 0. Resumen de la arquitectura de Lark

Lark no usa barra inferior de pestañas. Usa **una sola pantalla de biblioteca** con:

1. **Barra superior**: avatar/mascota + tarjeta "Recuerdos {año}" + buscador + orden + ajustes.
2. **Chips horizontales desplazables**: Videos · Canciones · Playlists · Carpetas · Artistas · Álbumes.
3. **Lista / cuadrícula** según el chip activo.
4. **Mini-reproductor flotante** pegado abajo, con botón aleatorio y play/pausa.
5. **Todo lo demás** (ajustes, tema, ecualizador, letras) se abre encima.

Diferencia clave con VaultTube: Lark pone la **biblioteca local arriba y todo lo demás dentro de
ella**. VaultTube usa 4 pestañas inferiores + YouTube. Decisión pendiente: adoptar el modelo
de chips o mantener pestañas.

---

## 1. Pantalla principal — chip "Canciones"

| Elemento | Detalle a replicar |
|---|---|
| Fila de canción | Carátula cuadrada ~64 dp con esquinas redondeadas, título en **negrita** y debajo artista · álbum |
| Título | Una línea con elipsis al final; la segunda línea es `Artista - Álbum` en gris |
| Carátula | Se usa la del archivo; si no hay, color plano derivado |
| Toque | Reproduce y abre el Now Playing |
| Menú | No hay "tres puntos" visible: el menú aparece con **long-press** |
| Espaciado | Filas altas (~96 dp), mucho aire entre carátula y texto |
| Selección | Long-press entra en modo selección múltiple (inferido del patrón, **verificar**) |

**Detalle importante:** la lista **no** muestra duración ni barra de progreso. Es más limpia
que la de VaultTube, que sí las muestra.

---

## 2. Chip "Videos"

- Misma estructura de fila, con miniatura 16:9 o cuadrada recortada.
- Al tocar, reproduce en **reproductor de vídeo** con controles superpuestos.
- Separado por completo del audio: mismo patrón que `VT-234`.

---

## 3. Chip "Playlists"

Estructura de **tarjetas grandes** (no filas), cada una con:

| Tarjeta | Contenido |
|---|---|
| **Agregar nuevo** | Tarjeta superior con `+` grande y texto "Agregar nuevo" |
| **Canciones favoritas** | Corazón rojo, contador, y **2 pistas de vista previa** con icono de nota |
| **Recientemente reproducido** | Icono de reloj, contador (100), 2 pistas de vista previa |
| **Más reproducido** | Icono de llama, contador (100), 2 pistas |
| **Con letras** | Icono de subtítulos, contador (111), 2 pistas |

**Patrón clave a copiar:** las **playlists inteligentes automáticas** generadas por la app
(favoritas, recientes, más reproducidas, con letras). No requieren que el usuario las cree.
Es una de las funciones que más valor aporta y VaultTube no tiene.

Cada tarjeta muestra carátula compuesta (collage de 4 portadas o la de la primera pista).

---

## 4. Chip "Carpetas"

Agrupada en dos secciones con encabezado:

### 4.1 "Unidad de nube"
- Tarjeta **Google Drive** con icono de nube + logo Drive superpuesto.
- Texto: "Haz copia de seguridad y restaura tu música".
- **Función a replicar:** respaldo/restauración de la biblioteca en la nube.

### 4.2 "Almacenamiento interno"
Filas con:
- **Icono de carpeta azul** + logo de la app de origen superpuesto (WhatsApp, SnapTube…).
- Nombre de la carpeta en negrita.
- **Contador** a la derecha (169, 6, 3).
- **2 pistas de vista previa** debajo con icono de nota musical.

Carpetas detectadas en el teléfono: `SnapTube Audio` (169), `WhatsApp Audio` (6), `Download` (3).
**Valor:** reconocer el origen del archivo y mostrar su logo añade mucha sensación de producto.

---

## 5. Chip "Artistas"

- Fila con **avatar circular** (~72 dp) + nombre en negrita + contador de pistas + 2 pistas de
  vista previa.
- Sin fondo de color: la carátula circular flota sobre el fondo oscuro.
- Al tocar abre la ficha del artista (**verificar** contenido).

---

## 6. Chip "Álbumes"

- Mismo patrón que Artistas, **con una diferencia visual clara**: la carátula circular va
  dentro de un **cuadrado con el color dominante de la portada** y esquinas redondeadas.
- Ese detalle (color extraído de la carátula como fondo del marco) es muy barato de implementar
  con `androidx.palette` y da un acabado premium.

---

## 7. Hoja "Ordenar"

Bottom sheet con título "Ordenar álbumes por" y opciones en texto grande:

- Más recientes
- Más reproducido
- A a Z
- Lo más contados

- La opción activa va en **azul**; a la derecha hay un botón de **ascendente/descendente**.
- El título cambia según el chip: "Ordenar álbumes por", "Ordenar canciones por", etc.

**Patrón:** sheet simple, sin iconos, tipografía grande, una sola columna.

---

## 8. Buscador

- Campo con icono de lupa y placeholder "Buscar...".
- Se abre como pantalla propia (**verificar** si tiene historial y sugerencias).

---

## 9. Pantalla "Ajustes"

Encabezado grande "Ajustes" con botón atrás circular. Se agrupa en **tarjetas redondeadas**
con icono a la izquierda, etiqueta y **valor actual a la derecha**, más chevron.

### 9.1 Grupo 1
| Ítem | Valor / función |
|---|---|
| Tiempo de reproducción | Con insignia "Recuerdos 2026" (estadísticas del año) |
| Respaldar y guardar | "Iniciar sesión" → cuenta/nube |

### 9.2 Grupo 2
| Ítem | Valor |
|---|---|
| Tema | "Clásico / Medio" |
| Temporizador para dormir | "Apagar" |
| Premium | "Permanente" (en violeta) |

### 9.3 Grupo 3
| Ítem | Valor |
|---|---|
| Archivos ocultos | "10 archivos" |
| Eliminado recientemente | "15 archivos" |
| Ajustes de reproducción | — |
| Evitar que la música se detenga | — |
| Configuración de notificaciones | — |
| Idioma | "Español" |

### 9.4 Grupo 4
| Ítem | Valor |
|---|---|
| Opinión | — |
| Sobre | Insignia "NUEVO" |

**Patrón a copiar:** fila con **valor actual visible** (no solo la etiqueta). VaultTube muestra
solo la etiqueta y obliga a entrar para ver el valor.

---

## 10. "Ajustes de reproducción"

Pantalla con 3 interruptores y descripción bajo cada uno:

| Opción | Descripción |
|---|---|
| Reproduce junto con otras aplicaciones | Audio simultáneo con otras apps |
| Reproducción sin pausas | "Elimina cualquier espacio o pausa que pueda producirse entre pistas" (gapless) |
| Crossfade | "Establezca el desvanecimiento y la superposición entre pistas" |

Debajo, un bloque de ayuda: **"¿Se detuvo la reproducción de música?"** con botón
**"Intenta solucionar el problema"**.

**Patrón:** incluir un botón de auto-diagnóstico para el problema de que la música se detenga
en segundo plano. Muy útil en Xiaomi/MIUI, donde es el fallo número uno.

---

## 11. "Eliminado recientemente" (papelera)

- Pestañas **Audio / Vídeo** arriba.
- **Empty state** con ilustración propia (documento + auriculares) y texto
  "Ningún audio eliminado en los últimos 30 días."
- **Regla de negocio:** los archivos borrados se guardan **30 días**.
- En Ajustes muestra el contador ("15 archivos").

---

## 12. Pantalla "Tema" (la más importante para ti)

Es una pantalla completa con **vista previa en vivo** de la app real.

### 12.1 Estructura
1. **Motor de vista previa**: miniaturas de la pantalla principal renderizadas con cada tema.
   Se ve la app de verdad (barra, chips, lista, mini-reproductor) con el tema aplicado.
2. **Modo de visualización**: selector `Medio` / `Grande` arriba a la derecha.
   - `Medio` = lista compacta de filas.
   - `Grande` = cuadrícula 2×2 con carátulas grandes y título debajo.
3. **Carrusel horizontal** de miniaturas de tema; se asoma la siguiente tarjeta.
4. **Selector de modo**: `Oscuro` · `Claro` · `Sistema` en una barra segmentada.
5. **Paleta de acentos**: fila de círculos de color.
   - Primer círculo: icono de **"tema desde imagen"** (importar paleta de una foto).
   - Segundo: círculo con **check** sobre fondo negro (acento neutro/actual).
   - Resto: azul, verde, magenta, naranja… (desplazable).

### 12.2 Lo que hay que copiar sí o sí
- **Vista previa en vivo** con la app real, no un mockup abstracto.
- **Carrusel con la siguiente tarjeta asomando** (indica que hay más).
- **Dos densidades**: medio y grande.
- **Tema desde imagen**.
- **Tres modos**: oscuro, claro, sistema.

Esto es exactamente `VT-404`, `VT-405`, `VT-406` y `VT-407` del backlog de VaultTube.

---

## 13. Now Playing (reproductor)

Pantalla sin mini-reproductor: el reproductor **sustituye** la vista.

| Elemento | Detalle |
|---|---|
| Fondo | Color plano derivado de la carátula (verde oliva con esa portada) |
| Carátula | Cuadrada grande, esquinas muy redondeadas, ocupa ~70 % del ancho |
| Título | Debajo de la carátula, **enorme y en negrita**, puede ocupar 2 líneas |
| Corazón | A la derecha, outline si no es favorito |
| Menú | Tres puntos a la derecha |
| Barra | Muy fina (~4 dp), sin tiempos encima |
| Tiempos | Pequeños, debajo de la barra, a izquierda y derecha |
| Controles | **Solo 3**: anterior · play/pausa grande · siguiente, muy separados |
| Fila inferior | Ecualizador (izq.) · botón "Letras" (centro, píldora) · cola+aleatorio (der.) |

**Diferencias con VaultTube:** Lark oculta todo lo secundario detrás de menús. VaultTube
muestra más cosas en pantalla. Lark se siente más limpio.

---

## 14. Mini-reproductor

- Pegado al borde inferior, esquinas superiores redondeadas, fondo oscuro elevado.
- Carátula cuadrada a la izquierda.
- Título en **negrita** + artista debajo en gris.
- A la derecha: **aleatorio** y **play/pausa** (círculo con anillo).
- En VaultTube el orden es anterior/siguiente/play; aquí es solo aleatorio + play.
- **No** muestra barra de progreso en el mini. VaultTube sí.
- **No** tiene botón cerrar visible. VaultTube sí (la X).

---

## 15. Patrones transversales que conviene adoptar

| # | Patrón | Por qué |
|---|---|---|
| P-1 | Chips horizontales en vez de barra inferior para la biblioteca | Aprovecha el alto y permite más categorías |
| P-2 | Playlists inteligentes automáticas | Valor inmediato sin trabajo del usuario |
| P-3 | Filas con 2 pistas de vista previa en playlists/carpetas/artistas | Muestra contenido sin entrar |
| P-4 | Color dominante de la carátula como marco | Acabado premium con `palette` |
| P-5 | Contadores numéricos a la derecha de cada grupo | Da sensación de control |
| P-6 | Valor actual visible en cada fila de Ajustes | Menos toques |
| P-7 | Bottom sheets de una columna con tipografía grande | Rápido de leer |
| P-8 | Empty states con ilustración propia + texto explicativo | Ya lo tienes, pero sin ilustración |
| P-9 | Papelera de 30 días | Evita pérdidas accidentales |
| P-10 | Botón de auto-diagnóstico de reproducción | Resuelve el fallo #1 en MIUI |
| P-11 | Tema con vista previa real y dos densidades | Lo que pediste |
| P-12 | Long-press para el menú contextual, sin tres puntos | Lista más limpia |

---

## 16. Pendiente de revisar (no se alcanzó)

El teléfono se retiró antes de terminar. Falta auditar:

- [ ] Ficha de artista y de álbum (al tocar una fila).
- [ ] Detalle de playlist y edición.
- [ ] Modo selección múltiple (long-press).
- [ ] Menú contextual de una canción.
- [ ] Pantalla de letras.
- [ ] Ecualizador.
- [ ] Temporizador para dormir.
- [ ] Archivos ocultos.
- [ ] Configuración de notificaciones.
- [ ] "Recuerdos 2026" / estadísticas.
- [ ] Premium (solo referencia de qué se paga).
- [ ] Buscador con historial.
- [ ] Reproductor de vídeo y gestos.

---

## 17. Cómo continuar

1. Revisar los pendientes de la §16 en la próxima sesión con el teléfono.
2. Cruzar estos patrones con `docs/BACKLOG-RECONSTRUCCION.md` de VaultTube.
3. Priorizar: **Tema** (P-11), **playlists inteligentes** (P-2), **papelera** (P-9) y
   **auto-diagnóstico** (P-10) son los de mejor relación valor/esfuerzo.
4. Después las otras dos apps de referencia que quieras comparar.
