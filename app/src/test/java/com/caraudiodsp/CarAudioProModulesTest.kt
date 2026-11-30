package com.caraudiodsp

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.caraudiodsp.data.DspBackupRepository
import com.caraudiodsp.data.GitHubReleaseUpdateChecker
import com.caraudiodsp.data.LocalPreferencesStore
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqPresetCatalog
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.OutputKind
import com.caraudiodsp.model.SplWeighting
import com.caraudiodsp.viewmodel.CarAudioViewModel
import com.caraudiodsp.widget.DspControlWidgetProvider
import com.caraudiodsp.widget.MusicControlWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CarAudioProModulesTest {

    private lateinit var app: Application

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("car_audio_dsp_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun `preset catalog contains all 15 unlocked latin and studio presets`() {
        assertEquals(15, EqPresetCatalog.presets.size)
        val names = EqPresetCatalog.presets.map { it.name }.toSet()
        val required = listOf(
            "Flat",
            "Estudio Equilibrado",
            "Dembow dominicano",
            "Reggaetón",
            "Bachata",
            "Merengue",
            "Trap",
            "Hip-Hop",
            "Electrónica",
            "Rock",
            "Música vocal",
            "Graves Limpios",
            "Sub-Bass Competición",
            "Acústica Cabina Pro",
            "Personalizado"
        )
        for (presetName in required) {
            assertTrue("Missing preset: $presetName", presetName in names)
        }
        assertTrue(
            EqPresetCatalog.presets.all {
                it.bands10.size == 10 && it.bands31.size == 31
            }
        )
    }

    @Test
    fun `bass mode extreme forces anti clipping limiter enabled and persists`() {
        val vm = CarAudioViewModel(app)
        vm.toggleLimiter(false)
        assertFalse(vm.dspSettings.value.limiterEnabled)

        vm.setBassMode(BassMode.EXTREME)
        assertEquals(BassMode.EXTREME, vm.bassMode.value)
        assertTrue(vm.dspSettings.value.bassBoostEnabled)
        assertTrue(vm.dspSettings.value.subBassEnabled)
        assertTrue(vm.dspSettings.value.limiterEnabled)

        val vm2 = CarAudioViewModel(app)
        assertEquals(BassMode.EXTREME, vm2.bassMode.value)
        assertTrue(vm2.dspSettings.value.limiterEnabled)
    }

    @Test
    fun `dsp json backup exports parses validates schema and restores state`() {
        val store = LocalPreferencesStore(app)
        store.saveBassMode(BassMode.POWERFUL)
        store.saveSplWeighting(SplWeighting.A_WEIGHTING)
        store.saveDspSettings(DspSettings(bassBoostDb = 7.5f, activePresetName = "Cabina Backup"))
        store.saveEqualizerSettings(
            EqualizerSettings(
                bands10 = List(10) { if (it == 1) 4.0f else 0f },
                bands31 = List(31) { if (it == 5) 4.0f else 0f },
                activePresetName = "Cabina Backup"
            )
        )
        store.saveOutputKindProfile(OutputKind.BLUETOOTH, DspSettings(bassBoostDb = 6.0f), EqualizerSettings())

        val json = DspBackupRepository.exportBackupJson(store, appVersion = "6.5.0")
        assertTrue(json.contains("car_audio_dsp_pro_backup"))
        assertTrue(json.contains("Cabina Backup"))

        val parsedResult = DspBackupRepository.parseBackupJson(json)
        assertTrue(parsedResult.isSuccess)
        val payload = parsedResult.getOrThrow()
        assertEquals(BassMode.POWERFUL, payload.bassMode)
        assertEquals(SplWeighting.A_WEIGHTING, payload.splWeighting)
        assertEquals(7.5f, payload.dspSettings.bassBoostDb, 0.01f)
        assertTrue(OutputKind.BLUETOOTH in payload.outputProfiles)

        store.saveBassMode(BassMode.NORMAL)
        DspBackupRepository.applyBackup(store, payload)
        assertEquals(BassMode.POWERFUL, store.loadBassMode())

        val badResult = DspBackupRepository.parseBackupJson("""{"schema":"other_app","version":1}""")
        assertTrue(badResult.isFailure)
    }

    @Test
    fun `github release update checker compares semver and extracts apk url cleanly`() {
        assertTrue(GitHubReleaseUpdateChecker.isNewerVersion("6.6.0", "6.5.0"))
        assertTrue(GitHubReleaseUpdateChecker.isNewerVersion("v7.0.0", "6.5.0"))
        assertFalse(GitHubReleaseUpdateChecker.isNewerVersion("6.5.0", "6.5.0"))
        assertFalse(GitHubReleaseUpdateChecker.isNewerVersion("6.4.9", "6.5.0"))

        val releaseJson = """
            {
              "tag_name": "v6.6.0",
              "html_url": "https://github.com/luismiguel38338-cmd/Car-audio-/releases/tag/v6.6.0",
              "body": "Mejoras DSP y visualizador",
              "assets": [
                {
                  "name": "CarAudio-DSP-Pro-v6.6.0-release-signed.apk",
                  "browser_download_url": "https://github.com/luismiguel38338-cmd/Car-audio-/releases/download/v6.6.0/CarAudio-DSP-Pro-v6.6.0-release-signed.apk"
                }
              ]
            }
        """.trimIndent()
        val state = GitHubReleaseUpdateChecker.parseReleaseJson(releaseJson, currentVersion = "6.5.0")
        assertTrue(state.updateAvailable)
        assertEquals("6.6.0", state.latestVersion)
        assertNotNull(state.apkDownloadUrl)
        assertTrue(state.apkDownloadUrl!!.endsWith(".apk"))
    }

    @Test
    fun `local preferences store persists unified theme bass mode and spl weighting`() {
        val store = LocalPreferencesStore(app)
        assertEquals(CarAudioThemeType.NEON_DSP_PRO, store.loadTheme())

        store.saveBassMode(BassMode.POWERFUL)
        store.saveSplWeighting(SplWeighting.Z_WEIGHTING)

        val storeReloaded = LocalPreferencesStore(app)
        assertEquals(CarAudioThemeType.NEON_DSP_PRO, storeReloaded.loadTheme())
        assertEquals(BassMode.POWERFUL, storeReloaded.loadBassMode())
        assertEquals(SplWeighting.Z_WEIGHTING, storeReloaded.loadSplWeighting())
    }

    @Test
    fun `home widgets update and handle dsp toggle and bass cycle intents safely`() {
        AppWidgetManager.getInstance(app)?.let { widgetManager ->
            val shadowManager = org.robolectric.Shadows.shadowOf(widgetManager)
            val musicWidgetId = shadowManager.createWidget(MusicControlWidgetProvider::class.java, R.layout.widget_music_control)
            val dspWidgetId = shadowManager.createWidget(DspControlWidgetProvider::class.java, R.layout.widget_dsp_control)
            MusicControlWidgetProvider.updateWidgets(app, widgetManager, intArrayOf(musicWidgetId))
            DspControlWidgetProvider.updateWidgets(app, widgetManager, intArrayOf(dspWidgetId))
            assertNotNull(shadowManager.getViewFor(musicWidgetId))
            assertNotNull(shadowManager.getViewFor(dspWidgetId))
        }

        val musicProvider = MusicControlWidgetProvider()
        musicProvider.onReceive(app, Intent(MusicControlWidgetProvider.ACTION_WIDGET_REFRESH))

        val dspProvider = DspControlWidgetProvider()
        val store = LocalPreferencesStore(app)
        assertTrue(store.loadDspSettings().dspMasterEnabled)

        dspProvider.onReceive(app, Intent(DspControlWidgetProvider.ACTION_DSP_TOGGLE))
        assertFalse(LocalPreferencesStore(app).loadDspSettings().dspMasterEnabled)

        dspProvider.onReceive(app, Intent(DspControlWidgetProvider.ACTION_BASS_CYCLE))
        assertEquals(BassMode.POWERFUL, LocalPreferencesStore(app).loadBassMode())
        assertTrue(LocalPreferencesStore(app).loadDspSettings().dspMasterEnabled)
    }
}
