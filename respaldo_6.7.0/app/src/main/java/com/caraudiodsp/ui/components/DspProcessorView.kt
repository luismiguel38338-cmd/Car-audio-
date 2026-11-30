package com.caraudiodsp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caraudiodsp.model.AbSlot
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.CustomSoundProfile
import com.caraudiodsp.model.DspAbSnapshot
import com.caraudiodsp.model.DspCapabilityReport
import com.caraudiodsp.model.DspEngineStatus
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqPresetItem
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.ParametricFilterType

@Composable
fun DspProcessorView(
    theme: CarAudioThemeType,
    dspSettings: DspSettings,
    equalizerSettings: EqualizerSettings,
    bassMode: BassMode,
    eqPresets: List<EqPresetItem>,
    customProfiles: List<CustomSoundProfile>,
    capabilityReport: DspCapabilityReport,
    isAnyAudioPlaying: Boolean,
    bassEnergy: Float,
    trebleEnergy: Float,
    liteVisuals: Boolean,
    abSlotA: DspAbSnapshot?,
    abSlotB: DspAbSnapshot?,
    activeAbSlot: AbSlot?,
    onToggleDspMaster: (Boolean) -> Unit,
    onToggleEqPower: (Boolean) -> Unit,
    onUpdateBand10: (Int, Float) -> Unit,
    onUpdateBand31: (Int, Float) -> Unit,
    onUpdateEqMasterGain: (Float) -> Unit,
    onUpdateParametricBand: (Int, Float, Float, Float, ParametricFilterType, Boolean) -> Unit,
    onToggleParametricBand: (Int, Boolean) -> Unit,
    onResetEqFlat: () -> Unit,
    onSelectBassMode: (BassMode) -> Unit,
    onSetPreampGain: (Float) -> Unit,
    onSetBassGain: (Float) -> Unit,
    onSetBassBoost: (Boolean, Float, Float) -> Unit,
    onSetSubBass: (Boolean, Float, Float) -> Unit,
    onSetSubsonicFilter: (Boolean, Float) -> Unit,
    onSetBassPunch: (Float) -> Unit,
    onSetFilterHpf: (Boolean, Float, Int, Float) -> Unit,
    onSetFilterLpf: (Boolean, Float, Int, Float) -> Unit,
    onSetBalancePan: (Float) -> Unit,
    onSetStereoWidth: (Float) -> Unit,
    onSetLoudness: (Boolean, Float) -> Unit,
    onSetHiResQuality: (Boolean) -> Unit,
    onSetTubeWarmth: (Float) -> Unit,
    onSetPresence: (Boolean, Float) -> Unit,
    onSetClarity: (Boolean, Float) -> Unit,
    onSetExciter: (Boolean, Float) -> Unit,
    onToggleCompressor: (Boolean) -> Unit,
    onSetCompressorParams: (Float, Float, Float, Float) -> Unit,
    onToggleLimiter: (Boolean) -> Unit,
    onSetLimiterCeiling: (Float) -> Unit,
    onSelectPreset: (EqPresetItem) -> Unit,
    onDeletePreset: (EqPresetItem) -> Unit,
    onSaveSoundProfile: (String, String) -> Unit,
    onApplySoundProfile: (CustomSoundProfile) -> Unit,
    onDeleteSoundProfile: (String) -> Unit,
    onCaptureAbSlot: (AbSlot) -> Unit,
    onApplyAbSlot: (AbSlot) -> Unit,
    onToggleAbComparison: () -> Unit,
    onSetMasterGain: (Float) -> Unit = {},
    onSetMidGain: (Float) -> Unit = {},
    onSetTrebleGain: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Ecualizador, 1: Graves y Sub, 2: Filtros y Crossover, 3: Presets y Perfiles, 4: Estéreo y Realce, 5: Dinámica y Limitador
    var eqViewMode by remember { mutableIntStateOf(0) } // 0: 31B, 1: 10B, 2: Paramétrico 5B

    val subTabs = listOf(
        "Ecualizador",
        "Graves y Sub",
        "Filtros y Crossover",
        "Presets y Perfiles",
        "Estéreo y Realce",
        "Dinámica y Limitador"
    )
    val slopeOptions = listOf(12, 24, 36, 48)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("dsp_processor_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Cabecera de Consola Hardware DSP
        GlassStudioCard(
            theme = theme,
            highlightBorder = dspSettings.dspMasterEnabled
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONSOLA DSP STUDIO 31B",
                            color = theme.silverDetailColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Modo ${bassMode.label} • ${equalizerSettings.activePresetName}",
                            color = theme.accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("dsp_header_summary")
                        )
                    }
                    SmartStatusLedBadge(
                        status = when (capabilityReport.engineStatus) {
                            DspEngineStatus.ACTIVE_EXTERNAL -> SmartLightStatus.ACTIVE_READY
                            DspEngineStatus.LIMITED_FALLBACK -> SmartLightStatus.AVAILABLE
                            DspEngineStatus.BYPASSED -> SmartLightStatus.DISABLED
                        },
                        text = capabilityReport.engineStatus.badgeText,
                        theme = theme,
                        liteVisuals = liteVisuals,
                        pulse = isAnyAudioPlaying && dspSettings.dspMasterEnabled
                    )
                }

                // Tira de telemetría rápida del motor DSP + botón rápido Plano 0 dB
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DspReadoutChip(
                        label = "PREAMP",
                        value = "%+.1f dB".format(dspSettings.preampDb),
                        theme = theme,
                        modifier = Modifier.weight(1f)
                    )
                    DspReadoutChip(
                        label = "SALIDA",
                        value = "%+.1f dB".format(dspSettings.masterGainDb),
                        theme = theme,
                        modifier = Modifier.weight(1f)
                    )
                    DspReadoutChip(
                        label = "LIMITADOR",
                        value = if (dspSettings.limiterEnabled) "%.1f dB".format(dspSettings.limiterCeilingDb) else "OFF",
                        theme = theme,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onResetEqFlat,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("dsp_quick_flat_button")
                    ) {
                        Text(
                            text = "Plano",
                            color = theme.silverDetailColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.backgroundColor.copy(alpha = 0.90f))
                            .border(
                                1.dp,
                                if (dspSettings.dspMasterEnabled) theme.primaryColor.copy(alpha = 0.65f) else theme.borderColor,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Master DSP", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = dspSettings.dspMasterEnabled,
                            onCheckedChange = onToggleDspMaster,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = theme.silverDetailColor,
                                checkedTrackColor = theme.primaryColor
                            ),
                            modifier = Modifier.testTag("dsp_master_switch")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.backgroundColor.copy(alpha = 0.90f))
                            .border(
                                1.dp,
                                if (equalizerSettings.isEnabled && dspSettings.dspMasterEnabled) theme.accentColor.copy(alpha = 0.55f) else theme.borderColor,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ecualizador", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = equalizerSettings.isEnabled,
                            onCheckedChange = onToggleEqPower,
                            enabled = dspSettings.dspMasterEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = theme.silverDetailColor,
                                checkedTrackColor = theme.primaryColor
                            ),
                            modifier = Modifier.testTag("dsp_eq_switch")
                        )
                    }
                }
            }
        }

        // 2. Selector segmentado de las 4 sub-secciones DSP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subTabs.forEachIndexed { idx, label ->
                val selected = selectedSubTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { selectedSubTab = idx },
                    label = {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) theme.accentColor else theme.borderColor
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = theme.primaryColor,
                        selectedLabelColor = theme.onPrimaryColor,
                        containerColor = theme.surfaceColor,
                        labelColor = theme.textColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dsp_subtab_$idx")
                )
            }
        }

        val dspActive = dspSettings.dspMasterEnabled
        val eqActive = dspActive && equalizerSettings.isEnabled

        when (selectedSubTab) {
            // SUB-PESTAÑA 0: ECUALIZADOR (31B / 10B / Paramétrico 5B + Curva + A/B + Tonal Rápido)
            0 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("31 Bandas ISO", "10 Bandas ISO", "Paramétrico 5B").forEachIndexed { idx, title ->
                        val active = eqViewMode == idx
                        FilterChip(
                            selected = active,
                            onClick = { eqViewMode = idx },
                            label = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            border = BorderStroke(1.dp, if (active) theme.accentColor else theme.borderColor),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.primaryColor,
                                selectedLabelColor = theme.onPrimaryColor,
                                containerColor = theme.backgroundColor,
                                labelColor = theme.textColor
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(
                                    when (idx) {
                                        0 -> "eq_mode_31"
                                        1 -> "eq_mode_10"
                                        else -> "eq_mode_param"
                                    }
                                )
                        )
                    }
                }

                AnimatedFrequencyCurveCanvas(
                    bands = if (eqViewMode == 1) equalizerSettings.bands10 else equalizerSettings.bands31,
                    enabled = eqActive,
                    isPlaying = isAnyAudioPlaying,
                    bassEnergy = bassEnergy,
                    trebleEnergy = trebleEnergy,
                    theme = theme,
                    liteVisuals = liteVisuals
                )

                AbQuickComparisonBar(
                    theme = theme,
                    slotA = abSlotA,
                    slotB = abSlotB,
                    activeSlot = activeAbSlot,
                    onCaptureSlot = onCaptureAbSlot,
                    onApplySlot = onApplyAbSlot,
                    onToggleAb = onToggleAbComparison
                )

                GlassStudioCard(theme = theme) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "BALANCE TONAL MAESTRO Y GANANCIA",
                            color = theme.silverDetailColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        DspSliderRow(
                            label = "Ganancia General EQ",
                            value = equalizerSettings.masterGainDb,
                            range = -12f..12f,
                            unit = "dB",
                            enabled = eqActive,
                            theme = theme,
                            onValueChange = onUpdateEqMasterGain
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RotaryKnob3D(
                                label = "Graves",
                                value = dspSettings.bassGainDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetBassGain
                            )
                            RotaryKnob3D(
                                label = "Medios",
                                value = dspSettings.midGainDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetMidGain
                            )
                            RotaryKnob3D(
                                label = "Agudos",
                                value = dspSettings.trebleGainDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetTrebleGain
                            )
                        }
                    }
                }

                when (eqViewMode) {
                    0 -> GraphicEqTab(
                        theme = theme,
                        bands = equalizerSettings.bands31,
                        labels = EqualizerSettings.FREQUENCY_LABELS_31,
                        enabled = eqActive,
                        is31BandMode = true,
                        capabilityReport = capabilityReport,
                        onBandChanged = onUpdateBand31,
                        onResetFlat = onResetEqFlat
                    )
                    1 -> GraphicEqTab(
                        theme = theme,
                        bands = equalizerSettings.bands10,
                        labels = EqualizerSettings.FREQUENCY_LABELS_10,
                        enabled = eqActive,
                        is31BandMode = false,
                        capabilityReport = capabilityReport,
                        onBandChanged = onUpdateBand10,
                        onResetFlat = onResetEqFlat
                    )
                    else -> ParametricEqTab(
                        theme = theme,
                        eqSettings = equalizerSettings,
                        dspMasterEnabled = dspActive,
                        onUpdateBand = onUpdateParametricBand,
                        onToggleBand = onToggleParametricBand
                    )
                }
            }

            // SUB-PESTAÑA 1: GRAVES Y SUBWOOFER (3 PANELES DEDICADOS)
            1 -> {
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && (dspSettings.bassBoostEnabled || dspSettings.subBassEnabled),
                    modifier = Modifier.testTag("dsp_bass_modes_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "MODO DE GRAVES Y SUB-BASS MÁXIMO",
                            color = theme.silverDetailColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BassMode.entries.forEach { mode ->
                                val selected = mode == bassMode && dspSettings.bassBoostEnabled
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) theme.primaryColor.copy(alpha = 0.25f) else theme.backgroundColor.copy(alpha = 0.88f))
                                        .border(1.2.dp, if (selected) theme.accentColor else theme.borderColor, RoundedCornerShape(12.dp))
                                        .clickable(enabled = dspActive) { onSelectBassMode(mode) }
                                        .padding(8.dp)
                                        .testTag("bass_mode_${mode.name.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        color = if (selected) theme.silverDetailColor else theme.textColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "+${mode.defaultBoostDb.toInt()} / Sub +${mode.defaultSubBassDb.toInt()} dB",
                                        color = theme.accentColor,
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Text(
                            text = bassMode.description,
                            color = theme.textSecondaryColor,
                            fontSize = 11.sp
                        )
                        GlowActionButton(
                            text = "Activar Sub-Bass Extremo (32 Hz)",
                            theme = theme,
                            onClick = {
                                if (dspActive) {
                                    onSelectBassMode(BassMode.EXTREME)
                                    onSetSubBass(true, 16.0f, 32f)
                                    onSetBassBoost(true, 20.0f, 36f)
                                    onSetBassPunch(9.5f)
                                }
                            },
                            isPrimary = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("dsp_max_subbass_button")
                        )
                    }
                }

                // Panel dedicado al Subwoofer profundo y pegada SPL
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.subBassEnabled,
                    modifier = Modifier.testTag("dsp_subwoofer_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "SUBWOOFER PROFUNDO Y PEGADA SPL",
                            color = theme.silverDetailColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        DspToggleRow(
                            label = "Sub-Bass Profundo (20–85 Hz)",
                            checked = dspSettings.subBassEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetSubBass(it, dspSettings.subBassBoostDb, dspSettings.subBassFreqHz) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RotaryKnob3D(
                                label = "Nivel Sub-Bass",
                                value = dspSettings.subBassBoostDb,
                                range = 0f..18f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive && dspSettings.subBassEnabled,
                                onValueChange = { onSetSubBass(dspSettings.subBassEnabled, it, dspSettings.subBassFreqHz) }
                            )
                            RotaryKnob3D(
                                label = "Frec. Sub-Bass",
                                value = dspSettings.subBassFreqHz,
                                range = 20f..85f,
                                unit = "Hz",
                                decimals = 0,
                                theme = theme,
                                enabled = dspActive && dspSettings.subBassEnabled,
                                onValueChange = { onSetSubBass(dspSettings.subBassEnabled, dspSettings.subBassBoostDb, it) }
                            )
                            RotaryKnob3D(
                                label = "Pegada (Punch)",
                                value = dspSettings.bassPunchLevel,
                                range = 0f..10f,
                                unit = "",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetBassPunch
                            )
                        }
                    }
                }

                // Panel dedicado a Bass Boost Hardware, Subsónico y Etapas de Ganancia
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.bassBoostEnabled,
                    modifier = Modifier.testTag("dsp_bass_hardware_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "BASS BOOST HARDWARE, SUBSÓNICO Y GANANCIA",
                            color = theme.silverDetailColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                        DspToggleRow(
                            label = "Bass Boost (Hardware + EQ)",
                            checked = dspSettings.bassBoostEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetBassBoost(it, dspSettings.bassBoostDb, dspSettings.bassBoostFreqHz) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RotaryKnob3D(
                                label = "Ganancia Bass",
                                value = dspSettings.bassBoostDb,
                                range = 0f..24f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive && dspSettings.bassBoostEnabled,
                                onValueChange = { onSetBassBoost(dspSettings.bassBoostEnabled, it, dspSettings.bassBoostFreqHz) }
                            )
                            RotaryKnob3D(
                                label = "Frec. Bass",
                                value = dspSettings.bassBoostFreqHz,
                                range = 30f..100f,
                                unit = "Hz",
                                decimals = 0,
                                theme = theme,
                                enabled = dspActive && dspSettings.bassBoostEnabled,
                                onValueChange = { onSetBassBoost(dspSettings.bassBoostEnabled, dspSettings.bassBoostDb, it) }
                            )
                        }

                        HorizontalDivider(color = theme.borderColor)

                        DspToggleRow(
                            label = "Filtro Subsónico Protector",
                            checked = dspSettings.subsonicEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetSubsonicFilter(it, dspSettings.subsonicFrequencyHz) }
                        )
                        DspSliderRow(
                            label = "Corte Subsónico (Protege conos)",
                            value = dspSettings.subsonicFrequencyHz,
                            range = 15f..50f,
                            unit = "Hz",
                            decimals = 0,
                            enabled = dspActive && dspSettings.subsonicEnabled,
                            theme = theme,
                            onValueChange = { onSetSubsonicFilter(dspSettings.subsonicEnabled, it) }
                        )

                        HorizontalDivider(color = theme.borderColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RotaryKnob3D(
                                label = "Preamplificador",
                                value = dspSettings.preampDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetPreampGain
                            )
                            RotaryKnob3D(
                                label = "Graves Maestro",
                                value = dspSettings.bassGainDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetBassGain
                            )
                            RotaryKnob3D(
                                label = "Salida Maestro",
                                value = dspSettings.masterGainDb,
                                range = -12f..12f,
                                unit = "dB",
                                theme = theme,
                                enabled = dspActive,
                                onValueChange = onSetMasterGain
                            )
                        }
                    }
                }
            }

            // SUB-PESTAÑA 2: FILTROS Y CROSSOVER (HPF Y LPF EN PANELES SEPARADOS)
            2 -> {
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.hpfEnabled,
                    modifier = Modifier.testTag("dsp_hpf_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("CROSSOVER PASA ALTOS (HPF)", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)

                        DspToggleRow(
                            label = "Filtro Pasa Altos (HPF)",
                            checked = dspSettings.hpfEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetFilterHpf(it, dspSettings.hpfFrequencyHz, dspSettings.hpfSlopeDb, dspSettings.hpfQ) }
                        )
                        DspSliderRow(
                            label = "Frecuencia Corte HPF",
                            value = dspSettings.hpfFrequencyHz,
                            range = 20f..250f,
                            unit = "Hz",
                            decimals = 0,
                            enabled = dspActive && dspSettings.hpfEnabled,
                            theme = theme,
                            onValueChange = { onSetFilterHpf(dspSettings.hpfEnabled, it, dspSettings.hpfSlopeDb, dspSettings.hpfQ) }
                        )
                        SlopeSelectorRow(
                            label = "Pendiente HPF",
                            selectedSlope = dspSettings.hpfSlopeDb,
                            slopes = slopeOptions,
                            enabled = dspActive && dspSettings.hpfEnabled,
                            theme = theme,
                            tagPrefix = "hpf_slope",
                            onSelectSlope = { onSetFilterHpf(dspSettings.hpfEnabled, dspSettings.hpfFrequencyHz, it, dspSettings.hpfQ) }
                        )
                        DspSliderRow(
                            label = "Factor Q (HPF)",
                            value = dspSettings.hpfQ,
                            range = 0.5f..2.0f,
                            unit = "Q",
                            decimals = 2,
                            enabled = dspActive && dspSettings.hpfEnabled,
                            theme = theme,
                            onValueChange = { onSetFilterHpf(dspSettings.hpfEnabled, dspSettings.hpfFrequencyHz, dspSettings.hpfSlopeDb, it) }
                        )
                    }
                }

                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.lpfEnabled,
                    modifier = Modifier.testTag("dsp_lpf_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("CROSSOVER PASA BAJOS (LPF)", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)

                        DspToggleRow(
                            label = "Filtro Pasa Bajos (LPF)",
                            checked = dspSettings.lpfEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetFilterLpf(it, dspSettings.lpfFrequencyHz, dspSettings.lpfSlopeDb, dspSettings.lpfQ) }
                        )
                        DspSliderRow(
                            label = "Frecuencia Corte LPF",
                            value = dspSettings.lpfFrequencyHz,
                            range = 1000f..20000f,
                            unit = "Hz",
                            decimals = 0,
                            enabled = dspActive && dspSettings.lpfEnabled,
                            theme = theme,
                            onValueChange = { onSetFilterLpf(dspSettings.lpfEnabled, it, dspSettings.lpfSlopeDb, dspSettings.lpfQ) }
                        )
                        SlopeSelectorRow(
                            label = "Pendiente LPF",
                            selectedSlope = dspSettings.lpfSlopeDb,
                            slopes = slopeOptions,
                            enabled = dspActive && dspSettings.lpfEnabled,
                            theme = theme,
                            tagPrefix = "lpf_slope",
                            onSelectSlope = { onSetFilterLpf(dspSettings.lpfEnabled, dspSettings.lpfFrequencyHz, it, dspSettings.lpfQ) }
                        )
                        DspSliderRow(
                            label = "Factor Q (LPF)",
                            value = dspSettings.lpfQ,
                            range = 0.5f..2.0f,
                            unit = "Q",
                            decimals = 2,
                            enabled = dspActive && dspSettings.lpfEnabled,
                            theme = theme,
                            onValueChange = { onSetFilterLpf(dspSettings.lpfEnabled, dspSettings.lpfFrequencyHz, dspSettings.lpfSlopeDb, it) }
                        )
                    }
                }
            }

            // SUB-PESTAÑA 3: PRESETS Y PERFILES LOCALES
            3 -> {
                AbQuickComparisonBar(
                    theme = theme,
                    slotA = abSlotA,
                    slotB = abSlotB,
                    activeSlot = activeAbSlot,
                    onCaptureSlot = onCaptureAbSlot,
                    onApplySlot = onApplyAbSlot,
                    onToggleAb = onToggleAbComparison
                )

                PresetsAndProfilesTab(
                    theme = theme,
                    presets = eqPresets,
                    activePresetName = equalizerSettings.activePresetName,
                    customProfiles = customProfiles,
                    onSelectPreset = onSelectPreset,
                    onDeletePreset = onDeletePreset,
                    onSaveSoundProfile = onSaveSoundProfile,
                    onApplySoundProfile = onApplySoundProfile,
                    onDeleteSoundProfile = onDeleteSoundProfile
                )
            }

            // SUB-PESTAÑA 4: ESTÉREO, LOUDNESS Y REALCE ARMÓNICO (PANELES SEPARADOS)
            4 -> {
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && (dspSettings.loudnessEnabled || dspSettings.stereoWidthPercent > 105f),
                    modifier = Modifier.testTag("dsp_stereo_stage_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ESCENA ESTÉREO, BALANCE Y LOUDNESS", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        DspSliderRow(
                            label = "Balance L / R",
                            value = dspSettings.balancePan,
                            range = -1f..1f,
                            unit = "",
                            decimals = 2,
                            enabled = dspActive,
                            theme = theme,
                            onValueChange = onSetBalancePan
                        )
                        DspSliderRow(
                            label = "Anchura Estéreo 3D (Virtualizer)",
                            value = dspSettings.stereoWidthPercent,
                            range = 0f..200f,
                            unit = "%",
                            decimals = 0,
                            enabled = dspActive,
                            theme = theme,
                            onValueChange = onSetStereoWidth
                        )
                        HorizontalDivider(color = theme.borderColor)
                        DspToggleRow(
                            label = "Loudness Inteligente",
                            checked = dspSettings.loudnessEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetLoudness(it, dspSettings.loudnessGainDb) }
                        )
                        DspSliderRow(
                            label = "Ganancia Loudness",
                            value = dspSettings.loudnessGainDb,
                            range = 0f..15f,
                            unit = "dB",
                            enabled = dspActive && dspSettings.loudnessEnabled,
                            theme = theme,
                            onValueChange = { onSetLoudness(dspSettings.loudnessEnabled, it) }
                        )
                    }
                }

                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && (dspSettings.hiResQualityEnabled || dspSettings.presenceEnabled || dspSettings.clarityEnabled || dspSettings.exciterEnabled),
                    modifier = Modifier.testTag("dsp_harmonic_enhancer_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("REALCE ARMÓNICO, PRESENCIA Y CLARIDAD", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        DspToggleRow(
                            label = "Modo Hi-Res Studio (Brillo y Detalle)",
                            checked = dspSettings.hiResQualityEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = onSetHiResQuality
                        )
                        DspSliderRow(
                            label = "Calidez de Tubos (Tube Warmth)",
                            value = dspSettings.tubeWarmthLevel,
                            range = 0f..10f,
                            unit = "",
                            enabled = dspActive,
                            theme = theme,
                            onValueChange = onSetTubeWarmth
                        )

                        HorizontalDivider(color = theme.borderColor)

                        DspToggleRow(
                            label = "Presencia Vocal",
                            checked = dspSettings.presenceEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetPresence(it, dspSettings.presenceLevel) }
                        )
                        if (dspSettings.presenceEnabled) {
                            DspSliderRow(
                                label = "Nivel Presencia Vocal",
                                value = dspSettings.presenceLevel,
                                range = 0f..10f,
                                unit = "",
                                enabled = dspActive,
                                theme = theme,
                                onValueChange = { onSetPresence(true, it) },
                                modifier = Modifier.testTag("presence_level_slider")
                            )
                        }

                        DspToggleRow(
                            label = "Claridad en Agudos",
                            checked = dspSettings.clarityEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetClarity(it, dspSettings.clarityLevel) }
                        )
                        if (dspSettings.clarityEnabled) {
                            DspSliderRow(
                                label = "Nivel Claridad",
                                value = dspSettings.clarityLevel,
                                range = 0f..10f,
                                unit = "",
                                enabled = dspActive,
                                theme = theme,
                                onValueChange = { onSetClarity(true, it) },
                                modifier = Modifier.testTag("clarity_level_slider")
                            )
                        }

                        DspToggleRow(
                            label = "Excitador Armónico",
                            checked = dspSettings.exciterEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = { onSetExciter(it, dspSettings.exciterLevel) }
                        )
                        if (dspSettings.exciterEnabled) {
                            DspSliderRow(
                                label = "Nivel Excitador Armónico",
                                value = dspSettings.exciterLevel,
                                range = 0f..10f,
                                unit = "",
                                enabled = dspActive,
                                theme = theme,
                                onValueChange = { onSetExciter(true, it) },
                                modifier = Modifier.testTag("exciter_level_slider")
                            )
                        }
                    }
                }
            }

            // SUB-PESTAÑA 5: DINÁMICA Y LIMITADOR ANTI-CLIPPING (PANELES SEPARADOS)
            else -> {
                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.compressorEnabled,
                    modifier = Modifier.testTag("dsp_compressor_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("COMPRESOR MULTIBANDA (MBC)", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        DspToggleRow(
                            label = "Activar Compresor Multibanda",
                            checked = dspSettings.compressorEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = onToggleCompressor
                        )
                        DspSliderRow(
                            label = "Umbral Compresor",
                            value = dspSettings.compressorThresholdDb,
                            range = -48f..0f,
                            unit = "dB",
                            enabled = dspActive && dspSettings.compressorEnabled,
                            theme = theme,
                            onValueChange = {
                                onSetCompressorParams(it, dspSettings.compressorRatio, dspSettings.compressorAttackMs, dspSettings.compressorReleaseMs)
                            }
                        )
                        DspSliderRow(
                            label = "Ratio",
                            value = dspSettings.compressorRatio,
                            range = 1f..20f,
                            unit = ":1",
                            enabled = dspActive && dspSettings.compressorEnabled,
                            theme = theme,
                            onValueChange = {
                                onSetCompressorParams(dspSettings.compressorThresholdDb, it, dspSettings.compressorAttackMs, dspSettings.compressorReleaseMs)
                            }
                        )
                        DspSliderRow(
                            label = "Ataque (Attack)",
                            value = dspSettings.compressorAttackMs,
                            range = 1f..100f,
                            unit = "ms",
                            decimals = 0,
                            enabled = dspActive && dspSettings.compressorEnabled,
                            theme = theme,
                            onValueChange = {
                                onSetCompressorParams(dspSettings.compressorThresholdDb, dspSettings.compressorRatio, it, dspSettings.compressorReleaseMs)
                            }
                        )
                        DspSliderRow(
                            label = "Recuperación (Release)",
                            value = dspSettings.compressorReleaseMs,
                            range = 15f..1000f,
                            unit = "ms",
                            decimals = 0,
                            enabled = dspActive && dspSettings.compressorEnabled,
                            theme = theme,
                            onValueChange = {
                                onSetCompressorParams(dspSettings.compressorThresholdDb, dspSettings.compressorRatio, dspSettings.compressorAttackMs, it)
                            }
                        )
                    }
                }

                GlassStudioCard(
                    theme = theme,
                    highlightBorder = dspActive && dspSettings.limiterEnabled,
                    modifier = Modifier.testTag("dsp_limiter_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("LIMITADOR ANTI-CLIPPING Y HEADROOM", color = theme.silverDetailColor, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        DspToggleRow(
                            label = "Limitador Anti-Clipping (Protección)",
                            checked = dspSettings.limiterEnabled,
                            enabled = dspActive,
                            theme = theme,
                            onCheckedChange = onToggleLimiter
                        )
                        DspSliderRow(
                            label = "Techo Limitador",
                            value = dspSettings.limiterCeilingDb,
                            range = -12f..-0.2f,
                            unit = "dB",
                            enabled = dspActive && dspSettings.limiterEnabled,
                            theme = theme,
                            onValueChange = onSetLimiterCeiling
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DspReadoutChip(
                                label = "BASS BOOST",
                                value = if (dspSettings.bassBoostEnabled) "+%.1f dB".format(dspSettings.bassBoostDb) else "OFF",
                                theme = theme,
                                modifier = Modifier.weight(1f)
                            )
                            DspReadoutChip(
                                label = "SUB-BASS",
                                value = if (dspSettings.subBassEnabled) "+%.1f dB".format(dspSettings.subBassBoostDb) else "OFF",
                                theme = theme,
                                modifier = Modifier.weight(1f)
                            )
                            DspReadoutChip(
                                label = "PROTECCIÓN",
                                value = if (dspSettings.limiterEnabled) "ACTIVA" else "LIBRE",
                                theme = theme,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun DspReadoutChip(
    label: String,
    value: String,
    theme: CarAudioThemeType,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(theme.backgroundColor.copy(alpha = 0.88f))
            .border(1.dp, theme.borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = label,
            color = theme.textSecondaryColor,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
        Text(
            text = value,
            color = theme.silverDetailColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

@Composable
private fun SlopeSelectorRow(
    label: String,
    selectedSlope: Int,
    slopes: List<Int>,
    enabled: Boolean,
    theme: CarAudioThemeType,
    tagPrefix: String,
    onSelectSlope: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = if (enabled) theme.textSecondaryColor else theme.textSecondaryColor.copy(alpha = 0.55f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slopes.forEach { slope ->
                val active = selectedSlope == slope
                FilterChip(
                    selected = active,
                    enabled = enabled,
                    onClick = { onSelectSlope(slope) },
                    label = {
                        Text(
                            text = "${slope} dB",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    border = BorderStroke(
                        1.dp,
                        if (active && enabled) theme.accentColor else theme.borderColor
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = theme.primaryColor,
                        selectedLabelColor = theme.onPrimaryColor,
                        containerColor = theme.backgroundColor.copy(alpha = 0.85f),
                        labelColor = theme.textColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("${tagPrefix}_$slope")
                )
            }
        }
    }
}

@Composable
private fun DspToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    theme: CarAudioThemeType,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (enabled) theme.textColor else theme.textSecondaryColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.silverDetailColor,
                checkedTrackColor = theme.primaryColor
            )
        )
    }
}
