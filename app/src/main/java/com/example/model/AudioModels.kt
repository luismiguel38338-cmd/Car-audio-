package com.example.model

import androidx.compose.runtime.Immutable

enum class AppSection(
    val route: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String
) {
    HOME("home", "Inicio", "Inicio", "Estado de audio, sesión musical activa y accesos rápidos"),
    PLAYER("player", "Reproductor", "Reproductor", "Control de sesiones del sistema y volumen multimedia"),
    DSP("dsp", "Procesador DSP", "DSP", "Ecualizador 31B/10B, graves, filtros, dinámica y presets"),
    VISUALIZER("visualizer", "Visualizador", "Visualizador", "Cabina 3D, espectro RTA 31B, osciloscopio y medidores dB"),
    SETTINGS("settings", "Ajustes", "Ajustes", "Diagnóstico, perfiles, respaldo JSON, actualizaciones y guías")
}

@Immutable
data class ExternalSessionState(
    val audioSessionId: Int = 0,
    val sourcePackageName: String? = null,
    val sourceAppLabel: String? = null,
    val isSystemMusicActive: Boolean = false,
    val isPlaying: Boolean = false,
    val trackTitle: String? = null,
    val artistName: String? = null,
    val albumName: String? = null,
    val hasArtwork: Boolean = false,
    val activeStreamsCount: Int = 0,
    val isMetadataRestrictedByPolicy: Boolean = true
) {
    val sourceDisplayName: String
        get() = sourceAppLabel?.takeIf { it.isNotBlank() }
            ?: sourcePackageName?.takeIf { it.isNotBlank() }
            ?: "Sesión de Audio del Sistema"
}

@Immutable
data class AppUpdateCheckState(
    val isChecking: Boolean = false,
    val currentVersion: String = "6.5.0",
    val latestVersion: String? = null,
    val updateAvailable: Boolean = false,
    val releaseNotes: String? = null,
    val releaseUrl: String? = null,
    val apkDownloadUrl: String? = null,
    val statusMessage: String = "Comprueba nuevas versiones oficiales en GitHub Releases",
    val errorMessage: String? = null,
    val checkedAtMs: Long? = null
)

enum class BassMode(
    val label: String,
    val description: String,
    val defaultBoostDb: Float,
    val defaultCenterHz: Float,
    val defaultSubBassDb: Float,
    val defaultPunch: Float,
    val forceLimiter: Boolean
) {
    NORMAL(
        label = "Normal",
        description = "Graves balanceados y firmes para uso diario en cabina",
        defaultBoostDb = 5.0f,
        defaultCenterHz = 50f,
        defaultSubBassDb = 4.0f,
        defaultPunch = 2.5f,
        forceLimiter = false
    ),
    POWERFUL(
        label = "Potente",
        description = "Graves profundos con pegada marcada y definición vocal limpia",
        defaultBoostDb = 11.0f,
        defaultCenterHz = 44f,
        defaultSubBassDb = 8.5f,
        defaultPunch = 6.0f,
        forceLimiter = true
    ),
    EXTREME(
        label = "Extremo",
        description = "Máxima excursión sub-grave 25-50 Hz con limitador anti-saturación",
        defaultBoostDb = 16.5f,
        defaultCenterHz = 36f,
        defaultSubBassDb = 14.0f,
        defaultPunch = 9.0f,
        forceLimiter = true
    )
}

enum class AbSlot(val label: String, val badge: String) {
    A("Configuración A", "A"),
    B("Configuración B", "B")
}

@Immutable
data class DspAbSnapshot(
    val slot: AbSlot,
    val name: String,
    val dspSettings: DspSettings,
    val bands10: List<Float>,
    val bands31: List<Float>,
    val savedAtMs: Long = System.currentTimeMillis()
)

enum class OutputKind(val displayLabel: String) {
    SPEAKER("Altavoz"),
    WIRED_HEADSET("Cable / AUX"),
    BLUETOOTH("Bluetooth"),
    USB_AUDIO("Audio USB"),
    OTHER("Otra Salida")
}

@Immutable
data class OutputDeviceStatus(
    val label: String = "Altavoz del Teléfono",
    val kind: OutputKind = OutputKind.SPEAKER
)

enum class AudioSessionTarget(val label: String, val detail: String) {
    EXTERNAL_APP(
        "Sesión Externa Detectada",
        "AudioFX enlazado directamente al ID de sesión de la app de música"
    ),
    GLOBAL_MIX_BEST_EFFORT(
        "Sesión Global del Sistema",
        "Modo compatibilidad: algunas apps o fabricantes restringen efectos en mezcla global"
    )
}

enum class DspEngineStatus(val label: String, val badgeText: String) {
    ACTIVE_EXTERNAL("DSP en Sesión Activa", "ACTIVO"),
    LIMITED_FALLBACK("DSP Compatibilidad / Global", "COMPATIBLE"),
    BYPASSED("DSP en Bypass / Apagado", "BYPASS")
}

@Immutable
data class DspCapabilityReport(
    val audioSessionId: Int = 0,
    val dynamicsProcessingSupported: Boolean = false,
    val dynamicsProcessingActive: Boolean = false,
    val equalizerBandCount: Int = 0,
    val usingFallbackEqualizer: Boolean = false,
    val bassBoostSupported: Boolean = false,
    val bassBoostActive: Boolean = false,
    val virtualizerSupported: Boolean = false,
    val virtualizerActive: Boolean = false,
    val antiDoubleProcessingSafe: Boolean = true,
    val engineStatus: DspEngineStatus = DspEngineStatus.LIMITED_FALLBACK,
    val engineSummary: String = "Esperando sesión de audio..."
)

enum class FaultSeverity {
    INFO,
    WARNING,
    ERROR
}

enum class FaultActionType {
    NONE,
    ENABLE_LIMITER,
    REQUEST_AUDIO_PERMISSION,
    REQUEST_NOTIFICATION_PERMISSION,
    OPEN_DIAGNOSTICS
}

@Immutable
data class SystemFaultAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: FaultSeverity = FaultSeverity.WARNING,
    val timestampMs: Long = System.currentTimeMillis(),
    val actionLabel: String? = null,
    val actionType: FaultActionType = FaultActionType.NONE
)

@Immutable
data class DspSettings(
    val dspMasterEnabled: Boolean = true,
    val inputGainDb: Float = 0.0f,
    val outputGainDb: Float = 0.0f,
    val preampDb: Float = 0.0f,
    val bassGainDb: Float = 1.5f,
    val midGainDb: Float = 0.0f,
    val trebleGainDb: Float = 1.0f,
    val headroomDb: Float = 6.0f,
    val sampleRate: Int = 48000,

    // Frequency Filters & Crossover
    val hpfFrequencyHz: Float = 20f,
    val hpfSlopeDb: Int = 24,
    val hpfEnabled: Boolean = true,
    val hpfQ: Float = 0.707f,

    val lpfFrequencyHz: Float = 19000f,
    val lpfSlopeDb: Int = 24,
    val lpfEnabled: Boolean = false,
    val lpfQ: Float = 0.707f,

    val subsonicFrequencyHz: Float = 22f,
    val subsonicEnabled: Boolean = true,
    val subsonicFilterActive: Boolean = false,

    // Bass Boost & Sub-Bass
    val bassBoostEnabled: Boolean = true,
    val bassBoostDb: Float = 5.0f,
    val bassBoostFreqHz: Float = 46f,

    val subBassEnabled: Boolean = true,
    val subBassBoostDb: Float = 4.5f,
    val subBassFreqHz: Float = 35f,
    val bassPunchLevel: Float = 2.5f,

    val loudnessEnabled: Boolean = false,
    val loudnessGainDb: Float = 3.5f,

    // Stereo Field & Balance
    val stereoWidthPercent: Float = 100f,
    val balancePan: Float = 0.0f,

    // Dynamics
    val compressorEnabled: Boolean = false,
    val compressorThresholdDb: Float = -12f,
    val compressorRatio: Float = 4.0f,
    val compressorAttackMs: Float = 10f,
    val compressorReleaseMs: Float = 100f,

    val limiterEnabled: Boolean = true,
    val limiterCeilingDb: Float = -0.5f,
    val clippingThresholdPercent: Float = 92f,

    val exciterEnabled: Boolean = false,
    val exciterLevel: Float = 3.0f,

    val presenceEnabled: Boolean = false,
    val presenceLevel: Float = 2.0f,

    val clarityEnabled: Boolean = false,
    val clarityLevel: Float = 2.5f,

    val hiResQualityEnabled: Boolean = false,
    val tubeWarmthLevel: Float = 0.0f,

    val masterGainDb: Float = 0f,
    val activePresetName: String = "Estudio Equilibrado"
)

@Immutable
data class RtaBand(
    val label: String,
    val freqHz: Int,
    val levelDb: Float,
    val peakDb: Float
)

@Immutable
data class OscilloscopeState(
    val isRunning: Boolean = true,
    val isFrozen: Boolean = false,
    val timebaseMs: Float = 2.0f,
    val triggerLevel: Float = 0.0f,
    val triggerAuto: Boolean = true,
    val isClippingDetected: Boolean = false,
    val peakVoltageEstimate: Float = 0.0f
)

enum class SplWeighting(val label: String, val suffix: String) {
    A_WEIGHTING("Ponderación A (dBA)", "dBA"),
    C_WEIGHTING("Ponderación C (dBC)", "dBC"),
    Z_WEIGHTING("Ponderación Z (dBZ - Plana)", "dBZ")
}

enum class SplSpeed(val label: String) {
    FAST("Rápido (125 ms)"),
    SLOW("Lento (1000 ms)")
}

@Immutable
data class DevicePowerTelemetry(
    val batteryPercent: Int? = null,
    val batteryVoltageV: Float? = null,
    val batteryTempC: Float? = null,
    val batteryCurrentMa: Float? = null,
    val isCharging: Boolean = false,
    val hasBatterySensor: Boolean = false,
    val hasTempSensor: Boolean = false,
    val hasCurrentSensor: Boolean = false
)

@Immutable
data class CustomSoundProfile(
    val id: String,
    val name: String,
    val description: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val dspSettings: DspSettings,
    val eqBands10: List<Float> = List(10) { 0f },
    val eqBands15: List<Float> = List(15) { 0f },
    val eqBands31: List<Float> = List(31) { 0f }
)

@Immutable
data class TutorialTopic(
    val id: Int,
    val title: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val proTip: String
)

object TutorialCatalog {
    val topics: List<TutorialTopic> = listOf(
        TutorialTopic(
            id = 1,
            title = "1. Inicio y detección de sesión de audio",
            category = "Inicio rápido",
            summary = "Supervisa el estado del DSP, salida conectada y sesiones activas del teléfono desde un solo panel.",
            steps = listOf(
                "Abre tu app de música favorita (Bluetooth, AUX, USB o altavoz) e inicia reproducción.",
                "En Car Audio DSP Pro, el tablero Inicio muestra el estado real del motor AudioFX y la salida conectada.",
                "Usa los accesos rápidos para cambiar BassMode o presets en segundos."
            ),
            proTip = "El limitador de seguridad (-0.5 dB) protege tus bocinas y auriculares contra saturación digital."
        ),
        TutorialTopic(
            id = 2,
            title = "2. Reproductor y controles multimedia del sistema",
            category = "Reproductor",
            summary = "Envía comandos estándar de reproducción al reproductor activo del teléfono sin librerías duplicadas.",
            steps = listOf(
                "Ve a la pestaña Reproductor para controlar Reproducir/Pausar, Anterior y Siguiente.",
                "Ajusta el volumen multimedia del sistema (STREAM_MUSIC) directamente desde el control deslizante.",
                "Si no hay música sonando, pulsa 'Abrir app de música del teléfono' para lanzar tu reproductor instalado."
            ),
            proTip = "Por políticas de privacidad y sistema Android, el título/carátula externa solo se muestra si la sesión la expone sin permisos invasivos."
        ),
        TutorialTopic(
            id = 3,
            title = "3. Ecualizador 31B, 10B y Paramétrico",
            category = "Procesador DSP",
            summary = "Calibra curvas quirúrgicas de 1/3 de octava, 10 bandas rápidas o filtros paramétricos.",
            steps = listOf(
                "Entra en Procesador DSP > sub-pestaña Ecualizador.",
                "Elige 31 Bandas ISO (DynamicsProcessing API 28+), 10 Bandas ISO o Paramétrico 5B.",
                "Pulsa 'Plano 0 dB' cuando necesites regresar a respuesta neutra."
            ),
            proTip = "Cuando DynamicsProcessing 31B está activo, las etapas heredadas se apagan para evitar doble procesamiento."
        ),
        TutorialTopic(
            id = 4,
            title = "4. Graves, Sub-Bass, Crossover y Filtros",
            category = "Graves y Dinámica",
            summary = "Controla pegada de graves, sub-frecuencias, filtros HPF/LPF, balance L/R y compresor multibanda.",
            steps = listOf(
                "En Procesador DSP > Graves y Sub selecciona Normal, Potente o Extremo según tu sistema.",
                "Ajusta frecuencia de Bass Boost (30-80 Hz), Sub-Bass y Filtro Subsónico de protección.",
                "En Dinámica y Filtros configura HPF/LPF, Balance, Anchura Estéreo 3D y Limitador."
            ),
            proTip = "El modo Potente y Extremo activan el limitador anti-clipping de forma automática."
        ),
        TutorialTopic(
            id = 5,
            title = "5. Comparación rápida A / B y Presets",
            category = "Presets y Perfiles",
            summary = "Alterna en vivo entre dos calibraciones (A y B) y guarda perfiles propios en el teléfono.",
            steps = listOf(
                "Guarda tu primer ajuste pulsando 'Fijar A' en el comparador A/B.",
                "Prueba otro preset o ajusta bandas y pulsa 'Fijar B', luego alterna con 'A ↔ B'.",
                "Guarda perfiles completos locales en Procesador DSP > Presets y Perfiles."
            ),
            proTip = "Puedes exportar e importar todos tus perfiles en un archivo JSON desde Ajustes."
        ),
        TutorialTopic(
            id = 6,
            title = "6. Visualizador 3D, RTA 31B y Medidores dB",
            category = "Visualizador",
            summary = "Observa cabina 3D reactiva, analizador de espectro, osciloscopio y telemetría de batería.",
            steps = listOf(
                "Abre Visualizador para alternar entre Cabina 3D y Subwoofers 3D.",
                "Concede permiso RECORD_AUDIO si deseas activar el Micrófono RTA dentro del vehículo.",
                "Revisa el contador de Clipping y activa Modo Ligero para ahorrar batería."
            ),
            proTip = "El medidor SPL indica dB relativos no calibrados debido al AGC interno de los micrófonos MEMS móviles."
        ),
        TutorialTopic(
            id = 7,
            title = "7. Perfiles por salida y respaldo JSON",
            category = "Ajustes",
            summary = "Aplica perfiles distintos automáticamente para Bluetooth, Cable/AUX, USB o Altavoz y respalda tus ajustes.",
            steps = listOf(
                "Conecta Bluetooth o auriculares y guarda tu perfil en Ajustes > Perfil automático por salida.",
                "Exporta un respaldo JSON completo en tus archivos o impórtalo tras cambiar de teléfono.",
                "Comprueba nuevas versiones directamente desde GitHub Releases en la sección Acerca de."
            ),
            proTip = "También puedes añadir los 2 widgets de Música y DSP a la pantalla de inicio de Android."
        )
    )
}
