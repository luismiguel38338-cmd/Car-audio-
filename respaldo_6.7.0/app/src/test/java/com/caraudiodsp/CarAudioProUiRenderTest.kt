package com.caraudiodsp

import android.graphics.Bitmap
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.AppUpdateCheckState
import com.caraudiodsp.model.AudioSessionTarget
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DevicePowerTelemetry
import com.caraudiodsp.model.DspCapabilityReport
import com.caraudiodsp.model.DspEngineStatus
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqPresetCatalog
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.ExternalSessionState
import com.caraudiodsp.model.OutputDeviceStatus
import com.caraudiodsp.model.OutputKind
import com.caraudiodsp.ui.components.AppSettingsView
import com.caraudiodsp.ui.components.CarAudioSplashScreen
import com.caraudiodsp.ui.components.DspProcessorView
import com.caraudiodsp.ui.components.HomeDashboardView
import com.caraudiodsp.ui.components.PlayerView
import com.caraudiodsp.ui.components.VisualizerView
import com.caraudiodsp.ui.theme.CarAudioAppTheme
import com.caraudiodsp.viewmodel.CarAudioViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CarAudioProUiRenderTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `all 5 renovated sections and welcome mp4 splash render cleanly in black and purple theme`() {
        val theme = CarAudioThemeType.NEON_DSP_PRO
        val capability = DspCapabilityReport(
            audioSessionId = 0,
            dynamicsProcessingSupported = true,
            dynamicsProcessingActive = true,
            equalizerBandCount = 31,
            usingFallbackEqualizer = false,
            bassBoostSupported = true,
            bassBoostActive = false,
            virtualizerSupported = true,
            virtualizerActive = true,
            antiDoubleProcessingSafe = true,
            engineStatus = DspEngineStatus.ACTIVE_EXTERNAL,
            engineSummary = "DynamicsProcessing 31B Activo"
        )
        val session = ExternalSessionState(
            audioSessionId = 0,
            isSystemMusicActive = true,
            isPlaying = true,
            activeStreamsCount = 1
        )
        val output = OutputDeviceStatus("BT Auto", OutputKind.BLUETOOTH)

        val testArtwork = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        var splashEntered = false
        val screenStep = mutableIntStateOf(0)

        composeTestRule.setContent {
            CarAudioAppTheme(themeType = theme) {
                when (screenStep.intValue) {
                    0 -> HomeDashboardView(
                        theme = theme,
                        dspSettings = DspSettings(),
                        equalizerSettings = EqualizerSettings(),
                        capabilityReport = capability,
                        externalSession = session,
                        outputDeviceStatus = output,
                        bassMode = BassMode.POWERFUL,
                        presets = EqPresetCatalog.presets,
                        bassEnergy = 0.6f,
                        midEnergy = 0.5f,
                        trebleEnergy = 0.4f,
                        liteVisuals = true,
                        onNavigateSection = {},
                        onTogglePlayPause = {},
                        onNextTrack = {},
                        onPreviousTrack = {},
                        onLaunchMusicApp = {},
                        onSelectBassMode = {},
                        onSelectPreset = {}
                    )
                    1 -> PlayerView(
                        theme = theme,
                        externalSession = session,
                        sessionTarget = AudioSessionTarget.GLOBAL_MIX_BEST_EFFORT,
                        outputDeviceStatus = output,
                        volumeLevel = 0.7f,
                        bassEnergy = 0.6f,
                        midEnergy = 0.5f,
                        trebleEnergy = 0.4f,
                        liteVisuals = true,
                        onPlayPause = {},
                        onNext = {},
                        onPrevious = {},
                        onRefreshSession = {},
                        onVolumeChange = {},
                        onLaunchMusicApp = {},
                        onOpenDsp = {},
                        onOpenVisualizer = {},
                        sessionArtwork = testArtwork
                    )
                    2 -> DspProcessorView(
                        theme = theme,
                        dspSettings = DspSettings(),
                        equalizerSettings = EqualizerSettings(),
                        bassMode = BassMode.NORMAL,
                        eqPresets = EqPresetCatalog.presets,
                        customProfiles = emptyList(),
                        capabilityReport = capability,
                        isAnyAudioPlaying = true,
                        bassEnergy = 0.6f,
                        trebleEnergy = 0.4f,
                        liteVisuals = true,
                        abSlotA = null,
                        abSlotB = null,
                        activeAbSlot = null,
                        onToggleDspMaster = {},
                        onToggleEqPower = {},
                        onUpdateBand10 = { _, _ -> },
                        onUpdateBand31 = { _, _ -> },
                        onUpdateEqMasterGain = {},
                        onUpdateParametricBand = { _, _, _, _, _, _ -> },
                        onToggleParametricBand = { _, _ -> },
                        onResetEqFlat = {},
                        onSelectBassMode = {},
                        onSetPreampGain = {},
                        onSetBassGain = {},
                        onSetBassBoost = { _, _, _ -> },
                        onSetSubBass = { _, _, _ -> },
                        onSetSubsonicFilter = { _, _ -> },
                        onSetBassPunch = {},
                        onSetFilterHpf = { _, _, _, _ -> },
                        onSetFilterLpf = { _, _, _, _ -> },
                        onSetBalancePan = {},
                        onSetStereoWidth = {},
                        onSetLoudness = { _, _ -> },
                        onSetHiResQuality = {},
                        onSetTubeWarmth = {},
                        onSetPresence = { _, _ -> },
                        onSetClarity = { _, _ -> },
                        onSetExciter = { _, _ -> },
                        onToggleCompressor = {},
                        onSetCompressorParams = { _, _, _, _ -> },
                        onToggleLimiter = {},
                        onSetLimiterCeiling = {},
                        onSelectPreset = {},
                        onDeletePreset = {},
                        onSaveSoundProfile = { _, _ -> },
                        onApplySoundProfile = {},
                        onDeleteSoundProfile = {},
                        onCaptureAbSlot = {},
                        onApplyAbSlot = {},
                        onToggleAbComparison = {}
                    )
                    3 -> VisualizerView(
                        theme = theme,
                        rtaBands = emptyList(),
                        oscilloscopeWave = FloatArray(64) { 0f },
                        leftVu = 0.6f,
                        rightVu = 0.6f,
                        rmsDb = -12f,
                        splDb = 80f,
                        isClippingDetected = false,
                        clipEventsCount = 0,
                        isMicRtaActive = false,
                        isAnyAudioPlaying = true,
                        bassEnergy = 0.65f,
                        midEnergy = 0.5f,
                        trebleEnergy = 0.4f,
                        dspMasterEnabled = true,
                        liteVisuals = true,
                        outputDeviceStatus = output,
                        powerTelemetry = DevicePowerTelemetry(80, 4.1f, 31f, -300f, false, true, true, true),
                        onToggleLiteVisuals = {},
                        onToggleMicRta = {},
                        onRefreshTelemetry = {}
                    )
                    4 -> AppSettingsView(
                        theme = theme,
                        liteVisuals = true,
                        onToggleLiteVisuals = {},
                        keepScreenOn = false,
                        onToggleKeepScreenOn = {},
                        onReplayIntro = {},
                        onResetDspDefaults = {},
                        outputDeviceStatus = output,
                        sessionTarget = AudioSessionTarget.GLOBAL_MIX_BEST_EFFORT,
                        capabilityReport = capability,
                        hasAudioPermission = false,
                        hasNotificationPermission = true,
                        faultAlerts = emptyList(),
                        onRequestNotificationPermission = {},
                        onRequestAudioPermission = {},
                        onRefreshDiagnostics = {},
                        onClearFaults = {},
                        autoProfileByOutput = true,
                        onToggleAutoProfileByOutput = {},
                        savedOutputProfileKinds = setOf(OutputKind.BLUETOOTH),
                        onSaveProfileForCurrentOutput = {},
                        onClearProfileForOutput = {},
                        onExportJsonBackup = {},
                        onImportJsonBackup = {},
                        backupStatusMessage = null,
                        onClearBackupStatus = {},
                        updateCheckState = AppUpdateCheckState(),
                        onCheckForUpdates = {}
                    )
                    else -> CarAudioSplashScreen(
                        theme = theme,
                        onEnterApp = { splashEntered = true }
                    )
                }
            }
        }

        val expectedTags = listOf(
            "home_dashboard_view",
            "music_player_view",
            "dsp_processor_view",
            "visualizer_view",
            "app_settings_view",
            "audio_dsp_welcome_screen"
        )
        expectedTags.forEachIndexed { idx, tag ->
            composeTestRule.runOnUiThread { screenStep.intValue = idx }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
            if (idx == 0) {
                composeTestRule.onNodeWithTag("home_dsp_power_pill").assertIsDisplayed()
            }
            if (idx == 1) {
                composeTestRule.onNodeWithTag("player_session_artwork_image").assertIsDisplayed()
                composeTestRule.onNodeWithTag("music_player_view")
                    .performScrollToNode(hasTestTag("player_volume_actions_card"))
                composeTestRule.onNodeWithTag("player_volume_down_button").performScrollTo().assertIsDisplayed()
                composeTestRule.onNodeWithTag("player_volume_up_button").performScrollTo().assertIsDisplayed()
            }
            if (idx == 2) {
                composeTestRule.onNodeWithTag("dsp_quick_flat_button").assertIsDisplayed()
                // Switch across all 6 DSP sub-tabs inside Procesador DSP
                for (subIdx in 0..5) {
                    composeTestRule.onNodeWithTag("dsp_subtab_$subIdx").performScrollTo().performClick()
                    composeTestRule.waitForIdle()
                    when (subIdx) {
                        1 -> {
                            composeTestRule.onNodeWithTag("dsp_max_subbass_button").assertExists()
                            composeTestRule.onNodeWithTag("dsp_subwoofer_panel").assertExists()
                        }
                        2 -> {
                            composeTestRule.onNodeWithTag("hpf_slope_24").assertExists()
                            composeTestRule.onNodeWithTag("lpf_slope_48").assertExists()
                        }
                        4 -> {
                            composeTestRule.onNodeWithTag("dsp_stereo_stage_panel").assertExists()
                            composeTestRule.onNodeWithTag("dsp_harmonic_enhancer_panel").assertExists()
                        }
                        5 -> {
                            composeTestRule.onNodeWithTag("dsp_compressor_panel").assertExists()
                            composeTestRule.onNodeWithTag("dsp_limiter_panel").assertExists()
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("welcome_progress_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_skip_welcome").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(splashEntered)
    }

    @Test
    fun `cold launch CarAudioAppRoot does not crash before NavHost sets graph and transitions to Home and DSP`() {
        val viewModel = CarAudioViewModel(ApplicationProvider.getApplicationContext())

        composeTestRule.setContent {
            CarAudioAppTheme(themeType = CarAudioThemeType.NEON_DSP_PRO) {
                CarAudioAppRoot(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("audio_dsp_welcome_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("btn_skip_welcome").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_dashboard_view").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_dsp").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dsp_processor_view").assertIsDisplayed()
    }

    @Test
    fun `cold launch widget deep link navigates straight to target DSP section without reverting to Home`() {
        val viewModel = CarAudioViewModel(ApplicationProvider.getApplicationContext())
        viewModel.selectSection(AppSection.DSP)
        viewModel.dismissSplashScreen()

        composeTestRule.setContent {
            CarAudioAppTheme(themeType = CarAudioThemeType.NEON_DSP_PRO) {
                CarAudioAppRoot(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dsp_processor_view").assertIsDisplayed()
    }
}
