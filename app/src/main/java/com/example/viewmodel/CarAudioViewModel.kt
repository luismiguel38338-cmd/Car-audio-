package com.example.viewmodel

import android.Manifest
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.BatteryManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CarAudioEngine
import com.example.data.DspBackupRepository
import com.example.data.GitHubReleaseUpdateChecker
import com.example.data.LocalPreferencesStore
import com.example.model.AbSlot
import com.example.model.AppSection
import com.example.model.AppUpdateCheckState
import com.example.model.AudioSessionTarget
import com.example.model.BassMode
import com.example.model.CarAudioThemeType
import com.example.model.CustomSoundProfile
import com.example.model.DevicePowerTelemetry
import com.example.model.DspAbSnapshot
import com.example.model.DspCapabilityReport
import com.example.model.DspSettings
import com.example.model.EqPresetCatalog
import com.example.model.EqPresetItem
import com.example.model.EqualizerSettings
import com.example.model.ExternalSessionState
import com.example.model.FaultActionType
import com.example.model.FaultSeverity
import com.example.model.OutputDeviceStatus
import com.example.model.OutputKind
import com.example.model.ParametricFilterType
import com.example.model.RtaBand
import com.example.model.SplWeighting
import com.example.model.SystemFaultAlert
import com.example.notification.CarAudioNotificationHelper
import com.example.widget.WidgetUpdateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class CarAudioViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val localStore = LocalPreferencesStore(context)
    private val audioEngine = CarAudioEngine.getInstance(context)

    private val systemLowRam: Boolean = try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.isLowRamDevice == true
    } catch (_: Throwable) {
        false
    }

    val isLowRamDevice: Boolean = systemLowRam

    // Welcome MP4 video screen: plays once per cold launch
    private val _showSplashScreen = MutableStateFlow(true)
    val showSplashScreen: StateFlow<Boolean> = _showSplashScreen.asStateFlow()

    // Unified Black & Purple Studio Theme
    private val _currentTheme = MutableStateFlow(localStore.loadTheme())
    val currentTheme: StateFlow<CarAudioThemeType> = _currentTheme.asStateFlow()

    // 5-Section Navigation
    private val _selectedSection = MutableStateFlow(AppSection.HOME)
    val selectedSection: StateFlow<AppSection> = _selectedSection.asStateFlow()

    // System Audio Session & Playback Transport State
    private val _externalSessionState = MutableStateFlow(audioEngine.externalSessionState)
    val externalSessionState: StateFlow<ExternalSessionState> = _externalSessionState.asStateFlow()

    private val _sessionArtwork = MutableStateFlow(audioEngine.sessionArtworkBitmap)
    val sessionArtwork: StateFlow<Bitmap?> = _sessionArtwork.asStateFlow()

    private val _sourceAppIcon = MutableStateFlow(audioEngine.sourceAppIconBitmap)
    val sourceAppIcon: StateFlow<Bitmap?> = _sourceAppIcon.asStateFlow()

    private val _isAnyAudioPlaying = MutableStateFlow(audioEngine.isPlaying)
    val isAnyAudioPlaying: StateFlow<Boolean> = _isAnyAudioPlaying.asStateFlow()

    private val _volumeLevel = MutableStateFlow(audioEngine.getSystemMusicVolumeFraction())
    val volumeLevel: StateFlow<Float> = _volumeLevel.asStateFlow()

    // DSP, BassMode & Equalizer State
    private val _dspSettings = MutableStateFlow(localStore.loadDspSettings())
    val dspSettings: StateFlow<DspSettings> = _dspSettings.asStateFlow()

    private val _bassMode = MutableStateFlow(localStore.loadBassMode())
    val bassMode: StateFlow<BassMode> = _bassMode.asStateFlow()

    private val _equalizerSettings = MutableStateFlow(localStore.loadEqualizerSettings())
    val equalizerSettings: StateFlow<EqualizerSettings> = _equalizerSettings.asStateFlow()

    private val _eqPresets = MutableStateFlow(localStore.loadPresetsCatalog())
    val eqPresets: StateFlow<List<EqPresetItem>> = _eqPresets.asStateFlow()

    private val _customSoundProfiles = MutableStateFlow(localStore.loadCustomSoundProfiles())
    val customSoundProfiles: StateFlow<List<CustomSoundProfile>> = _customSoundProfiles.asStateFlow()

    // Live A/B Snapshots
    private val _abSlotA = MutableStateFlow(localStore.loadAbSnapshot(AbSlot.A))
    val abSlotA: StateFlow<DspAbSnapshot?> = _abSlotA.asStateFlow()

    private val _abSlotB = MutableStateFlow(localStore.loadAbSnapshot(AbSlot.B))
    val abSlotB: StateFlow<DspAbSnapshot?> = _abSlotB.asStateFlow()

    private val _activeAbSlot = MutableStateFlow(localStore.loadActiveAbSlot())
    val activeAbSlot: StateFlow<AbSlot?> = _activeAbSlot.asStateFlow()

    // Output Device, AudioFX Capabilities & Real-Time Meters
    private val _outputDeviceStatus = MutableStateFlow(audioEngine.outputDeviceStatus)
    val outputDeviceStatus: StateFlow<OutputDeviceStatus> = _outputDeviceStatus.asStateFlow()

    private val _sessionTarget = MutableStateFlow(audioEngine.sessionTarget)
    val sessionTarget: StateFlow<AudioSessionTarget> = _sessionTarget.asStateFlow()

    private val _fxEngineStatus = MutableStateFlow(audioEngine.fxEngineStatus)
    val fxEngineStatus: StateFlow<String> = _fxEngineStatus.asStateFlow()

    private val _capabilityReport = MutableStateFlow(audioEngine.capabilityReport)
    val capabilityReport: StateFlow<DspCapabilityReport> = _capabilityReport.asStateFlow()

    private val _leftVu = MutableStateFlow(0f)
    val leftVu: StateFlow<Float> = _leftVu.asStateFlow()

    private val _rightVu = MutableStateFlow(0f)
    val rightVu: StateFlow<Float> = _rightVu.asStateFlow()

    private val _bassEnergy = MutableStateFlow(0f)
    val bassEnergy: StateFlow<Float> = _bassEnergy.asStateFlow()

    private val _midEnergy = MutableStateFlow(0f)
    val midEnergy: StateFlow<Float> = _midEnergy.asStateFlow()

    private val _trebleEnergy = MutableStateFlow(0f)
    val trebleEnergy: StateFlow<Float> = _trebleEnergy.asStateFlow()

    private val _splDb = MutableStateFlow(0f)
    val splDb: StateFlow<Float> = _splDb.asStateFlow()

    private val _rmsDb = MutableStateFlow(-60f)
    val rmsDb: StateFlow<Float> = _rmsDb.asStateFlow()

    private val _rtaBands = MutableStateFlow(CarAudioEngine.createInitialRtaBands())
    val rtaBands: StateFlow<List<RtaBand>> = _rtaBands.asStateFlow()

    private val _oscilloscopeWave = MutableStateFlow(FloatArray(128))
    val oscilloscopeWave: StateFlow<FloatArray> = _oscilloscopeWave.asStateFlow()

    private val _isClippingDetected = MutableStateFlow(false)
    val isClippingDetected: StateFlow<Boolean> = _isClippingDetected.asStateFlow()

    private val _clipEventsCount = MutableStateFlow(0)
    val clipEventsCount: StateFlow<Int> = _clipEventsCount.asStateFlow()

    private val _isMicRta = MutableStateFlow(false)
    val isMicRta: StateFlow<Boolean> = _isMicRta.asStateFlow()

    private val _devicePowerTelemetry = MutableStateFlow(readDevicePowerTelemetry())
    val devicePowerTelemetry: StateFlow<DevicePowerTelemetry> = _devicePowerTelemetry.asStateFlow()

    // Permissions, Preferences, Alerts, Backup & Update Checker
    private val _hasNotificationPermission = MutableStateFlow(
        CarAudioNotificationHelper.hasNotificationPermission(context)
    )
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _hasRecordAudioPermission = MutableStateFlow(checkRecordAudioPermission())
    val hasRecordAudioPermission: StateFlow<Boolean> = _hasRecordAudioPermission.asStateFlow()

    private val _faultAlerts = MutableStateFlow<List<SystemFaultAlert>>(emptyList())
    val faultAlerts: StateFlow<List<SystemFaultAlert>> = _faultAlerts.asStateFlow()

    private val _latestBannerAlert = MutableStateFlow<SystemFaultAlert?>(null)
    val latestBannerAlert: StateFlow<SystemFaultAlert?> = _latestBannerAlert.asStateFlow()

    private val _liteVisualsEnabled = MutableStateFlow(localStore.getLiteVisualsEnabled(systemLowRam))
    val liteVisualsEnabled: StateFlow<Boolean> = _liteVisualsEnabled.asStateFlow()

    private val _keepScreenOn = MutableStateFlow(localStore.keepScreenOn)
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    private val _autoProfileByOutput = MutableStateFlow(localStore.autoProfileByOutput)
    val autoProfileByOutput: StateFlow<Boolean> = _autoProfileByOutput.asStateFlow()

    private val _savedOutputProfileKinds = MutableStateFlow(localStore.loadSavedOutputProfileKinds())
    val savedOutputProfileKinds: StateFlow<Set<OutputKind>> = _savedOutputProfileKinds.asStateFlow()

    private val _splWeighting = MutableStateFlow(localStore.loadSplWeighting())
    val splWeighting: StateFlow<SplWeighting> = _splWeighting.asStateFlow()

    private val _updateCheckState = MutableStateFlow(AppUpdateCheckState())
    val updateCheckState: StateFlow<AppUpdateCheckState> = _updateCheckState.asStateFlow()

    private val _backupStatusMessage = MutableStateFlow<String?>(null)
    val backupStatusMessage: StateFlow<String?> = _backupStatusMessage.asStateFlow()

    private var debouncedDspSaveJob: Job? = null
    private var lastDspPersistUptimeMs: Long = 0L
    private var dspPersistBurstCount: Int = 0

    @Volatile private var uiActive = true
    private var lastClipAlertTime = 0L
    private var lastPowerTelemetryFetchMs = 0L

    init {
        audioEngine.onSettingsChangedListener = { updatedDsp, updatedEq ->
            _dspSettings.value = updatedDsp
            _equalizerSettings.value = updatedEq
            localStore.saveDspSettings(updatedDsp)
            localStore.saveEqualizerSettings(updatedEq)
            WidgetUpdateHelper.notifyWidgetsUpdated(context)
        }

        audioEngine.onPlaybackStateChangedListener = {
            val playing = audioEngine.isPlaying
            _isAnyAudioPlaying.value = playing
            _externalSessionState.value = audioEngine.externalSessionState
            _sessionArtwork.value = audioEngine.sessionArtworkBitmap
            _sourceAppIcon.value = audioEngine.sourceAppIconBitmap
            _sessionTarget.value = audioEngine.sessionTarget
            _fxEngineStatus.value = audioEngine.fxEngineStatus
            _capabilityReport.value = audioEngine.capabilityReport
            WidgetUpdateHelper.notifyWidgetsUpdated(context)
        }

        audioEngine.onVolumeChangedListener = { vol ->
            _volumeLevel.value = vol
        }

        audioEngine.setSplWeightingMode(_splWeighting.value)

        audioEngine.onOutputDeviceChangedListener = { device ->
            val prevKind = _outputDeviceStatus.value.kind
            _outputDeviceStatus.value = device
            if (_autoProfileByOutput.value && prevKind != device.kind) {
                localStore.loadOutputKindProfile(device.kind)?.let { (savedDsp, savedEq) ->
                    val (safeDsp, _) = enforceAntiClippingLimits(savedDsp, savedEq, _bassMode.value)
                    _dspSettings.value = safeDsp
                    _equalizerSettings.value = savedEq
                    audioEngine.applyDspSettings(safeDsp, savedEq)
                    localStore.saveDspSettings(safeDsp)
                    localStore.saveEqualizerSettings(savedEq)
                    _capabilityReport.value = audioEngine.capabilityReport
                    WidgetUpdateHelper.notifyWidgetsUpdated(context)
                }
            }
        }

        audioEngine.onAudioFaultListener = { title, detail, severity ->
            reportSystemFault(
                title = title,
                message = detail,
                severity = severity,
                actionLabel = if (severity == FaultSeverity.ERROR) "Diagnóstico" else null,
                actionType = if (severity == FaultSeverity.ERROR) FaultActionType.OPEN_DIAGNOSTICS else FaultActionType.NONE,
                sendSystemNotification = severity != FaultSeverity.INFO
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                CarAudioNotificationHelper.initNotificationChannels(context)
                if (audioEngine.activeAudioSessionId < 0) {
                    audioEngine.attachToGlobalSystemSession(_dspSettings.value, _equalizerSettings.value)
                } else {
                    audioEngine.applyDspSettings(_dspSettings.value, _equalizerSettings.value)
                }
                audioEngine.refreshActivePlaybackSession()
                _externalSessionState.value = audioEngine.externalSessionState
                _sessionArtwork.value = audioEngine.sessionArtworkBitmap
                _sourceAppIcon.value = audioEngine.sourceAppIconBitmap
                _isAnyAudioPlaying.value = audioEngine.isPlaying
                _sessionTarget.value = audioEngine.sessionTarget
                _fxEngineStatus.value = audioEngine.fxEngineStatus
                _capabilityReport.value = audioEngine.capabilityReport
                WidgetUpdateHelper.notifyWidgetsUpdated(context)
            } catch (t: Throwable) {
                reportSystemFault(
                    title = "Fallo al Iniciar Motor AudioFX",
                    message = t.localizedMessage ?: "No se pudo inicializar el procesador de audio.",
                    severity = FaultSeverity.WARNING,
                    actionLabel = "Diagnóstico",
                    actionType = FaultActionType.OPEN_DIAGNOSTICS
                )
            }
        }

        startTelemetryLoop()
    }

    // =====================================================================
    // UI Visibility & Telemetry Loop
    // =====================================================================
    private fun needsLiveVisualizer(section: AppSection = _selectedSection.value): Boolean {
        return section == AppSection.HOME ||
            section == AppSection.PLAYER ||
            section == AppSection.DSP ||
            section == AppSection.VISUALIZER ||
            _isMicRta.value
    }

    fun setUiActive(active: Boolean) {
        uiActive = active
        audioEngine.setVisualizerActive(active && needsLiveVisualizer())
        if (active) {
            _hasRecordAudioPermission.value = checkRecordAudioPermission()
            _hasNotificationPermission.value = CarAudioNotificationHelper.hasNotificationPermission(context)
            audioEngine.refreshOutputDeviceStatus()
            audioEngine.refreshActivePlaybackSession()
            _externalSessionState.value = audioEngine.externalSessionState
            _sessionArtwork.value = audioEngine.sessionArtworkBitmap
            _sourceAppIcon.value = audioEngine.sourceAppIconBitmap
            _isAnyAudioPlaying.value = audioEngine.isPlaying
            _volumeLevel.value = audioEngine.getSystemMusicVolumeFraction()
            refreshDevicePowerTelemetry()
        }
    }

    private fun checkRecordAudioPermission(): Boolean {
        return try {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun onRecordAudioPermissionResult(granted: Boolean) {
        val hasPerm = granted || checkRecordAudioPermission()
        _hasRecordAudioPermission.value = hasPerm
        if (!hasPerm) {
            reportSystemFault(
                title = "Permiso de Micrófono / Visualizador",
                message = "Sin permiso de audio el analizador RTA en vivo permanecerá limitado.",
                severity = FaultSeverity.INFO,
                actionLabel = "Conceder",
                actionType = FaultActionType.REQUEST_AUDIO_PERMISSION,
                sendSystemNotification = false
            )
        } else {
            audioEngine.ensureVisualizerAttached()
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        val hasPerm = granted || CarAudioNotificationHelper.hasNotificationPermission(context)
        _hasNotificationPermission.value = hasPerm
        if (!hasPerm) {
            reportSystemFault(
                title = "Notificaciones Desactivadas",
                message = "Activa las notificaciones para recibir alertas de protección contra clipping.",
                severity = FaultSeverity.WARNING,
                actionLabel = "Activar",
                actionType = FaultActionType.REQUEST_NOTIFICATION_PERMISSION,
                sendSystemNotification = false
            )
        }
    }

    fun reportSystemFault(
        title: String,
        message: String,
        severity: FaultSeverity = FaultSeverity.WARNING,
        actionLabel: String? = null,
        actionType: FaultActionType = FaultActionType.NONE,
        sendSystemNotification: Boolean = true
    ) {
        val alert = SystemFaultAlert(
            id = "${System.currentTimeMillis()}_${title.hashCode()}",
            title = title,
            message = message,
            severity = severity,
            timestampMs = System.currentTimeMillis(),
            actionLabel = actionLabel,
            actionType = actionType
        )
        _faultAlerts.value = (listOf(alert) + _faultAlerts.value).take(25)
        _latestBannerAlert.value = alert
        if (sendSystemNotification) {
            CarAudioNotificationHelper.showSystemFaultNotification(
                context = context,
                title = title,
                message = message,
                faultCode = title.hashCode()
            )
        }
    }

    fun dismissBannerAlert() {
        _latestBannerAlert.value = null
    }

    fun clearFaultHistory() {
        _faultAlerts.value = emptyList()
        _latestBannerAlert.value = null
    }

    fun refreshSystemHealth() {
        _hasRecordAudioPermission.value = checkRecordAudioPermission()
        _hasNotificationPermission.value = CarAudioNotificationHelper.hasNotificationPermission(context)
        audioEngine.refreshOutputDeviceStatus()
        audioEngine.refreshActivePlaybackSession()
        _externalSessionState.value = audioEngine.externalSessionState
        _isAnyAudioPlaying.value = audioEngine.isPlaying
        _fxEngineStatus.value = audioEngine.fxEngineStatus
        _capabilityReport.value = audioEngine.capabilityReport
        refreshDevicePowerTelemetry()
    }

    // =====================================================================
    // System Playback Session Controls (Official Android AudioManager APIs)
    // =====================================================================
    fun toggleSystemPlayPause() {
        audioEngine.dispatchMediaPlayPause()
    }

    fun nextSystemTrack() {
        audioEngine.dispatchMediaNext()
    }

    fun previousSystemTrack() {
        audioEngine.dispatchMediaPrevious()
    }

    fun refreshSystemSession() {
        audioEngine.refreshActivePlaybackSession()
        _externalSessionState.value = audioEngine.externalSessionState
        _sessionArtwork.value = audioEngine.sessionArtworkBitmap
        _sourceAppIcon.value = audioEngine.sourceAppIconBitmap
        _isAnyAudioPlaying.value = audioEngine.isPlaying
        _sessionTarget.value = audioEngine.sessionTarget
        _capabilityReport.value = audioEngine.capabilityReport
        _volumeLevel.value = audioEngine.getSystemMusicVolumeFraction()
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _volumeLevel.value = clamped
        audioEngine.setSystemMusicVolumeFraction(clamped)
    }

    fun launchDeviceMusicApp(): Boolean {
        return try {
            val musicIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MUSIC)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(musicIntent)
            true
        } catch (_: Throwable) {
            try {
                val chooser = Intent.createChooser(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC),
                    "Abrir reproductor de música"
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (isActive) {
                val enginePlaying = audioEngine.isPlaying
                val activeAudio = enginePlaying || audioEngine.isMicRtaActive

                if (!uiActive && !activeAudio) {
                    delay(650)
                    continue
                }

                if (_isAnyAudioPlaying.value != enginePlaying) {
                    _isAnyAudioPlaying.value = enginePlaying
                }
                val extState = audioEngine.externalSessionState
                if (_externalSessionState.value != extState) {
                    _externalSessionState.value = extState
                }
                val art = audioEngine.sessionArtworkBitmap
                if (_sessionArtwork.value !== art) {
                    _sessionArtwork.value = art
                }
                val appIcon = audioEngine.sourceAppIconBitmap
                if (_sourceAppIcon.value !== appIcon) {
                    _sourceAppIcon.value = appIcon
                }
                val sess = audioEngine.sessionTarget
                if (_sessionTarget.value != sess) _sessionTarget.value = sess
                val cap = audioEngine.capabilityReport
                if (_capabilityReport.value != cap) _capabilityReport.value = cap

                val sec = _selectedSection.value
                val visualMeterScreen = sec == AppSection.HOME ||
                    sec == AppSection.PLAYER ||
                    sec == AppSection.DSP ||
                    sec == AppSection.VISUALIZER ||
                    _isMicRta.value

                if (uiActive && activeAudio && visualMeterScreen) {
                    val l = audioEngine.leftVuLevel
                    val r = audioEngine.rightVuLevel
                    if (abs(_leftVu.value - l) > 0.02f) _leftVu.value = l
                    if (abs(_rightVu.value - r) > 0.02f) _rightVu.value = r

                    val b = audioEngine.bassEnergy
                    val m = audioEngine.midEnergy
                    val t = audioEngine.trebleEnergy
                    if (abs(_bassEnergy.value - b) > 0.02f) _bassEnergy.value = b
                    if (abs(_midEnergy.value - m) > 0.02f) _midEnergy.value = m
                    if (abs(_trebleEnergy.value - t) > 0.02f) _trebleEnergy.value = t

                    val spl = audioEngine.currentSplDb
                    if (abs(_splDb.value - spl) > 0.3f) _splDb.value = spl

                    val rms = audioEngine.rmsLevelDb
                    if (abs(_rmsDb.value - rms) > 0.35f) _rmsDb.value = rms

                    if (sec == AppSection.VISUALIZER || _isMicRta.value) {
                        _rtaBands.value = audioEngine.getRtaSnapshot()
                        _oscilloscopeWave.value = audioEngine.rawOscilloscopePcm.copyOf()
                    }
                } else if (_leftVu.value != 0f || _rightVu.value != 0f || _bassEnergy.value != 0f || _midEnergy.value != 0f || _trebleEnergy.value != 0f) {
                    _leftVu.value = 0f
                    _rightVu.value = 0f
                    _bassEnergy.value = 0f
                    _midEnergy.value = 0f
                    _trebleEnergy.value = 0f
                    _rmsDb.value = -60f
                }

                val nowUptimeMs = SystemClock.elapsedRealtime()
                if (uiActive && (sec == AppSection.SETTINGS || sec == AppSection.VISUALIZER) &&
                    nowUptimeMs - lastPowerTelemetryFetchMs >= 8000L
                ) {
                    lastPowerTelemetryFetchMs = nowUptimeMs
                    refreshDevicePowerTelemetry()
                }

                val dsp = _dspSettings.value
                val totalGain = dsp.masterGainDb + dsp.preampDb + dsp.bassBoostDb
                val clipCondition = audioEngine.isClippingDetected ||
                    (enginePlaying && !dsp.limiterEnabled && totalGain > 22f && _leftVu.value > 0.9f)
                if (_isClippingDetected.value != clipCondition) {
                    _isClippingDetected.value = clipCondition
                }
                if (_clipEventsCount.value != audioEngine.clipEventsCount) {
                    _clipEventsCount.value = audioEngine.clipEventsCount
                }
                if (clipCondition) {
                    val now = System.currentTimeMillis()
                    if (now - lastClipAlertTime > 12000L) {
                        lastClipAlertTime = now
                        val totalClips = audioEngine.clipEventsCount
                        CarAudioNotificationHelper.showClippingAlertNotification(context, totalClips)
                        reportSystemFault(
                            title = "Alerta de Clipping / Distorsión",
                            message = "La señal alcanzó el umbral de saturación ($totalClips picos). Baja el Preamplificador o activa el Limitador.",
                            severity = FaultSeverity.WARNING,
                            actionLabel = if (!dsp.limiterEnabled) "Activar Limitador" else null,
                            actionType = if (!dsp.limiterEnabled) FaultActionType.ENABLE_LIMITER else FaultActionType.NONE,
                            sendSystemNotification = false
                        )
                    }
                }

                val intervalMs = when {
                    !uiActive -> 650L
                    !activeAudio -> 450L
                    !visualMeterScreen -> 250L
                    _liteVisualsEnabled.value -> 110L
                    else -> 70L
                }
                delay(intervalMs)
            }
        }
    }

    private fun readDevicePowerTelemetry(): DevicePowerTelemetry {
        return try {
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val rawCurrentUa = bm?.let { manager ->
                val nowUa = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                if (nowUa != Int.MIN_VALUE && nowUa != 0) nowUa
                else manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)
            } ?: Int.MIN_VALUE
            val hasCurrent = rawCurrentUa != Int.MIN_VALUE && rawCurrentUa != 0
            val currentMa = if (hasCurrent) rawCurrentUa / 1000f else null

            if (batteryIntent == null) {
                DevicePowerTelemetry(batteryCurrentMa = currentMa, hasCurrentSensor = hasCurrent)
            } else {
                val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else null

                val voltageMv = batteryIntent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
                val voltageV = if (voltageMv > 0) voltageMv / 1000f else null

                val tempTenths = batteryIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
                val hasTemp = tempTenths > -200 && tempTenths < 1200 && tempTenths != Int.MIN_VALUE
                val tempC = if (hasTemp) tempTenths / 10f else null

                val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

                DevicePowerTelemetry(
                    batteryPercent = percent,
                    batteryVoltageV = voltageV,
                    batteryTempC = tempC,
                    batteryCurrentMa = currentMa,
                    isCharging = charging,
                    hasBatterySensor = percent != null || voltageV != null,
                    hasTempSensor = hasTemp,
                    hasCurrentSensor = hasCurrent
                )
            }
        } catch (_: Throwable) {
            DevicePowerTelemetry()
        }
    }

    fun refreshDevicePowerTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            _devicePowerTelemetry.value = readDevicePowerTelemetry()
        }
    }

    // =====================================================================
    // Navigation, Intro Video & Preferences
    // =====================================================================
    fun dismissSplashScreen() {
        _showSplashScreen.value = false
    }

    fun openSplashScreen() {
        _showSplashScreen.value = true
    }

    fun selectSection(section: AppSection) {
        _selectedSection.value = section
        audioEngine.setVisualizerActive(uiActive && needsLiveVisualizer(section))
    }

    fun setKeepScreenOn(enabled: Boolean) {
        _keepScreenOn.value = enabled
        localStore.keepScreenOn = enabled
    }

    fun setAutoProfileByOutput(enabled: Boolean) {
        _autoProfileByOutput.value = enabled
        localStore.autoProfileByOutput = enabled
    }

    fun saveProfileForCurrentOutput(kind: OutputKind = _outputDeviceStatus.value.kind) {
        val (safeDsp, _) = enforceAntiClippingLimits(_dspSettings.value, _equalizerSettings.value, _bassMode.value)
        localStore.saveOutputKindProfile(kind, safeDsp, _equalizerSettings.value)
        _savedOutputProfileKinds.value = localStore.loadSavedOutputProfileKinds()
    }

    fun clearProfileForOutput(kind: OutputKind) {
        localStore.clearOutputKindProfile(kind)
        _savedOutputProfileKinds.value = localStore.loadSavedOutputProfileKinds()
    }

    fun setSplWeighting(weighting: SplWeighting) {
        _splWeighting.value = weighting
        localStore.saveSplWeighting(weighting)
        audioEngine.setSplWeightingMode(weighting)
    }

    fun setLiteVisualsEnabled(enabled: Boolean) {
        _liteVisualsEnabled.value = enabled
        localStore.setLiteVisualsEnabled(enabled)
    }

    // =====================================================================
    // JSON Backup Export/Import & GitHub Releases Update Checker
    // =====================================================================
    fun exportBackupJsonString(): String {
        val json = DspBackupRepository.exportBackupJson(
            localStore = localStore,
            appVersion = "6.5.0",
            liteVisualsDefault = systemLowRam
        )
        _backupStatusMessage.value = "Respaldo JSON generado correctamente (${_customSoundProfiles.value.size} perfiles)."
        return json
    }

    fun importBackupJsonString(rawJson: String) {
        val parsed = DspBackupRepository.parseBackupJson(rawJson)
        parsed.onSuccess { payload ->
            DspBackupRepository.applyBackup(localStore, payload)
            val (safeDsp, _) = enforceAntiClippingLimits(
                payload.dspSettings,
                payload.equalizerSettings,
                payload.bassMode
            )
            _dspSettings.value = safeDsp
            _equalizerSettings.value = payload.equalizerSettings
            _bassMode.value = payload.bassMode
            _customSoundProfiles.value = payload.customProfiles
            _abSlotA.value = payload.abSlotA
            _abSlotB.value = payload.abSlotB
            _activeAbSlot.value = localStore.loadActiveAbSlot()
            _keepScreenOn.value = payload.keepScreenOn
            _liteVisualsEnabled.value = payload.liteVisuals
            _autoProfileByOutput.value = payload.autoProfileByOutput
            _savedOutputProfileKinds.value = localStore.loadSavedOutputProfileKinds()
            _splWeighting.value = payload.splWeighting

            audioEngine.setSplWeightingMode(payload.splWeighting)
            audioEngine.applyDspSettings(safeDsp, payload.equalizerSettings)
            _capabilityReport.value = audioEngine.capabilityReport
            WidgetUpdateHelper.notifyWidgetsUpdated(context)
            _backupStatusMessage.value = "Respaldo restaurado: ${payload.customProfiles.size} perfiles y preset '${payload.equalizerSettings.activePresetName}'."
        }.onFailure { err ->
            _backupStatusMessage.value = err.localizedMessage ?: "No se pudo importar el archivo JSON."
        }
    }

    fun clearBackupStatus() {
        _backupStatusMessage.value = null
    }

    fun checkForUpdates() {
        if (_updateCheckState.value.isChecking) return
        _updateCheckState.value = _updateCheckState.value.copy(
            isChecking = true,
            statusMessage = "Consultando GitHub Releases...",
            errorMessage = null
        )
        viewModelScope.launch(Dispatchers.IO) {
            val result = GitHubReleaseUpdateChecker.fetchLatestRelease(currentVersion = "6.5.0")
            _updateCheckState.value = result
        }
    }

    // =====================================================================
    // Audio Processor & Unified DSP Controls
    // =====================================================================
    private fun schedulePersistDspAndEq(immediate: Boolean = false) {
        val now = SystemClock.uptimeMillis()
        if (now - lastDspPersistUptimeMs > 90L) {
            dspPersistBurstCount = 0
        }
        dspPersistBurstCount += 1
        lastDspPersistUptimeMs = now

        if (immediate || dspPersistBurstCount <= 3) {
            debouncedDspSaveJob?.cancel()
            localStore.saveDspSettings(_dspSettings.value)
            localStore.saveEqualizerSettings(_equalizerSettings.value)
            return
        }

        debouncedDspSaveJob?.cancel()
        debouncedDspSaveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(220)
            localStore.saveDspSettings(_dspSettings.value)
            localStore.saveEqualizerSettings(_equalizerSettings.value)
        }
    }

    private fun updateAndCommitDsp(
        updated: DspSettings,
        immediatePersist: Boolean = false,
        notifyLimiterGuard: Boolean = false
    ) {
        val (safeDsp, guardMsg) = enforceAntiClippingLimits(updated, _equalizerSettings.value, _bassMode.value)
        _dspSettings.value = safeDsp
        audioEngine.applyDspSettings(safeDsp, _equalizerSettings.value)
        _capabilityReport.value = audioEngine.capabilityReport
        schedulePersistDspAndEq(immediate = immediatePersist)
        if (immediatePersist) {
            WidgetUpdateHelper.notifyWidgetsUpdated(context)
        }
        if (notifyLimiterGuard && guardMsg != null) {
            reportSystemFault(
                title = "Protección Anti-Clipping Activa",
                message = guardMsg,
                severity = FaultSeverity.INFO,
                sendSystemNotification = false
            )
        }
    }

    private fun updateAndCommitEq(updated: EqualizerSettings, immediatePersist: Boolean = false) {
        _equalizerSettings.value = updated
        val syncedDsp = _dspSettings.value.copy(activePresetName = updated.activePresetName)
        val (safeDsp, _) = enforceAntiClippingLimits(syncedDsp, updated, _bassMode.value)
        _dspSettings.value = safeDsp
        audioEngine.applyDspSettings(safeDsp, updated)
        _capabilityReport.value = audioEngine.capabilityReport
        schedulePersistDspAndEq(immediate = immediatePersist)
        if (immediatePersist) {
            WidgetUpdateHelper.notifyWidgetsUpdated(context)
        }
    }

    fun toggleDspPower(enabled: Boolean) {
        updateAndCommitDsp(_dspSettings.value.copy(dspMasterEnabled = enabled), immediatePersist = true)
    }

    fun toggleDspMaster() {
        toggleDspPower(!_dspSettings.value.dspMasterEnabled)
    }

    fun setMasterGain(gainDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(masterGainDb = gainDb.coerceIn(-18f, 18f)))
    }

    fun setDspPreampGain(gainDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(preampDb = gainDb.coerceIn(-12f, 18f)))
    }

    fun setDspBassGain(gainDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(bassGainDb = gainDb.coerceIn(-18f, 18f)))
    }

    fun setDspMidGain(gainDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(midGainDb = gainDb.coerceIn(-18f, 18f)))
    }

    fun setDspTrebleGain(gainDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(trebleGainDb = gainDb.coerceIn(-18f, 18f)))
    }

    fun setBassBoost(enabled: Boolean, boostDb: Float, freqHz: Float = _dspSettings.value.bassBoostFreqHz) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                bassBoostEnabled = enabled,
                bassBoostDb = boostDb.coerceIn(0f, 24f),
                bassBoostFreqHz = freqHz.coerceIn(30f, 100f)
            )
        )
    }

    fun setBassMode(mode: BassMode) {
        _bassMode.value = mode
        localStore.saveBassMode(mode)
        val current = _dspSettings.value
        val updated = current.copy(
            dspMasterEnabled = true,
            bassBoostEnabled = true,
            bassBoostDb = mode.defaultBoostDb,
            bassBoostFreqHz = mode.defaultCenterHz,
            subBassEnabled = true,
            subBassBoostDb = mode.defaultSubBassDb,
            bassPunchLevel = mode.defaultPunch,
            limiterEnabled = if (mode.forceLimiter) true else current.limiterEnabled,
            limiterCeilingDb = if (mode == BassMode.EXTREME) -0.8f else current.limiterCeilingDb
        )
        updateAndCommitDsp(updated, immediatePersist = true)
    }

    fun setSubBass(enabled: Boolean, boostDb: Float, freqHz: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                subBassEnabled = enabled,
                subBassBoostDb = boostDb.coerceIn(0f, 18f),
                subBassFreqHz = freqHz.coerceIn(20f, 85f)
            )
        )
    }

    fun setSubsonicFilter(enabled: Boolean, freqHz: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                subsonicEnabled = enabled,
                subsonicFilterActive = enabled,
                subsonicFrequencyHz = freqHz.coerceIn(15f, 50f)
            )
        )
    }

    fun setBassPunch(level: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(bassPunchLevel = level.coerceIn(0f, 10f)))
    }

    fun setLoudness(enabled: Boolean, gainDb: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                loudnessEnabled = enabled,
                loudnessGainDb = gainDb.coerceIn(0f, 15f)
            )
        )
    }

    fun setBalancePan(pan: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(balancePan = pan.coerceIn(-1f, 1f)))
    }

    fun setStereoWidth(percent: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(stereoWidthPercent = percent.coerceIn(0f, 200f)))
    }

    fun toggleCompressor(enabled: Boolean) {
        updateAndCommitDsp(_dspSettings.value.copy(compressorEnabled = enabled), immediatePersist = true)
    }

    fun setCompressorParams(thresholdDb: Float, ratio: Float, attackMs: Float, releaseMs: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                compressorThresholdDb = thresholdDb.coerceIn(-48f, 0f),
                compressorRatio = ratio.coerceIn(1f, 20f),
                compressorAttackMs = attackMs.coerceIn(1f, 100f),
                compressorReleaseMs = releaseMs.coerceIn(15f, 1000f)
            )
        )
    }

    fun toggleLimiter(enabled: Boolean) {
        updateAndCommitDsp(
            _dspSettings.value.copy(limiterEnabled = enabled),
            immediatePersist = true,
            notifyLimiterGuard = !enabled
        )
    }

    fun setLimiterCeiling(ceilingDb: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(limiterCeilingDb = ceilingDb.coerceIn(-24f, -0.2f)))
    }

    fun setFilterHpf(enabled: Boolean, freqHz: Float, slopeDb: Int, q: Float = 0.707f) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                hpfEnabled = enabled,
                hpfFrequencyHz = freqHz.coerceIn(15f, 500f),
                hpfSlopeDb = slopeDb,
                hpfQ = q.coerceIn(0.5f, 2.0f)
            )
        )
    }

    fun setFilterLpf(enabled: Boolean, freqHz: Float, slopeDb: Int, q: Float = 0.707f) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                lpfEnabled = enabled,
                lpfFrequencyHz = freqHz.coerceIn(200f, 20000f),
                lpfSlopeDb = slopeDb,
                lpfQ = q.coerceIn(0.5f, 2.0f)
            )
        )
    }

    fun setHiResQuality(enabled: Boolean) {
        updateAndCommitDsp(_dspSettings.value.copy(hiResQualityEnabled = enabled), immediatePersist = true)
    }

    fun setTubeWarmth(level: Float) {
        updateAndCommitDsp(_dspSettings.value.copy(tubeWarmthLevel = level.coerceIn(0f, 10f)))
    }

    fun setPresence(enabled: Boolean, level: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                presenceEnabled = enabled,
                presenceLevel = level.coerceIn(0f, 10f)
            )
        )
    }

    fun setClarity(enabled: Boolean, level: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                clarityEnabled = enabled,
                clarityLevel = level.coerceIn(0f, 10f)
            )
        )
    }

    fun setExciter(enabled: Boolean, level: Float) {
        updateAndCommitDsp(
            _dspSettings.value.copy(
                exciterEnabled = enabled,
                exciterLevel = level.coerceIn(0f, 10f)
            )
        )
    }

    fun resetDspToDefaults() {
        val defaultDsp = DspSettings(activePresetName = "Flat")
        val defaultEq = EqualizerSettings(
            bands10 = List(10) { 0f },
            bands15 = List(15) { 0f },
            bands31 = List(31) { 0f },
            activePresetName = "Flat"
        )
        _bassMode.value = BassMode.NORMAL
        localStore.saveBassMode(BassMode.NORMAL)
        _dspSettings.value = defaultDsp
        _equalizerSettings.value = defaultEq
        audioEngine.applyDspSettings(defaultDsp, defaultEq)
        _capabilityReport.value = audioEngine.capabilityReport
        localStore.saveDspSettings(defaultDsp)
        localStore.saveEqualizerSettings(defaultEq)
        WidgetUpdateHelper.notifyWidgetsUpdated(context)
    }

    // =====================================================================
    // Equalizer 10-Band, 31-Band & Parametric Controls
    // =====================================================================
    fun toggleEqualizerPower(enabled: Boolean) {
        updateAndCommitEq(_equalizerSettings.value.copy(isEnabled = enabled), immediatePersist = true)
    }

    fun updateEqualizerMasterGain(gainDb: Float) {
        updateAndCommitEq(_equalizerSettings.value.copy(masterGainDb = gainDb.coerceIn(-12f, 12f)))
    }

    fun updateEqualizerBand10(index: Int, gainDb: Float) {
        val current10 = _equalizerSettings.value.bands10.toMutableList()
        if (index !in current10.indices) return
        val clamped = gainDb.coerceIn(-15f, 15f)
        current10[index] = clamped

        val expanded31 = expand10To31(current10)
        val expanded15 = b10To15(current10)

        updateAndCommitEq(
            _equalizerSettings.value.copy(
                isEnabled = true,
                bands10 = current10,
                bands15 = expanded15,
                bands31 = expanded31,
                activePresetName = "Personalizado 10B"
            )
        )
    }

    fun updateEqualizerBand31(index: Int, gainDb: Float) {
        val current31 = _equalizerSettings.value.bands31.toMutableList()
        if (index !in current31.indices) return
        val clamped = gainDb.coerceIn(-15f, 15f)
        current31[index] = clamped

        val current10 = EqualizerSettings.bands10From31(current31)
        val current15 = _equalizerSettings.value.bands15.toMutableList()
        val idx15 = (index / 2).coerceIn(0, current15.lastIndex)
        current15[idx15] = clamped

        updateAndCommitEq(
            _equalizerSettings.value.copy(
                isEnabled = true,
                bands10 = current10,
                bands31 = current31,
                bands15 = current15,
                activePresetName = "Personalizado 31B"
            )
        )
    }

    fun updateEqualizerBand(index: Int, gainDb: Float) {
        val current15 = _equalizerSettings.value.bands15.toMutableList()
        if (index !in current15.indices) return
        val clamped = gainDb.coerceIn(-15f, 15f)
        current15[index] = clamped

        val current31 = _equalizerSettings.value.bands31.toMutableList()
        val center31 = (index * 2).coerceIn(0, current31.lastIndex)
        current31[center31] = clamped
        if (center31 - 1 >= 0) {
            current31[center31 - 1] = (clamped + current15.getOrElse(index - 1) { clamped }) * 0.5f
        }
        if (center31 + 1 <= current31.lastIndex) {
            current31[center31 + 1] = (clamped + current15.getOrElse(index + 1) { clamped }) * 0.5f
        }
        if (index == 14 && current31.size > 30) current31[30] = clamped

        updateAndCommitEq(
            _equalizerSettings.value.copy(
                bands10 = EqualizerSettings.bands10From31(current31),
                bands15 = current15,
                bands31 = current31,
                activePresetName = "Personalizado"
            )
        )
    }

    fun updateParametricBand(
        bandId: Int,
        freqHz: Float,
        gainDb: Float,
        q: Float,
        type: ParametricFilterType,
        enabled: Boolean
    ) {
        val updated = _equalizerSettings.value.parametricBands.map { pb ->
            if (pb.id == bandId) pb.copy(freqHz = freqHz, gainDb = gainDb, q = q, filterType = type, enabled = enabled) else pb
        }
        updateAndCommitEq(
            _equalizerSettings.value.copy(
                parametricBands = updated,
                activePresetName = "Paramétrico Editado"
            )
        )
    }

    fun toggleParametricBand(bandId: Int, enabled: Boolean) {
        val updated = _equalizerSettings.value.parametricBands.map { pb ->
            if (pb.id == bandId) pb.copy(enabled = enabled) else pb
        }
        updateAndCommitEq(_equalizerSettings.value.copy(parametricBands = updated))
    }

    fun selectPreset(preset: EqPresetItem) {
        val new31 = if (preset.bands31.size == 31) preset.bands31 else expand10To31(preset.bands10)
        val new10 = if (preset.bands10.size == 10) preset.bands10 else EqualizerSettings.bands10From31(new31)
        updateAndCommitEq(
            _equalizerSettings.value.copy(
                bands10 = new10,
                bands15 = if (preset.bands.size == 15) preset.bands else b10To15(new10),
                bands31 = new31,
                parametricFreqHz = preset.paramFreq,
                parametricGainDb = preset.paramGain,
                parametricQ = preset.paramQ,
                activePresetName = preset.name,
                isEnabled = true
            ),
            immediatePersist = true
        )
    }

    fun resetEqualizerFlat() {
        val flattenedParam = _equalizerSettings.value.parametricBands.map { it.copy(gainDb = 0f) }
        updateAndCommitEq(
            _equalizerSettings.value.copy(
                bands10 = List(10) { 0f },
                bands15 = List(15) { 0f },
                bands31 = List(31) { 0f },
                parametricBands = flattenedParam,
                masterGainDb = 0f,
                parametricGainDb = 0f,
                activePresetName = "Flat"
            ),
            immediatePersist = true
        )
    }

    fun saveCustomPreset(name: String, description: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val eq = _equalizerSettings.value
        val newPreset = EqPresetItem(
            name = clean,
            description = description.ifBlank { "Preset personalizado" },
            bands10 = eq.bands10,
            bands = eq.bands15,
            bands31 = eq.bands31,
            paramFreq = eq.parametricFreqHz,
            paramGain = eq.parametricGainDb,
            paramQ = eq.parametricQ,
            isCustom = true
        )
        val updatedList = _eqPresets.value.filter { it.name != clean } + newPreset
        _eqPresets.value = updatedList
        localStore.saveCustomPresets(updatedList)
        updateAndCommitEq(eq.copy(activePresetName = clean), immediatePersist = true)
    }

    fun deletePreset(preset: EqPresetItem) {
        val updatedList = _eqPresets.value.filter { it.name != preset.name }
        _eqPresets.value = updatedList
        localStore.saveCustomPresets(updatedList)
        if (_equalizerSettings.value.activePresetName == preset.name) {
            selectPreset(EqPresetCatalog.presets.first())
        }
    }

    // =====================================================================
    // Full Local Sound Profiles
    // =====================================================================
    fun saveCustomSoundProfile(name: String, description: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val profileId = "csp_${System.currentTimeMillis()}"
        val eq = _equalizerSettings.value
        val (safeDsp, _) = enforceAntiClippingLimits(_dspSettings.value, eq, _bassMode.value)
        val profile = CustomSoundProfile(
            id = profileId,
            name = cleanName,
            description = description.trim().ifBlank { "Configuración guardada" },
            dspSettings = safeDsp.copy(activePresetName = cleanName),
            eqBands10 = eq.bands10,
            eqBands15 = eq.bands15,
            eqBands31 = eq.bands31
        )
        val updated = listOf(profile) + _customSoundProfiles.value.filter { !it.name.equals(cleanName, ignoreCase = true) }
        _customSoundProfiles.value = updated
        localStore.saveCustomSoundProfiles(updated)
    }

    fun applyCustomSoundProfile(profile: CustomSoundProfile) {
        val b31 = if (profile.eqBands31.size == 31) profile.eqBands31 else expand10To31(profile.eqBands10)
        val b10 = if (profile.eqBands10.size == 10) profile.eqBands10 else EqualizerSettings.bands10From31(b31)
        val newEq = _equalizerSettings.value.copy(
            isEnabled = true,
            bands10 = b10,
            bands15 = if (profile.eqBands15.size == 15) profile.eqBands15 else b10To15(b10),
            bands31 = b31,
            activePresetName = profile.name
        )
        val (safeDsp, _) = enforceAntiClippingLimits(
            profile.dspSettings.copy(activePresetName = profile.name),
            newEq,
            _bassMode.value
        )
        _dspSettings.value = safeDsp
        _equalizerSettings.value = newEq
        audioEngine.applyDspSettings(safeDsp, newEq)
        _capabilityReport.value = audioEngine.capabilityReport
        localStore.saveDspSettings(safeDsp)
        localStore.saveEqualizerSettings(newEq)
        WidgetUpdateHelper.notifyWidgetsUpdated(context)
    }

    fun deleteCustomSoundProfile(id: String) {
        val updated = _customSoundProfiles.value.filter { it.id != id }
        _customSoundProfiles.value = updated
        localStore.saveCustomSoundProfiles(updated)
    }

    // =====================================================================
    // Live A/B Configuration Comparison
    // =====================================================================
    fun captureAbSlot(slot: AbSlot) {
        val eq = _equalizerSettings.value
        val dsp = _dspSettings.value
        val snapshot = DspAbSnapshot(
            slot = slot,
            name = "${slot.label} • ${eq.activePresetName}",
            dspSettings = dsp,
            bands10 = eq.bands10.toList(),
            bands31 = eq.bands31.toList(),
            savedAtMs = System.currentTimeMillis()
        )
        when (slot) {
            AbSlot.A -> _abSlotA.value = snapshot
            AbSlot.B -> _abSlotB.value = snapshot
        }
        _activeAbSlot.value = slot
        localStore.saveAbSnapshot(slot, snapshot)
        localStore.saveActiveAbSlot(slot)
    }

    fun applyAbSlot(slot: AbSlot) {
        val snapshot = when (slot) {
            AbSlot.A -> _abSlotA.value
            AbSlot.B -> _abSlotB.value
        } ?: run {
            captureAbSlot(slot)
            return
        }
        val b31 = if (snapshot.bands31.size == 31) snapshot.bands31 else expand10To31(snapshot.bands10)
        val b10 = if (snapshot.bands10.size == 10) snapshot.bands10 else EqualizerSettings.bands10From31(b31)
        val updatedEq = _equalizerSettings.value.copy(
            isEnabled = true,
            bands10 = b10,
            bands15 = b10To15(b10),
            bands31 = b31,
            activePresetName = snapshot.name
        )
        val updatedDsp = snapshot.dspSettings.copy(activePresetName = snapshot.name)
        _dspSettings.value = updatedDsp
        _equalizerSettings.value = updatedEq
        _activeAbSlot.value = slot
        audioEngine.applyDspSettings(updatedDsp, updatedEq)
        _capabilityReport.value = audioEngine.capabilityReport
        localStore.saveDspSettings(updatedDsp)
        localStore.saveEqualizerSettings(updatedEq)
        localStore.saveActiveAbSlot(slot)
        WidgetUpdateHelper.notifyWidgetsUpdated(context)
    }

    fun toggleAbComparison() {
        val snapA = _abSlotA.value
        val snapB = _abSlotB.value
        when {
            snapA == null && snapB == null -> captureAbSlot(AbSlot.A)
            snapA != null && snapB == null -> captureAbSlot(AbSlot.B)
            snapA == null && snapB != null -> captureAbSlot(AbSlot.A)
            else -> {
                val nextSlot = if (_activeAbSlot.value == AbSlot.A) AbSlot.B else AbSlot.A
                applyAbSlot(nextSlot)
            }
        }
    }

    fun clearAbSlot(slot: AbSlot) {
        when (slot) {
            AbSlot.A -> _abSlotA.value = null
            AbSlot.B -> _abSlotB.value = null
        }
        if (_activeAbSlot.value == slot) {
            _activeAbSlot.value = null
            localStore.saveActiveAbSlot(null)
        }
        localStore.saveAbSnapshot(slot, null)
    }

    // =====================================================================
    // Mic RTA
    // =====================================================================
    fun toggleMicRta(hasRecordPermission: Boolean) {
        if (!hasRecordPermission) return
        if (audioEngine.isMicRtaActive) {
            audioEngine.stopMicRta()
            _isMicRta.value = false
        } else {
            val started = audioEngine.startMicRta(true)
            _isMicRta.value = started
        }
        audioEngine.setVisualizerActive(uiActive && needsLiveVisualizer())
        audioEngine.ensureVisualizerAttached()
    }

    private fun expand10To31(b10: List<Float>): List<Float> {
        if (b10.size != 10) return List(31) { 0f }
        val anchors = intArrayOf(2, 5, 8, 11, 14, 17, 20, 23, 26, 29)
        val out = FloatArray(31)
        for (i in 0 until 31) {
            out[i] = when {
                i <= anchors[0] -> b10[0]
                i >= anchors[9] -> b10[9]
                else -> {
                    var seg = 0
                    while (seg < 8 && i > anchors[seg + 1]) seg++
                    val a = anchors[seg]
                    val b = anchors[seg + 1]
                    val t = (i - a).toFloat() / (b - a).toFloat()
                    b10[seg] * (1f - t) + b10[seg + 1] * t
                }
            }
        }
        return out.toList()
    }

    private fun b10To15(b10: List<Float>): List<Float> {
        if (b10.size != 10) return List(15) { 0f }
        return List(15) { idx ->
            val mapped = ((idx / 14f) * 9f).toInt().coerceIn(0, 9)
            b10[mapped]
        }
    }

    override fun onCleared() {
        if (debouncedDspSaveJob?.isActive == true) {
            debouncedDspSaveJob?.cancel()
            localStore.saveDspSettings(_dspSettings.value)
            localStore.saveEqualizerSettings(_equalizerSettings.value)
        }
        audioEngine.onSettingsChangedListener = null
        audioEngine.onPlaybackStateChangedListener = null
        audioEngine.onOutputDeviceChangedListener = null
        audioEngine.onVolumeChangedListener = null
        audioEngine.onAudioFaultListener = null
        super.onCleared()
    }

    companion object {
        fun enforceAntiClippingLimits(
            dsp: DspSettings,
            eq: EqualizerSettings,
            bassMode: BassMode
        ): Pair<DspSettings, String?> {
            if (!dsp.dspMasterEnabled) return dsp to null
            val maxEqGain = eq.bands31.maxOrNull()?.coerceAtLeast(0f) ?: 0f
            val bassContrib = if (dsp.bassBoostEnabled) dsp.bassBoostDb * 0.45f else 0f
            val effectiveBoost = dsp.preampDb + dsp.masterGainDb + bassContrib + maxEqGain
            val highGainRisk = bassMode.forceLimiter || effectiveBoost >= 14f

            return if (highGainRisk) {
                val fixedCeiling = dsp.limiterCeilingDb.coerceIn(-24f, -0.5f)
                val safeDsp = dsp.copy(
                    limiterEnabled = true,
                    limiterCeilingDb = fixedCeiling
                )
                val warning = if (!dsp.limiterEnabled) {
                    "El limitador anti-saturación se mantuvo activo por seguridad debido al nivel de ganancia o modo ${bassMode.label}."
                } else null
                safeDsp to warning
            } else {
                dsp.copy(limiterCeilingDb = dsp.limiterCeilingDb.coerceIn(-24f, -0.2f)) to null
            }
        }
    }
}
