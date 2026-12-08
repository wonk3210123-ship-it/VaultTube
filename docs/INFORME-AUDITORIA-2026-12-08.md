# Informe de auditoría — VaultTube (2026-12-08)

> Auditoría en **solo lectura** sobre `origin/master`. No se modificó código,
> no se compiló y no se ejecutaron tests. Todos los datos provienen de `git`,
> de `gh` y de los metadatos Maven oficiales; lo que no se pudo comprobar se
> marca como tal.

## 1. Ficha del proyecto

| Campo | Valor |
|---|---|
| Repo | `wonk3210123-ship-it/VaultTube` (privado) |
| Origen | Fork de `mohamedaminelouati/O-Media-Player` (GPL-3.0) |
| Rama | `master` |
| HEAD auditado | `5ec66f3` — `feat(favoritos): VT-223, VT-509, VT-510, VT-222 y VT-512` |
| Sincronía | 0 commits por detrás, 0 por delante, árbol limpio |
| Versión | `1.6.0`, `versionCode = 8` |
| Aplicación | `com.vaulttube.app` · `namespace = com.mohamedaminelouati.oplayer` |
| Stack | Kotlin 2.4.21 · Compose M3 · Media3 1.11.1 · Hilt · Room 17 · OkHttp · NewPipe Extractor 0.27.1 |
| SDK | `minSdk 26` · `targetSdk 37` · `compileSdk 37` |
| Release vigente | `v1.6.0`, publicada 2026-12-08 00:24 UTC, APK `VaultTube-1.6.0.apk` firmado V2 |
| Código | 136 archivos Kotlin, 14 archivos de test, 75 tests (según la memoria) |

## 2. Actualizaciones pendientes

Versiones contrastadas contra `dl.google.com/dl/android/maven2`, `repo1.maven.org`,
JitPack y `services.gradle.org`.

### 2.1 Parches y minors de bajo riesgo

| Pieza | Actual | Última estable | Salto |
|---|---|---|---|
| Gradle wrapper | 9.8.2 | **9.9.3** | minor |
| AGP | 9.5.1 | **9.5.3** | patch (9.6 sigue en alpha) |
| KSP | 2.3.13 | **2.3.15** | patch |
| Hilt | 2.60.1 | **2.61** | patch |
| Wire runtime | 7.1.2 | **7.2.2** | minor |
| BouncyCastle `bcprov` / `bcpkix` (forzados) | 1.86 | **1.87** | patch |
| commons-lang3 (forzado) | 3.21.0 | **3.22.0** | minor |

### 2.2 Cambios que arrastran migración

| Pieza | Actual | Última estable | Salto |
|---|---|---|---|
| Kotlin | 2.4.21 | **2.5.0** | major de lenguaje |
| Compose BOM | 2026.09.00 | **2026.12.00** | 3 releases |
| Lifecycle | 2.10.0 | **2.11.1** | minor |
| Navigation | 2.8.8 | **2.10.2** | 2 minors |
| Coil | 2.7.0 (`io.coil-kt`) | **3.7.0** (`io.coil-kt.coil3`) | major + cambio de grupo |
| OkHttp | 4.12.0 | **5.5.1** | major |
| Haze | 1.7.3 | **2.2.0** | 2 majors |

### 2.3 Ya al día

Media3 1.11.1 · Room 2.8.5 · NewPipeExtractor 0.27.1 · DataStore 1.3.0 ·
Paging 3.5.3 · Core-KTX 1.19.1 · Activity-Compose 1.13.0 · AppCompat 1.8.0 ·
desugar_jdk_libs 2.1.5 · profileinstaller 1.4.1 · JUnit 4.13.2 · Espresso 3.7.0 ·
Baseline Profile 1.5.0.

> Nota de honestidad: varias librerías publican hoy versiones `alpha`/`rc` más
> nuevas que la estable (Activity 1.14.0-alpha03, Core-KTX 1.20.0-rc01,
> Lifecycle 2.12.0-alpha07, Paging 3.6.0-alpha01, Media3 1.12.0-rc01,
> Baseline Profile 1.6.0-alpha03, AGP 9.6.0-alpha08). Este informe recomienda
> **solo estables**.

## 3. Fallos de proceso (prioridad máxima)

Estos hallazgos no son deuda de código: son fallos de infraestructura que dejan
el proyecto sin red de seguridad.

| # | Hallazgo | Evidencia |
|---|---|---|
| P-1 | **La CI nunca ha corrido ni una vez** | `gh api .../actions/runs` devuelve `total_count = 0` en VaultTube. Hay 4 workflows activos y `android.yml` dispara en cada push a `master`. |
| P-2 | **El lint no puede fallar** | `app/build.gradle.kts:70` → `lint { abortOnError = false }`. Se ejecuta y se ignora el resultado. |
| P-3 | **Dependabot está inactivo** | Existe `.github/dependabot.yml`, pero las alertas de dependencias y de vulnerabilidades están **deshabilitadas** (`403` y `404` de la API). Cero PRs propias en este repo. |
| P-4 | **El auto-merge de Dependabot no funciona** | El workflow se autoaprueba con `GITHUB_TOKEN` y GitHub lo prohíbe: `GitHub Actions is not permitted to approve pull requests`. Falla en cada ejecución. |
| P-5 | **El workflow de release subiría un APK sin firmar** | `.github/workflows/release.yml` publica `app/build/outputs/apk/release/app-release-unsigned.apk`. |

**Consecuencia:** cualquier subida de dependencias se hace a ciegas. En este
informe, ningún cambio de versión puede considerarse «verificado» hasta que P-1
y P-2 estén resueltos y la compilación corra en la PC de casa.

## 4. Deuda técnica verificada

| ID | Hallazgo | Ubicación | Riesgo |
|---|---|---|---|
| D-1 | **Compose con doble fuente de versión**: el BOM `2026.09.00` convive con `ui-text 1.11.2`, `foundation-layout 1.11.3` y `animation-core 1.11.3` declaradas sueltas | `gradle/libs.versions.toml:19-21` | El BOM no manda; subirlo no surte efecto en esos artefactos |
| D-2 | **Media3 fuera del catálogo**: `media3-exoplayer-hls` y `media3-exoplayer-dash` con `1.11.1` literal | `app/build.gradle.kts` | Actualizar Media3 exige tocar dos sitios; riesgo de desalineación |
| D-3 | **Marca heredada viva**: `namespace = com.mohamedaminelouati.oplayer` y strings `"O Media Player v:%1$s"`, `"Authenticate to access O Media Player"`, `developer_info` | `app/build.gradle.kts:10`, `res/values/strings.xml` | Se ve en la UI y en Ajustes; afecta a la identidad del producto |
| D-4 | **Código muerto `isMerge`**: se escribe y nadie lo lee | `ui/navigation/Screen.kt:15` | Confusión; ya estaba anotado en la memoria como pendiente |
| D-5 | **Manifiesto inflado**: ~45 `activity-alias` de iconos con uno solo habilitado | `AndroidManifest.xml` | Mantenimiento pesado para cada icono nuevo |
| D-6 | **Gradle en modo conservador**: `org.gradle.parallel` está comentado | `gradle.properties` | Compilación más lenta de lo necesario |

## 5. Documentación desincronizada

| Documento | Qué dice | Realidad |
|---|---|---|
| `docs/00-MEMORIA-EFICIENTE.md` §0 | Fases 0, 1, 2 y 12 cerradas; versión 1.6.0 | Correcto |
| `docs/00-MEMORIA-EFICIENTE.md` tabla «Estado actual» | «Fase 0 casi cerrada (10/12). Falta VT-209 y VT-210» | **Contradice** al §0. VT-209 y VT-210 figuran **Hechos** en ambas tablas de backlog |
| `docs/TRASPASO-PC-CASA.md` | HEAD `17637fc`; «Fase 2 parcial, falta conectar en `MainActivity`» | HEAD real `5ec66f3`; la fase 2 se cerró en `462113a` y el `CHANGELOG` 1.6.0 la da por cerrada |

El backlog interno es coherente entre sí; lo que falla son las cabeceras de la
memoria y el documento de traspaso, que quedaron dos revisiones atrás.

## 6. Estado del backlog

| Fase | Ítems | Estado hoy |
|---|---|---|
| 0 — Cimientos técnicos | 12 | Cerrada |
| 1 — Identidad visual | 3 | Cerrada |
| 2 — Navegación y shell | 7 | Cerrada (`462113a`) |
| 3 — Preferencias + onboarding | 15 | Sin empezar |
| 4 — Reproductor de música | 34 | Sin empezar |
| 5 — Mini reproductor | 7 | Sin empezar |
| 6 — Volumen, favoritos, EQ | — | Parcial (VT-222/223/509/510/512 en `5ec66f3`) |
| 7 — Biblioteca | 15 | Sin empezar |
| 8 — YouTube | 47 | Sin empezar |
| 9 — YouTube Music | 17 | Sin empezar |
| 10 — Búsqueda | 6 | Sin empezar |
| 11 — Mi música y Recuerdos | 18 | Sin empezar |
| 12 — Barras de progreso | 8 | Cerrada salvo VT-427 |
| 13 — Temas avanzados | 19 | Sin empezar |
| 14 — Sistema y accesibilidad | 9 | Iniciada (VT-435, VT-436) |

- **164 ítems en estado `Nueva`** en `docs/BACKLOG-RECONSTRUCCION.md` (de 187 con ID `VT-`).
- **25 ítems pendientes** en `docs/BACKLOG-52.md`.
- Total estimado: **205 ítems** según el reporte de fases.

## 7. Orden recomendado de actualizaciones

El orden no es por tamaño del salto, sino por **qué desbloquea qué**. Un bump sin
CI no se puede cerrar con criterio, así que la infraestructura va primero.

| # | Acción | Por qué en esta posición |
|---|---|---|
| 1 | Reparar la CI y poner `abortOnError = true`; corregir `release.yml` | Sin esto no hay forma de saber si un bump rompe algo. Es el bloqueo raíz |
| 2 | KSP 2.3.15 + Hilt 2.61 | Parches alineados entre sí, sin tocar Kotlin |
| 3 | AGP 9.5.3 + Gradle 9.9.3 | Van juntos: AGP nuevo exige wrapper nuevo |
| 4 | Compose BOM 2026.12.00 | Antes hay que eliminar D-1, o el BOM sigue sin mandar |
| 5 | Kotlin 2.5.0 | Solo después de 2, 3 y 4; es el cambio de lenguaje |
| 6 | Coil 3, OkHttp 5, Haze 2 | Cada uno como migración aislada, nunca en bloque |
| 7 | D-3, D-4, D-5, D-6 | Deuda barata y sin riesgo; se puede intercalar |

**Advertencia sobre el orden:** si se sube Kotlin 2.5.0 antes que AGP y KSP, el
compilador de Compose y KSP pueden quedar desalineados y el build romper. La
ficha del proyecto exige que la compilación la haga la PC de casa, así que cada
paso debe cerrarse allí.

## 8. Lo que no se pudo comprobar

- **No se compiló nada** en esta PC: la memoria del proyecto reserva la
  compilación para la PC de casa.
- **No se ejecutaron los 75 tests**: requieren el toolchain Android.
- **No se validó la app en dispositivo**: no hay teléfono conectado.
- **No hay escaneo de vulnerabilidades**: las alertas están deshabilitadas (P-3),
  así que no existe dato de seguridad de dependencias para este repo.

## 9. Cómo se obtuvo

```powershell
git log --oneline -40 --date=short --pretty=format:"%h %ad %s"
git rev-list --count HEAD
git status --short --branch
gh release list --limit 30 --repo wonk3210123-ship-it/VaultTube
gh api "repos/wonk3210123-ship-it/VaultTube/actions/runs?per_page=1" --jq ".total_count"
gh run list --repo wonk3210123-ship-it/VaultTube --limit 15
gh api "repos/wonk3210123-ship-it/VaultTube/actions/workflows" --jq ".workflows[]"
gh api "repos/wonk3210123-ship-it/VaultTube/dependabot/alerts?state=open"
gh api "repos/wonk3210123-ship-it/VaultTube/vulnerability-alerts"
```

Versiones: `maven-metadata.xml` de Google Maven, Maven Central, JitPack y
`https://services.gradle.org/versions/current`.

**Fuentes internas:** `AGENTS.md`, `docs/00-MEMORIA-EFICIENTE.md`,
`docs/BACKLOG-RECONSTRUCCION.md`, `docs/BACKLOG-52.md`,
`docs/PLAN-IMPLEMENTACION-POR-MEJORA.md`, `docs/TRASPASO-PC-CASA.md`,
`CHANGELOG.md`, `app/build.gradle.kts`, `build.gradle.kts`,
`gradle/libs.versions.toml`, `gradle.properties`, `AndroidManifest.xml`,
`.github/workflows/*.yml`, `.github/dependabot.yml`.
