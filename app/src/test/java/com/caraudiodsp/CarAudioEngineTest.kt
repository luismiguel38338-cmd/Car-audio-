package com.caraudiodsp

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.caraudiodsp.audio.CarAudioEngine
import com.caraudiodsp.data.LocalPreferencesStore
import com.caraudiodsp.model.AbSlot
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.FaultSeverity
import com.caraudiodsp.model.ParametricBand
import com.caraudiodsp.model.ParametricFilterType
import com.caraudiodsp.model.TutorialCatalog
import com.caraudiodsp.ui.components.StudioLedColors
import com.caraudiodsp.viewmodel.CarAudioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CarAudioEngineTest {

    private lateinit var app: Application

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("car_audio_dsp_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `iso 31 band upper cutoff frequencies increase monotonically`() {
        val freqs = EqualizerSettings.FREQUENCIES_HZ_31
        var prevCutoff = 0f
        for (i in freqs.indices) {
            val cutoff = CarAudioEngine.computeIsoUpperCutoffHz(i, freqs)
            assertTrue("Cutoff at index $i ($cutoff) must exceed center ${freqs[i]}", cutoff > freqs[i])
            assertTrue("Cutoff at index $i ($cutoff) must exceed previous ($prevCutoff)", cutoff > prevCutoff)
            prevCutoff = cutoff
        }
        assertEquals(22000f, prevCutoff, 0.01f)
    }

    @Test
    fun `dsp bypass returns zero effective band gain`() {
        val dsp = DspSettings(
            dspMasterEnabled = false,
            bassGainDb = 12f,
            preampDb = 10f,
            hpfEnabled = true,
            hpfFrequencyHz = 120f
        )
        val eq = EqualizerSettings(isEnabled = true, bands31 = List(31) { 9f }, masterGainDb = 6f)
        for (f in EqualizerSettings.FREQUENCIES_HZ_31) {
            assertEquals(0f, CarAudioEngine.computeEffectiveBandGainDb(f, dsp, eq), 0.001f)
        }
    }

    @Test
    fun `butterworth hpf and lpf attenuate out of band frequencies`() {
        val dsp = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = false,
            hpfEnabled = true,
            hpfFrequencyHz = 80f,
            hpfSlopeDb = 24,
            lpfEnabled = true,
            lpfFrequencyHz = 2000f,
            lpfSlopeDb = 24
        )
        val flatEq = EqualizerSettings(
            isEnabled = false,
            bands10 = List(10) { 0f },
            bands15 = List(15) { 0f },
            bands31 = List(31) { 0f },
            masterGainDb = 0f
        )

        val gain20Hz = CarAudioEngine.computeEffectiveBandGainDb(20, dsp, flatEq)
        val gain500Hz = CarAudioEngine.computeEffectiveBandGainDb(500, dsp, flatEq)
        val gain16kHz = CarAudioEngine.computeEffectiveBandGainDb(16000, dsp, flatEq)

        assertTrue("20Hz ($gain20Hz dB) should be deeply attenuated by 80Hz HPF", gain20Hz <= -17.5f)
        assertTrue("500Hz ($gain500Hz dB) should be near 0 dB in passband", gain500Hz > -1.0f && gain500Hz < 1.0f)
        assertTrue("16kHz ($gain16kHz dB) should be deeply attenuated by 2kHz LPF", gain16kHz <= -17.5f)
    }

    @Test
    fun `parametric peaking notch and shelf filters shape gain curve smoothly`() {
        val dsp = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = false,
            hpfEnabled = false,
            lpfEnabled = false
        )
        val eq = EqualizerSettings(
            isEnabled = true,
            masterGainDb = 0f,
            bands10 = List(10) { 0f },
            bands31 = List(31) { 0f },
            parametricBands = listOf(
                ParametricBand(1, enabled = true, freqHz = 1000f, gainDb = 6f, q = 2.0f, filterType = ParametricFilterType.PEAKING),
                ParametricBand(2, enabled = true, freqHz = 250f, gainDb = 8f, q = 2.5f, filterType = ParametricFilterType.NOTCH),
                ParametricBand(3, enabled = true, freqHz = 80f, gainDb = 5f, q = 1.0f, filterType = ParametricFilterType.LOW_SHELF),
                ParametricBand(4, enabled = true, freqHz = 10000f, gainDb = 4f, q = 1.0f, filterType = ParametricFilterType.HIGH_SHELF)
            )
        )

        val peakAt1k = CarAudioEngine.computeEffectiveBandGainDb(1000, dsp, eq)
        val notchAt250 = CarAudioEngine.computeEffectiveBandGainDb(250, dsp, eq)
        val lowShelfAt25 = CarAudioEngine.computeEffectiveBandGainDb(25, dsp, eq)
        val highShelfAt16k = CarAudioEngine.computeEffectiveBandGainDb(16000, dsp, eq)

        assertTrue("Peaking 1kHz expected > +5 dB, got $peakAt1k", peakAt1k > 5.0f)
        assertTrue("Notch 250Hz expected < -6 dB, got $notchAt250", notchAt250 < -6.0f)
        assertTrue("Low shelf 25Hz expected > +3.5 dB, got $lowShelfAt25", lowShelfAt25 > 3.5f)
        assertTrue("High shelf 16kHz expected > +2.5 dB, got $highShelfAt16k", highShelfAt16k > 2.5f)
    }

    @Test
    fun `anti double processing prevents simultaneous dynamicsprocessing and legacy effects`() {
        val dpPlan = CarAudioEngine.resolveAntiDoubleProcessingPlan(
            useDynamicsProcessing = true,
            hasEqualizer = true,
            hasBassBoost = true,
            hasVirtualizer = true
        )
        assertTrue(dpPlan.antiDoubleProcessingSafe)
        assertTrue(dpPlan.dynamicsProcessingActive)
        assertFalse(dpPlan.usingFallbackEqualizer)
        assertFalse(dpPlan.bassBoostActive)

        val fallbackPlan = CarAudioEngine.resolveAntiDoubleProcessingPlan(
            useDynamicsProcessing = false,
            hasEqualizer = true,
            hasBassBoost = true,
            hasVirtualizer = true
        )
        assertTrue(fallbackPlan.antiDoubleProcessingSafe)
        assertFalse(fallbackPlan.dynamicsProcessingActive)
        assertTrue(fallbackPlan.usingFallbackEqualizer)
        assertTrue(fallbackPlan.bassBoostActive)
    }

    @Test
    fun `bass boost included in curve only when dynamics processing owns low end`() {
        val flatEq = EqualizerSettings(isEnabled = false, bands10 = List(10) { 0f }, bands31 = List(31) { 0f })
        val dsp = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = true,
            bassBoostDb = 10f,
            bassBoostFreqHz = 50f,
            subBassEnabled = false,
            bassPunchLevel = 0f,
            hpfEnabled = false,
            lpfEnabled = false
        )
        val gainWithCurve = CarAudioEngine.computeEffectiveBandGainDb(50, dsp, flatEq, includeBassBoostInCurve = true)
        val gainWithoutCurve = CarAudioEngine.computeEffectiveBandGainDb(50, dsp, flatEq, includeBassBoostInCurve = false)
        assertTrue("Expected gain in curve > 3 dB, got $gainWithCurve", gainWithCurve > 3.0f)
        assertEquals(0f, gainWithoutCurve, 0.05f)
    }

    @Test
    fun `studio signal bar labels and 7 guide tutorials are complete`() {
        assertEquals(listOf("SUB", "GRAVE", "MEDIO", "PRES", "AGUD"), StudioLedColors.bandLabels)
        assertEquals(7, TutorialCatalog.topics.size)
        assertTrue(TutorialCatalog.topics.all { it.steps.isNotEmpty() && it.proTip.isNotBlank() })
    }

    @Test
    fun `welcome video splash starts open can dismiss or replay and theme is unified purple`() {
        val vm = CarAudioViewModel(app)
        assertTrue(vm.showSplashScreen.value)
        assertEquals(CarAudioThemeType.NEON_DSP_PRO, vm.currentTheme.value)

        vm.dismissSplashScreen()
        assertFalse(vm.showSplashScreen.value)

        vm.openSplashScreen()
        assertTrue(vm.showSplashScreen.value)

        vm.setHiResQuality(true)
        assertTrue(vm.dspSettings.value.hiResQualityEnabled)

        val vm2 = CarAudioViewModel(app)
        assertEquals(CarAudioThemeType.NEON_DSP_PRO, vm2.currentTheme.value)
        assertTrue(vm2.dspSettings.value.hiResQualityEnabled)
    }

    @Test
    fun `ab snapshot comparison captures applies swaps and persists`() {
        val vm = CarAudioViewModel(app)
        vm.setDspBassGain(2.0f)
        vm.updateEqualizerBand10(0, 3.0f)
        vm.captureAbSlot(AbSlot.A)

        vm.setDspBassGain(8.5f)
        vm.updateEqualizerBand10(0, 7.5f)
        vm.captureAbSlot(AbSlot.B)

        assertNotNull(vm.abSlotA.value)
        assertNotNull(vm.abSlotB.value)
        assertEquals(AbSlot.B, vm.activeAbSlot.value)

        vm.toggleAbComparison()
        assertEquals(AbSlot.A, vm.activeAbSlot.value)
        assertEquals(2.0f, vm.dspSettings.value.bassGainDb, 0.01f)
        assertEquals(3.0f, vm.equalizerSettings.value.bands10[0], 0.01f)

        vm.toggleAbComparison()
        assertEquals(AbSlot.B, vm.activeAbSlot.value)
        assertEquals(8.5f, vm.dspSettings.value.bassGainDb, 0.01f)
        assertEquals(7.5f, vm.equalizerSettings.value.bands10[0], 0.01f)

        val vm2 = CarAudioViewModel(app)
        assertNotNull(vm2.abSlotA.value)
        assertNotNull(vm2.abSlotB.value)
        assertEquals(AbSlot.B, vm2.activeAbSlot.value)
        assertEquals(2.0f, vm2.abSlotA.value!!.dspSettings.bassGainDb, 0.01f)
        assertEquals(8.5f, vm2.abSlotB.value!!.dspSettings.bassGainDb, 0.01f)
    }

    @Test
    fun `custom local sound profiles save apply and persist cleanly`() {
        val vm = CarAudioViewModel(app)
        vm.setBalancePan(0.25f)
        vm.updateEqualizerBand10(0, 4.5f)
        vm.saveCustomSoundProfile("Referencia Plano", "Setup cabina")
        assertEquals(1, vm.customSoundProfiles.value.size)

        val vm2 = CarAudioViewModel(app)
        assertEquals(1, vm2.customSoundProfiles.value.size)
        assertEquals("Referencia Plano", vm2.customSoundProfiles.value.first().name)

        vm2.deleteCustomSoundProfile(vm2.customSoundProfiles.value.first().id)
        assertTrue(vm2.customSoundProfiles.value.isEmpty())
    }

    @Test
    fun `fault alerts record banner and history and clear cleanly`() {
        val vm = CarAudioViewModel(app)
        vm.reportSystemFault(
            title = "Error de Lectura",
            message = "No se pudo enlazar el módulo.",
            severity = FaultSeverity.ERROR,
            sendSystemNotification = false
        )

        assertEquals(1, vm.faultAlerts.value.size)
        assertEquals("Error de Lectura", vm.latestBannerAlert.value?.title)

        vm.dismissBannerAlert()
        assertNull(vm.latestBannerAlert.value)
        assertEquals(1, vm.faultAlerts.value.size)

        vm.clearFaultHistory()
        assertTrue(vm.faultAlerts.value.isEmpty())
    }

    @Test
    fun `viewmodel persists eq 10 and 31 bands and navigates across 5 main sections`() {
        assertEquals(5, AppSection.entries.size)

        val vm1 = CarAudioViewModel(app)
        assertEquals(CarAudioThemeType.NEON_DSP_PRO, vm1.currentTheme.value)
        assertEquals(AppSection.HOME, vm1.selectedSection.value)

        vm1.selectSection(AppSection.DSP)
        assertEquals(AppSection.DSP, vm1.selectedSection.value)

        vm1.setLiteVisualsEnabled(true)
        assertTrue(vm1.liteVisualsEnabled.value)

        vm1.updateEqualizerBand10(0, 6.5f)
        assertEquals(6.5f, vm1.equalizerSettings.value.bands10[0], 0.01f)
        assertEquals(6.5f, vm1.equalizerSettings.value.bands31[2], 0.01f)

        vm1.updateEqualizerBand31(17, 4.0f)
        assertEquals(4.0f, vm1.equalizerSettings.value.bands31[17], 0.01f)
        assertEquals(4.0f, vm1.equalizerSettings.value.bands10[5], 0.01f)

        val vm2 = CarAudioViewModel(app)
        assertTrue(vm2.liteVisualsEnabled.value)
        assertEquals(6.5f, vm2.equalizerSettings.value.bands10[0], 0.01f)
        assertEquals(4.0f, vm2.equalizerSettings.value.bands31[17], 0.01f)
    }

    @Test
    fun `audio engine attaches global session refreshes system playback without fabricating metadata`() {
        val engine = CarAudioEngine(app)
        engine.attachToGlobalSystemSession(DspSettings(), EqualizerSettings())
        assertEquals(0, engine.activeAudioSessionId)

        engine.setVisualizerActive(true)
        engine.refreshActivePlaybackSession()
        val ext = engine.externalSessionState
        assertNull(ext.trackTitle)
        assertNull(ext.artistName)
        assertNull(ext.albumName)
        assertFalse(ext.hasArtwork)

        engine.release()
    }

    @Test
    fun `aligned dsp ranges parametric eq and compressor settings persist and reset flat clears parametric gains`() {
        val vm = CarAudioViewModel(app)
        vm.setBassBoost(true, 10f, 32f)
        vm.setSubBass(true, 14f, 75f)
        vm.setStereoWidth(185f)
        vm.setFilterHpf(true, 90f, 36, 1.25f)
        vm.setFilterLpf(true, 14000f, 48, 0.9f)
        vm.setCompressorParams(-22f, 6f, 8f, 180f)
        vm.updateParametricBand(1, 1200f, 7.5f, 2.2f, ParametricFilterType.PEAKING, true)

        assertEquals(32f, vm.dspSettings.value.bassBoostFreqHz, 0.01f)
        assertEquals(75f, vm.dspSettings.value.subBassFreqHz, 0.01f)
        assertEquals(185f, vm.dspSettings.value.stereoWidthPercent, 0.01f)
        assertEquals(36, vm.dspSettings.value.hpfSlopeDb)
        assertEquals(1.25f, vm.dspSettings.value.hpfQ, 0.01f)
        assertEquals(48, vm.dspSettings.value.lpfSlopeDb)
        assertEquals(-22f, vm.dspSettings.value.compressorThresholdDb, 0.01f)
        assertEquals(6f, vm.dspSettings.value.compressorRatio, 0.01f)

        Thread.sleep(350)
        val vmReloaded = CarAudioViewModel(app)
        assertEquals(32f, vmReloaded.dspSettings.value.bassBoostFreqHz, 0.01f)
        assertEquals(75f, vmReloaded.dspSettings.value.subBassFreqHz, 0.01f)
        assertEquals(185f, vmReloaded.dspSettings.value.stereoWidthPercent, 0.01f)
        assertEquals(36, vmReloaded.dspSettings.value.hpfSlopeDb)
        assertEquals(1.25f, vmReloaded.dspSettings.value.hpfQ, 0.01f)
        assertEquals(-22f, vmReloaded.dspSettings.value.compressorThresholdDb, 0.01f)
        assertEquals(7.5f, vmReloaded.equalizerSettings.value.parametricBands.first().gainDb, 0.01f)

        vmReloaded.resetEqualizerFlat()
        assertTrue(vmReloaded.equalizerSettings.value.parametricBands.all { it.gainDb == 0f })
    }

    @Test
    fun `metadata broadcast updates track artist album and inline artwork bitmap without fabricating`() {
        val engine = CarAudioEngine(app)
        val art = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val intent = Intent("com.android.music.metachanged").apply {
            putExtra("track", "Subwoofer Test Mix")
            putExtra("artist", "Car Audio Studio")
            putExtra("album", "SPL Session 2026")
            putExtra("playing", true)
            putExtra("artwork", art)
        }

        engine.handleMetadataBroadcastIntent(intent)
        val ext = engine.externalSessionState
        assertEquals("Subwoofer Test Mix", ext.trackTitle)
        assertEquals("Car Audio Studio", ext.artistName)
        assertEquals("SPL Session 2026", ext.albumName)
        assertTrue(ext.hasArtwork)
        assertNotNull(engine.sessionArtworkBitmap)

        engine.release()
    }

    @Test
    fun `extreme bass mode and sub bass produce deep low end boost between 25Hz and 63Hz`() {
        val flatEq = EqualizerSettings(isEnabled = false, bands10 = List(10) { 0f }, bands31 = List(31) { 0f })
        val extremeDsp = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 4.0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = true,
            bassBoostDb = BassMode.EXTREME.defaultBoostDb,
            bassBoostFreqHz = BassMode.EXTREME.defaultCenterHz,
            subBassEnabled = true,
            subBassBoostDb = BassMode.EXTREME.defaultSubBassDb,
            subBassFreqHz = 32f,
            bassPunchLevel = BassMode.EXTREME.defaultPunch,
            hpfEnabled = false,
            lpfEnabled = false
        )

        val gain31Hz = CarAudioEngine.computeEffectiveBandGainDb(31, extremeDsp, flatEq, includeBassBoostInCurve = true)
        val gain50Hz = CarAudioEngine.computeEffectiveBandGainDb(50, extremeDsp, flatEq, includeBassBoostInCurve = true)
        val gain2kHz = CarAudioEngine.computeEffectiveBandGainDb(2000, extremeDsp, flatEq, includeBassBoostInCurve = true)

        assertTrue("31Hz deep sub-bass expected > 12 dB, got $gain31Hz", gain31Hz > 12.0f)
        assertTrue("50Hz bass expected > 11 dB, got $gain50Hz", gain50Hz > 11.0f)
        assertEquals(0f, gain2kHz, 0.25f)
    }

    @Test
    fun `subsonic switch is honored by the engine curve`() {
        val flatEq = EqualizerSettings(isEnabled = false, bands31 = List(31) { 0f }, masterGainDb = 0f)
        val base = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = false,
            subBassEnabled = false,
            hpfEnabled = false,
            lpfEnabled = false,
            subsonicFrequencyHz = 30f
        )
        val gainWithFilter = CarAudioEngine.computeEffectiveBandGainDb(
            20, base.copy(subsonicEnabled = true), flatEq
        )
        val gainWithoutFilter = CarAudioEngine.computeEffectiveBandGainDb(
            20, base.copy(subsonicEnabled = false), flatEq
        )
        assertTrue("Subsónico activo debe atenuar 20 Hz, got $gainWithFilter", gainWithFilter < -6f)
        assertEquals("Subsónico apagado no debe atenuar 20 Hz", 0f, gainWithoutFilter, 0.01f)
    }

    @Test
    fun `hpf resonance q boosts gain around cutoff`() {
        val flatEq = EqualizerSettings(isEnabled = false, bands31 = List(31) { 0f }, masterGainDb = 0f)
        val soft = DspSettings(
            dspMasterEnabled = true,
            bassGainDb = 0f,
            midGainDb = 0f,
            trebleGainDb = 0f,
            bassBoostEnabled = false,
            subBassEnabled = false,
            lpfEnabled = false,
            hpfEnabled = true,
            hpfFrequencyHz = 80f,
            hpfSlopeDb = 12,
            hpfQ = 0.71f
        )
        val resonant = soft.copy(hpfQ = 2.0f)
        val softAtCutoff = CarAudioEngine.computeEffectiveBandGainDb(80, soft, flatEq)
        val resonantAtCutoff = CarAudioEngine.computeEffectiveBandGainDb(80, resonant, flatEq)
        assertTrue(
            "Q alto debe elevar la ganancia en la frecuencia de corte ($softAtCutoff -> $resonantAtCutoff)",
            resonantAtCutoff > softAtCutoff + 1.5f
        )
    }

    @Test
    fun `subsonic selection survives preference round trip`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalPreferencesStore(context)
        store.saveDspSettings(DspSettings(subsonicEnabled = true, subsonicFrequencyHz = 38f))
        val reloaded = LocalPreferencesStore(context).loadDspSettings()
        assertTrue(reloaded.subsonicEnabled)
        assertEquals(38f, reloaded.subsonicFrequencyHz, 0.01f)
    }
}
