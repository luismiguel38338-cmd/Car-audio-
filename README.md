<div align="center">

<img src="app/src/main/res/drawable/ic_car_audio_pro_logo.png" alt="Car Audio DSP Pro Logo" width="132" />

# CAR AUDIO DSP PRO — v6.7.0

### *Potencia tu Música • Negro OLED y Morado Profesional*

**LM Produce — Producción de Luis Miguel**  
Consola de procesamiento **AudioFX / DSP en tiempo real** y control oficial de sesiones multimedia para Android, construida con estética unificada **Negro Profundo + Morado Neón + Lila Estudio** y optimizada para fluidez en todo tipo de dispositivos Android (incluyendo gama de entrada con **Modo Ligero**).

[![Versión](https://img.shields.io/badge/Versi%C3%B3n-6.7.0%20(67000)-A855F7?style=for-the-badge)](RELEASE_NOTES.md)
[![Licencia](https://img.shields.io/badge/Licencia-Apache%202.0-C084FC?style=for-the-badge)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024--36)-9333EA?style=for-the-badge&logo=android&logoColor=white)](app/build.gradle.kts)
[![AudioFX DSP](https://img.shields.io/badge/Audio-DynamicsProcessing%20%2B%20RTA-E9D5FF?style=for-the-badge&labelColor=191230)](#motor-dsp-y-arquitectura)
[![GitHub Release](https://img.shields.io/github/v/release/luismiguel38338-cmd/Car-audio-?style=for-the-badge&color=A855F7&label=Releases)](https://github.com/luismiguel38338-cmd/Car-audio-/releases)

[5 Secciones](#-arquitectura-de-5-secciones) •
[Procesador DSP](#-motor-dsp-real-y-presets) •
[Widgets y Bienvenida](#-video-de-bienvenida-y-2-widgets) •
[Distribución APK](#-distribución-apk-multiplataforma) •
[Guía de Publicación](PUBLISHING_GUIDE.md) •
[Web Oficial y Privacidad](https://luismiguel38338-cmd.github.io/Car-audio-/)

<br />

<img src="app/src/main/res/drawable/img_car_audio_cockpit_1794912323387.jpg" alt="Cabina Automotriz 3D Car Audio DSP Pro" width="100%" />

</div>

---

## Arquitectura de 5 Secciones

La aplicación fue renovada integralmente eliminando módulos duplicados, selectores de colores y librerías locales redundantes, concentrando todo el flujo en **5 secciones principales** con paleta unificada **Negro OLED (`#05040A`), Morado (`#A855F7`) y Lila (`#C084FC`)**:

1. **Inicio**
   - Estado en tiempo real del motor AudioFX (`ACTIVO`, `COMPATIBLE` o `BYPASS`), dispositivo de salida (`Bluetooth`, `Cable / AUX`, `Audio USB`, `Altavoz`), estado de la sesión de audio del sistema y accesos rápidos a **BassMode**, presets populares y las demás secciones.
2. **Reproductor**
   - Integración con las APIs oficiales de audio del sistema Android (`AudioPlaybackCallback`, `AudioManager.dispatchMediaKeyEvent`, `STREAM_MUSIC`, `CATEGORY_APP_MUSIC`) para controlar **Reproducir / Pausar**, **Anterior**, **Siguiente**, volumen del sistema y abrir tu app de música favorita.
   - Transparencia total: nunca fabrica títulos, artistas ni carátulas ficticias cuando otra app restringe sus metadatos.
3. **Procesador DSP**
   - Organizado en 4 sub-pestañas limpias:
     - **Ecualizador:** 31 Bandas ISO de 1/3 de octava (`DynamicsProcessing` en Android 9+), 10 Bandas ISO y Paramétrico de 5 bandas (`Peaking`, `Low Shelf`, `High Shelf`, `Notch`), además de botón **Plano 0 dB**.
     - **Graves y Sub:** Perilla **RotaryKnob3D** de ganancia de bajos, selector **BassMode** (*Normal*, *Potente*, *Extremo* con limitador anti-clipping automático), frecuencia de Bass Boost (`30–80 Hz`), Sub-Bass y Filtro Subsónico.
     - **Dinámica y Filtros:** Preamplificador, Crossover `HPF / LPF`, Balance estéreo `L/R`, Anchura Estéreo 3D, `Loudness`, Compresor multibanda y Limitador de seguridad (`-0.5 dB`).
     - **Presets y Perfiles:** Comparación instantánea **A / B**, **15 presets calibrados desbloqueados** (incluyendo *Dembow dominicano, Reggaetón, Bachata, Merengue, Trap, Hip-Hop, Electrónica, Rock, Música vocal, Sub-Bass Competición, Acústica Cabina Pro*) y guardado ilimitado de perfiles propios locales.
4. **Visualizador**
   - **Cabina 3D Automotriz** y **Subwoofers 3D** reactivos al espectro real, analizador **RTA de 31 bandas**, osciloscopio PCM, medidores L/R, contador de saturación (`Clipping`), **SPL relativo (no calibrado)** con ponderación `dBA / dBC / dBZ`, telemetría de batería y **Modo Ligero**.
5. **Ajustes**
   - **Rendimiento y pantalla** (Modo Ligero y pantalla encendida en vehículo), **Diagnóstico AudioFX y Permisos** (`RECORD_AUDIO` / `POST_NOTIFICATIONS` con historial de alertas), **Perfil automático por salida**, **Respaldo completo JSON** (exportar / importar mediante Storage Access Framework `SAF`), **Comprobación de actualizaciones** vía GitHub Releases API, **7 guías paso a paso**, **Repetir video de bienvenida**, **Política de Privacidad local** y **Acerca de**.

---

## Video de Bienvenida y 2 Widgets

- **Pantalla de Bienvenida Offline (~5s):** Reproduce localmente el video MP4 `res/raw/welcome_dsp_intro.mp4` al iniciar la app en frío, con barra de progreso morada, botón **Saltar** y transición automática a **Inicio** (repetible desde Ajustes).
- **2 Widgets para Pantalla de Inicio:**
  - `Widget Control Musical`: estado de sesión del sistema, botones Anterior / Play-Pause / Siguiente y acceso directo a **Reproductor**.
  - `Widget Procesador DSP`: estado DSP, preset activo, ciclo rápido de **BassMode**, encendido **DSP ON / OFF** y acceso directo a **Procesador DSP**.

---

## Distribución APK Multiplataforma

| Plataforma | Formato | Automatización | Enlace / Guía |
| :--- | :--- | :--- | :--- |
| **GitHub Releases / Directo** | `.apk` Debug y Release firmado + `SHA256SUMS.txt` | Automático vía GitHub Actions | [`releases/latest`](https://github.com/luismiguel38338-cmd/Car-audio-/releases/latest) |
| **Obtainium (Android)** | `.apk` desde GitHub Releases | Detección automática por tag `v*` | `https://github.com/luismiguel38338-cmd/Car-audio-` |
| **APKPure / Aptoide** | `CarAudio-DSP-Pro-v6.7.0-release-signed.apk` | Generado con Secrets de firma | [PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md) |
| **F-Droid (100% FOSS)** | Código abierto Apache-2.0 | Sin Firebase, sin Google Sign-In, `dependenciesInfo` desactivado | [PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md) |
| **Web Oficial & Privacidad** | HTML5 Negro y Morado | Automático vía **GitHub Pages** | [`docs/index.html`](docs/index.html) |

---

## Motor DSP y Arquitectura

```text
app/src/main/java/com/caraudiodsp/
├── audio/        # CarAudioEngine (DynamicsProcessing 31B, Equalizer, BassBoost, RTA FFT, AudioPlaybackCallback)
├── data/         # LocalPreferencesStore, DspBackupRepository (SAF JSON), GitHubReleaseUpdateChecker
├── model/        # AppSection (5), DspSettings, EqualizerSettings (conversiones 10/15/31 en un solo lugar), EqPresetCatalog, ThemeModel
├── notification/ # CarAudioNotificationHelper (alertas de diagnóstico y clipping)
├── receiver/     # AudioSessionReceiver (detección pasiva de apertura/cierre de sesiones AudioFX)
├── viewmodel/    # CarAudioViewModel (StateFlow reactivo, perfiles por salida, A/B, respaldo y sesión)
├── widget/       # MusicControlWidgetProvider, DspControlWidgetProvider, WidgetUpdateHelper
└── ui/components/# Pantallas Jetpack Compose M3 (Splash MP4, Inicio, Reproductor, DSP, Visualizador, Ajustes)
```

### Modelo de ecualizador (v6.7.0)

La tabla de **31 bandas ISO es la única fuente de verdad**. Las vistas de 10 y 15 bandas se derivan
siempre de ella con `EqualizerSettings.bands10From31`, `bands31From10` y `bands15From31`, de modo que
un mismo ajuste se ve idéntico en todas las pestañas y en el respaldo JSON.

---

## Compilación y Pruebas

Requiere **JDK 21**, **Gradle 9.3.1** (el wrapper lo descarga) y la **plataforma Android 36.1**,
no solo la 36. El proyecto declara `compileSdk { version = release(36) { minorApiLevel = 1 } }`, así que
Android Studio debe tener instalado *Android SDK Platform 36.1*; por línea de comandos:

```bash
sdkmanager --install "platforms;android-36.1" "build-tools;36.0.0"
```

Después:

```bash
# Pruebas unitarias, de motor DSP y de interfaz (Robolectric + Roborazzi, sin dispositivo)
./gradlew :app:testDebugUnitTest

# APK instalable de depuración
./gradlew :app:assembleDebug

# APK firmado de publicación (requiere las variables de firma)
export KEYSTORE_PATH=/ruta/a/tu-upload-key.jks
export STORE_PASSWORD=...
export KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

En GitHub Actions el APK se genera automáticamente en cada push. Ver
[PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md) para la firma y la publicación.

---

<div align="center">

**CAR AUDIO DSP PRO v6.7.0** • Desarrollado por **LM Produce — Producción de Luis Miguel**  
Contacto: [`luismiguel38338@gmail.com`](mailto:luismiguel38338@gmail.com) • [Política de Privacidad](docs/privacidad.html)

</div>
