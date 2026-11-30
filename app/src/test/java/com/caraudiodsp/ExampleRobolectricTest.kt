package com.caraudiodsp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.CarAudioThemeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context and verify 5 main sections and unified purple theme`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Car Audio DSP Pro", appName)
        assertEquals(5, AppSection.entries.size)
        assertEquals(
            listOf(
                AppSection.HOME,
                AppSection.PLAYER,
                AppSection.DSP,
                AppSection.VISUALIZER,
                AppSection.SETTINGS
            ),
            AppSection.entries
        )
        assertEquals(listOf(CarAudioThemeType.NEON_DSP_PRO), CarAudioThemeType.entries)
        assertFalse(AppSection.entries.any { it.route.contains("radio", ignoreCase = true) })
    }
}
