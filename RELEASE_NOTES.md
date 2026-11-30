# Car Audio DSP Pro — Notas de Versión

## v6.7.0 — Renovación de calidad profesional

**Versión:** `6.7.0` (`versionCode 67000`)
**Autor / Marca:** **LM Produce — Producción de Luis Miguel**
**Paquete interno:** `com.caraudiodsp` · **applicationId sin cambios:** `com.aistudio.caraudio.vxpqtz`
(se conserva a propósito para que esta versión actualice las instalaciones existentes sin desinstalar)

### Correcciones de audio real

| Control | Antes | Ahora |
| :--- | :--- | :--- |
| Filtro subsónico | El interruptor se guardaba en un campo que el motor nunca leía: **no filtraba nada** | Conectado a la curva real del motor (`subsonicEnabled`) |
| Factor Q de HPF / LPF | Se guardaba y se mostraba, pero **no se aplicaba** al audio | Aplicado como resonancia en la frecuencia de corte |
| Desfase entre vistas del ecualizador | Las tablas de 10, 15 y 31 bandas se recalculaban con **dos algoritmos distintos**, produciendo valores desincronizados | Una sola fuente (31 bandas) y conversiones únicas y logarítmicas |

### Identidad y limpieza

- Paquete interno migrado de `com.example` a `com.caraudiodsp`, incluidas las acciones de los widgets.
- Tema renombrado de `Theme.MyApplication` a `Theme.CarAudioDspPro`.
- Eliminados: módulos de interfaz vacíos (cuenta en la nube, zona VIP, personalización, laboratorio legado), perfil de usuario en nube sin uso, imagen sin usar, restos de configuración de Firebase y pruebas de plantilla.
- Retirados 7 campos de configuración que nunca se aplicaban (ganancias de entrada/salida, headroom, sample rate, umbral de clipping y la marca de VIP de los presets).

### Diagnóstico honesto

La pantalla de Ajustes indica ahora, en lenguaje claro, **qué funciones no soporta el dispositivo**
(DynamicsProcessing 31B, BassBoost o anchura estéreo hardware) y **en qué modo está procesando**:
hardware, compatibilidad o sin efectos aplicados.

### Compatibilidad

- Android 7.0 (API 24) en adelante, targetSDK 36.
- Sin dependencias propietarias de Google ni Firebase.

---

# v6.5.0 (Edición Renovada Negro y Morado)

**Versión:** `v6.5.0` (`versionCode 65000`)  
**Autor / Marca:** **LM Produce — Producción de Luis Miguel** (`luismiguel38338@gmail.com`)  
**Plataforma:** Android 7.0+ (API 24+) · Target / Compile SDK 36  
**Motor:** Kotlin + Jetpack Compose Material 3 + Android AudioFX (`DynamicsProcessing`, `Equalizer`, `BassBoost`, `Virtualizer`, `LoudnessEnhancer`, `Visualizer`)

---

## Novedades Principales de v6.5.0

### 1. Nuevo Logo Oficial y Consola de Control Renovada (Negro OLED + Morado + Lila)
- Nuevo logotipo circular e icono adaptativo de **Car Audio DSP Pro** en Negro Profundo (`#05040A`), Morado Neón (`#A855F7`) y Lila (`#C084FC`), junto con paleta unificada en pantallas y widgets.
- Consola de control rediseñada con telemetría en vivo, control tonal maestro de 3 bandas (`Graves / Medios / Agudos`), selectores de pendiente `HPF / LPF` (`12 / 24 / 36 / 48 dB/oct` + factor `Q`), niveles armónicos (*Presencia, Claridad, Excitador*), parámetros completos del compresor MBC (*Threshold, Ratio, Attack, Release*) y pasos rápidos de volumen (`±10%`).
- Corrección de rangos y persistencia completa de bandas paramétricas, filtros y compresor.

### 2. Navegación Limpia de 5 Secciones (100% Local, Sin Inicio de Sesión Google)
1. **Inicio:** Resumen de sesión de audio del sistema, salida conectada (Bluetooth, AUX, USB o Altavoz), telemetría de salida/graves/limitador, estado real del motor AudioFX y accesos rápidos.
2. **Reproductor:** Controles multimedia oficiales del sistema (`AudioManager.dispatchMediaKeyEvent`), deslizador y botones de volumen `STREAM_MUSIC`, detección pasiva de sesión (`AudioPlaybackCallback`) y acceso directo a la app de música del teléfono sin bibliotecas duplicadas ni metadatos inventados.
3. **Procesador DSP:** Sub-pestañas ordenadas (**Ecualizador** 31B/10B/Paramétrico 5B, **Graves y Sub** con perilla 3D y **BassMode** *Normal / Potente / Extremo*, **Dinámica y Filtros** con HPF/LPF, Balance, Anchura Estéreo, Compresor MBC y Limitador, y **Presets y Perfiles** con **15 presets desbloqueados** + comparador **A/B**).
4. **Visualizador:** Cabina 3D y Subwoofers 3D reactivos, espectro RTA de 31 bandas, osciloscopio PCM, contador de Clipping, SPL relativo no calibrado (`dBA / dBC / dBZ`) y **Modo Ligero**.
5. **Ajustes:** Diagnóstico de hardware y permisos, perfil automático por tipo de salida, **Respaldo y Restauración JSON** (SAF), verificador de nuevas versiones en **GitHub Releases**, **7 guías paso a paso**, reproducción del video de bienvenida y Política de Privacidad local.

### 3. Video de Bienvenida Offline, 2 Widgets y Preparación F-Droid (Apache-2.0)
- Video MP4 local (~5 segundos) integrado en `res/raw/welcome_dsp_intro.mp4` al iniciar la app, con barra morada y botón **Saltar**.
- **2 Widgets** para pantalla de inicio de Android: **Control Musical** y **Procesador DSP**.
- Cero dependencias propietarias de Google/Firebase, `dependenciesInfo` desactivado para APK/AAB reproducibles, licencia `Apache-2.0` y metadatos Fastlane completos para **F-Droid**.

---

## Paquetes APK Generados por GitHub Actions

1. `CarAudio-DSP-Pro-v6.5.0-debug.apk` — Instalador directo de prueba y GitHub Releases.
2. `CarAudio-DSP-Pro-v6.5.0-release-signed.apk` — APK Release optimizado y firmado (con Secrets `KEYSTORE_BASE64`, `STORE_PASSWORD` y `KEY_PASSWORD`) para distribución directa, **Obtainium**, **APKPure** y **Aptoide**.
3. `SHA256SUMS.txt` — Sumas de verificación SHA-256 de todos los archivos publicados.
