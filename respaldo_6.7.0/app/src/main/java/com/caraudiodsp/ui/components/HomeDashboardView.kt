package com.caraudiodsp.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caraudiodsp.R
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DspCapabilityReport
import com.caraudiodsp.model.DspEngineStatus
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqPresetCatalog
import com.caraudiodsp.model.EqPresetItem
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.ExternalSessionState
import com.caraudiodsp.model.OutputDeviceStatus

@Composable
fun HomeDashboardView(
    theme: CarAudioThemeType,
    dspSettings: DspSettings,
    equalizerSettings: EqualizerSettings,
    capabilityReport: DspCapabilityReport,
    externalSession: ExternalSessionState,
    outputDeviceStatus: OutputDeviceStatus,
    bassMode: BassMode = BassMode.NORMAL,
    presets: List<EqPresetItem> = EqPresetCatalog.presets,
    bassEnergy: Float = 0.2f,
    midEnergy: Float = 0.2f,
    trebleEnergy: Float = 0.2f,
    liteVisuals: Boolean = false,
    onNavigateSection: (AppSection) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onLaunchMusicApp: () -> Unit,
    onSelectBassMode: (BassMode) -> Unit,
    onSelectPreset: (EqPresetItem) -> Unit,
    onToggleDspMaster: () -> Unit = {},
    sessionArtwork: Bitmap? = null,
    sourceAppIcon: Bitmap? = null,
    modifier: Modifier = Modifier
) {
    val isSystemPlaying = externalSession.isPlaying || externalSession.isSystemMusicActive
    val artworkBitmap = remember(sessionArtwork) { sessionArtwork?.asImageBitmap() }
    val appIconBitmap = remember(sourceAppIcon) { sourceAppIcon?.asImageBitmap() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
            .testTag("home_dashboard_view"),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Consola de Estado de Audio, Dispositivo de Salida y Motor DSP
        item(key = "home_status_header") {
            GlassStudioCard(
                theme = theme,
                highlightBorder = dspSettings.dspMasterEnabled
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_car_audio_pro_logo),
                                contentDescription = "Car Audio DSP Pro",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.6.dp,
                                        Brush.linearGradient(
                                            listOf(theme.silverDetailColor, theme.primaryColor, theme.accentColor)
                                        ),
                                        CircleShape
                                    )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Car Audio DSP Pro",
                                    color = theme.silverDetailColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Headphones,
                                        contentDescription = null,
                                        tint = theme.accentColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = outputDeviceStatus.label,
                                        color = theme.accentColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val engineLight = when (capabilityReport.engineStatus) {
                                DspEngineStatus.ACTIVE_EXTERNAL -> SmartLightStatus.ACTIVE_READY
                                DspEngineStatus.LIMITED_FALLBACK -> SmartLightStatus.AVAILABLE
                                DspEngineStatus.BYPASSED -> SmartLightStatus.DISABLED
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onToggleDspMaster() }
                                    .testTag("home_dsp_power_pill")
                            ) {
                                SmartStatusLedBadge(
                                    status = engineLight,
                                    text = capabilityReport.engineStatus.badgeText,
                                    theme = theme,
                                    liteVisuals = liteVisuals,
                                    pulse = isSystemPlaying
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.backgroundColor.copy(alpha = 0.92f))
                                    .border(
                                        1.dp,
                                        if (dspSettings.dspMasterEnabled) theme.accentColor.copy(alpha = 0.65f) else theme.borderColor,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onNavigateSection(AppSection.DSP) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("home_preset_chip")
                            ) {
                                Text(
                                    text = if (dspSettings.dspMasterEnabled) equalizerSettings.activePresetName else "DSP en bypass",
                                    color = if (dspSettings.dspMasterEnabled) theme.accentColor else theme.textSecondaryColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Tira de telemetría rápida automotriz (Salida • Graves • Limitador/Preamp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeTelemetryCell(
                            label = "SALIDA",
                            value = outputDeviceStatus.kind.displayLabel,
                            highlight = true,
                            theme = theme,
                            modifier = Modifier.weight(1f)
                        )
                        HomeTelemetryCell(
                            label = "BASS MODE",
                            value = if (dspSettings.bassBoostEnabled) bassMode.label else "Apagado",
                            highlight = dspSettings.dspMasterEnabled && dspSettings.bassBoostEnabled,
                            theme = theme,
                            modifier = Modifier.weight(1f)
                        )
                        HomeTelemetryCell(
                            label = "LIMITADOR",
                            value = if (dspSettings.limiterEnabled) {
                                "%.1f dB".format(dspSettings.limiterCeilingDb)
                            } else {
                                "Libre"
                            },
                            highlight = dspSettings.dspMasterEnabled && dspSettings.limiterEnabled,
                            theme = theme,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Sesión Musical Activa del Sistema (Sin inventar datos)
        item(key = "home_system_session_card") {
            GlassStudioCard(
                theme = theme,
                highlightBorder = isSystemPlaying,
                modifier = Modifier.testTag("home_system_session_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(theme.cardColor, theme.surfaceColor)
                                    )
                                )
                                .border(
                                    1.2.dp,
                                    if (isSystemPlaying) theme.accentColor else theme.borderColor,
                                    RoundedCornerShape(15.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                artworkBitmap != null -> {
                                    Image(
                                        bitmap = artworkBitmap,
                                        contentDescription = externalSession.trackTitle ?: "Carátula de canción",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("home_session_artwork_image")
                                    )
                                }
                                appIconBitmap != null -> {
                                    Image(
                                        bitmap = appIconBitmap,
                                        contentDescription = externalSession.sourceDisplayName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = "Sesión de audio",
                                        tint = if (isSystemPlaying) theme.accentColor else theme.textSecondaryColor,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSystemPlaying) "SESIÓN MUSICAL ACTIVA" else "EN ESPERA DE AUDIO",
                                color = theme.accentColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = externalSession.trackTitle
                                    ?: if (isSystemPlaying) "Audio del Sistema en Reproducción" else "Inicia tu app de música",
                                color = theme.textColor,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = externalSession.artistName
                                    ?: "${externalSession.sourceDisplayName} • ${outputDeviceStatus.kind.displayLabel}",
                                color = theme.textSecondaryColor,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            GlowActionButton(
                                text = "Reproductor",
                                theme = theme,
                                onClick = { onNavigateSection(AppSection.PLAYER) },
                                isPrimary = true,
                                leadingIcon = {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_open_player_button")
                            )
                            OutlinedButton(
                                onClick = onLaunchMusicApp,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, theme.borderColor),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_launch_music_app_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "App Música",
                                    color = theme.textColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onPreviousTrack, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = theme.silverDetailColor)
                            }
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(theme.primaryColor, theme.accentColor)
                                        )
                                    )
                                    .border(1.dp, theme.silverDetailColor.copy(alpha = 0.5f), CircleShape)
                                    .testTag("home_quick_play_pause")
                            ) {
                                Icon(
                                    imageVector = if (isSystemPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isSystemPlaying) "Pausar o alternar" else "Reproducir o alternar",
                                    tint = theme.onPrimaryColor
                                )
                            }
                            IconButton(onClick = onNextTrack, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = theme.silverDetailColor)
                            }
                        }
                    }

                    StudioSignalIndicatorBar(
                        isAudioPlaying = isSystemPlaying,
                        bassEnergy = bassEnergy,
                        midEnergy = midEnergy,
                        trebleEnergy = trebleEnergy,
                        theme = theme,
                        liteVisuals = liteVisuals,
                        title = "ESPECTRO DE SALIDA EN VIVO",
                        showMiniBars = !liteVisuals
                    )
                }
            }
        }

        // 3. Modos Rápidos de Graves y Presets DSP
        item(key = "home_quick_sound_deck") {
            GlassStudioCard(theme = theme, highlightBorder = dspSettings.bassBoostEnabled) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ecualizador y Graves Rápidos",
                            color = theme.silverDetailColor,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { onNavigateSection(AppSection.DSP) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Abrir DSP", color = theme.accentColor, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BassMode.entries.forEach { mode ->
                            val selected = mode == bassMode && dspSettings.bassBoostEnabled
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) theme.primaryColor.copy(alpha = 0.25f)
                                        else theme.backgroundColor.copy(alpha = 0.85f)
                                    )
                                    .border(
                                        width = if (selected) 1.2.dp else 1.dp,
                                        color = if (selected) theme.accentColor else theme.borderColor,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectBassMode(mode) }
                                    .padding(vertical = 8.dp)
                                    .testTag("home_bass_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    color = if (selected) theme.silverDetailColor else theme.textColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.take(8).forEach { preset ->
                            val active = equalizerSettings.activePresetName.equals(preset.name, ignoreCase = true)
                            FilterChip(
                                selected = active,
                                onClick = { onSelectPreset(preset) },
                                label = {
                                    Text(
                                        text = preset.name,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (active) theme.silverDetailColor.copy(alpha = 0.45f) else theme.borderColor
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = theme.primaryColor,
                                    selectedLabelColor = theme.onPrimaryColor,
                                    containerColor = theme.backgroundColor.copy(alpha = 0.85f),
                                    labelColor = theme.textColor
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Accesos Rápidos a las 5 Secciones
        item(key = "home_primary_shortcuts") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Accesos del Estudio",
                    color = theme.silverDetailColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeFeatureCard(
                        title = "Reproductor",
                        subtitle = "Sesión y volumen",
                        icon = Icons.Default.PlayCircle,
                        highlightColor = theme.accentColor,
                        theme = theme,
                        onClick = { onNavigateSection(AppSection.PLAYER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_player")
                    )
                    HomeFeatureCard(
                        title = "Procesador DSP",
                        subtitle = "${equalizerSettings.activePresetName} • 31B",
                        icon = Icons.Default.Equalizer,
                        highlightColor = theme.primaryColor,
                        theme = theme,
                        onClick = { onNavigateSection(AppSection.DSP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_dsp")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeFeatureCard(
                        title = "Visualizador",
                        subtitle = "Cabina 3D y RTA",
                        icon = Icons.Default.GraphicEq,
                        highlightColor = theme.primaryColor,
                        theme = theme,
                        onClick = { onNavigateSection(AppSection.VISUALIZER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_visualizer")
                    )
                    HomeFeatureCard(
                        title = "Ajustes",
                        subtitle = "Respaldo y Guías",
                        icon = Icons.Default.Settings,
                        highlightColor = theme.accentColor,
                        theme = theme,
                        onClick = { onNavigateSection(AppSection.SETTINGS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_settings")
                    )
                }
            }
        }

        // 5. Información útil sobre compatibilidad real de Android AudioFX
        item(key = "home_compatibility_info") {
            GlassStudioCard(theme = theme) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Estado de Procesamiento AudioFX",
                        color = theme.silverDetailColor,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = capabilityReport.engineSummary,
                        color = theme.textSecondaryColor,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item(key = "home_brand_footer") {
            BrandFooterBadge(theme = theme)
        }
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    highlightColor: Color,
    theme: CarAudioThemeType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassStudioCard(
        theme = theme,
        modifier = modifier
            .heightIn(min = 84.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(highlightColor.copy(alpha = 0.16f))
                    .border(1.dp, highlightColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = highlightColor, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = theme.textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = theme.textSecondaryColor,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeTelemetryCell(
    label: String,
    value: String,
    highlight: Boolean,
    theme: CarAudioThemeType,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(theme.backgroundColor.copy(alpha = 0.88f))
            .border(
                width = 1.dp,
                color = if (highlight) theme.primaryColor.copy(alpha = 0.45f) else theme.borderColor,
                shape = RoundedCornerShape(11.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = theme.textSecondaryColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
        Text(
            text = value,
            color = if (highlight) theme.silverDetailColor else theme.textSecondaryColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
