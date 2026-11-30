package com.caraudiodsp.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caraudiodsp.R
import com.caraudiodsp.model.AudioSessionTarget
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.ExternalSessionState
import com.caraudiodsp.model.OutputDeviceStatus

@Composable
fun PlayerView(
    theme: CarAudioThemeType,
    externalSession: ExternalSessionState,
    sessionTarget: AudioSessionTarget,
    outputDeviceStatus: OutputDeviceStatus,
    volumeLevel: Float,
    bassEnergy: Float,
    midEnergy: Float,
    trebleEnergy: Float,
    liteVisuals: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRefreshSession: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onLaunchMusicApp: () -> Unit,
    onOpenDsp: () -> Unit,
    onOpenVisualizer: () -> Unit,
    sessionArtwork: Bitmap? = null,
    sourceAppIcon: Bitmap? = null,
    modifier: Modifier = Modifier
) {
    val isSystemActive = externalSession.isPlaying || externalSession.isSystemMusicActive
    val artworkBitmap = remember(sessionArtwork) { sessionArtwork?.asImageBitmap() }
    val appIconBitmap = remember(sourceAppIcon) { sourceAppIcon?.asImageBitmap() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
            .testTag("music_player_view"),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "player_head_unit_card") {
            GlassStudioCard(
                theme = theme,
                highlightBorder = isSystemActive
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Salida activa, tipo de sesión y botón refrescar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.backgroundColor.copy(alpha = 0.88f))
                                .border(0.8.dp, theme.borderColor, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Headphones, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(15.dp))
                            Text(
                                text = "${outputDeviceStatus.label} • ${sessionTarget.label}",
                                color = theme.silverDetailColor,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = onRefreshSession,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(theme.backgroundColor.copy(alpha = 0.85f))
                                .border(1.dp, theme.borderColor, CircleShape)
                                .testTag("player_refresh_session_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar sesión de audio",
                                tint = theme.accentColor
                            )
                        }
                    }

                    // Emblema visual central Negro y Morado (nunca inventa carátulas externas)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .then(
                                if (!liteVisuals) {
                                    Modifier.drawBehind {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    theme.primaryColor.copy(alpha = if (isSystemActive) 0.44f else 0.18f),
                                                    theme.accentColor.copy(alpha = if (isSystemActive) 0.16f else 0.05f),
                                                    Color.Transparent
                                                )
                                            ),
                                            radius = size.maxDimension * 0.74f
                                        )
                                    }
                                } else Modifier
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            theme.cardColor,
                                            theme.surfaceColor,
                                            theme.backgroundColor
                                        )
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            theme.silverDetailColor.copy(alpha = 0.55f),
                                            theme.primaryColor,
                                            theme.accentColor
                                        )
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(164.dp)
                                    .clip(CircleShape)
                                    .background(theme.backgroundColor)
                                    .border(
                                        1.5.dp,
                                        if (isSystemActive) theme.accentColor.copy(alpha = 0.78f) else theme.borderColor,
                                        CircleShape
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
                                                .clip(CircleShape)
                                                .testTag("player_session_artwork_image")
                                        )
                                    }
                                    appIconBitmap != null -> {
                                        Image(
                                            bitmap = appIconBitmap,
                                            contentDescription = externalSession.sourceDisplayName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(104.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .testTag("player_source_app_icon")
                                        )
                                    }
                                    else -> {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_car_audio_pro_logo),
                                            contentDescription = "Emblema Car Audio DSP Pro",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(148.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                            }
                            if (artworkBitmap != null && appIconBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(14.dp)
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(theme.backgroundColor.copy(alpha = 0.94f))
                                        .border(1.2.dp, theme.accentColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = appIconBitmap,
                                        contentDescription = externalSession.sourceDisplayName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    // Información honesta de la sesión detectada
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = externalSession.trackTitle
                                ?: if (isSystemActive) "Sesión Activa en Sistema" else "Sin Reproducción Activa",
                            color = theme.textColor,
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(externalSession.artistName ?: externalSession.sourceDisplayName)
                                if (!externalSession.albumName.isNullOrBlank()) {
                                    append(" • ")
                                    append(externalSession.albumName)
                                }
                            },
                            color = theme.accentColor,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sessionDetail = buildString {
                            if (externalSession.audioSessionId > 0) {
                                append("AudioSession #${externalSession.audioSessionId}")
                            } else {
                                append("Mezcla Global del Sistema")
                            }
                            if (externalSession.activeStreamsCount > 0) {
                                append(" • ${externalSession.activeStreamsCount} flujo(s)")
                            }
                        }
                        Text(
                            text = sessionDetail,
                            color = theme.textSecondaryColor,
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        if (artworkBitmap == null && externalSession.isMetadataRestrictedByPolicy) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = theme.backgroundColor.copy(alpha = 0.88f),
                                border = BorderStroke(0.8.dp, theme.borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "Android restringe carátulas externas sin lectura de notificaciones; activa 'Estado de transmisión' en Spotify o reproductores compatibles si tu app lo soporta.",
                                    color = theme.textSecondaryColor,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.5.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    StudioSignalIndicatorBar(
                        isAudioPlaying = isSystemActive,
                        bassEnergy = bassEnergy,
                        midEnergy = midEnergy,
                        trebleEnergy = trebleEnergy,
                        theme = theme,
                        liteVisuals = liteVisuals,
                        title = "SEÑAL EN VIVO",
                        showMiniBars = !liteVisuals,
                        modifier = Modifier.testTag("player_signal_indicator_bar")
                    )

                    // Controles de transporte estándar del sistema (>= 48dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(theme.backgroundColor.copy(alpha = 0.88f))
                                .border(1.dp, theme.borderColor, CircleShape)
                                .testTag("player_prev_button")
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = theme.silverDetailColor, modifier = Modifier.size(30.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            theme.primaryColor,
                                            theme.accentColor
                                        )
                                    )
                                )
                                .border(
                                    1.6.dp,
                                    theme.silverDetailColor.copy(alpha = 0.65f),
                                    CircleShape
                                )
                                .clickable { onPlayPause() }
                                .testTag("player_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSystemActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isSystemActive) "Pausar o alternar" else "Reproducir o alternar",
                                tint = theme.onPrimaryColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(theme.backgroundColor.copy(alpha = 0.88f))
                                .border(1.dp, theme.borderColor, CircleShape)
                                .testTag("player_next_button")
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = theme.silverDetailColor, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }

        // Panel dedicado para control de volumen multimedia y accesos rápidos de estudio
        item(key = "player_volume_actions_card") {
            GlassStudioCard(
                theme = theme,
                modifier = Modifier.testTag("player_volume_actions_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CONTROL DE VOLUMEN Y ACCESOS",
                        color = theme.silverDetailColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )

                    // Volumen multimedia STREAM_MUSIC con botones de paso rápido (-10% / +10%)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.backgroundColor.copy(alpha = 0.90f))
                            .border(1.dp, theme.borderColor, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volumen Multimedia", tint = theme.accentColor, modifier = Modifier.size(18.dp))
                                Text("Volumen Multimedia (Sistema)", color = theme.textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                text = "${(volumeLevel * 100).toInt()}%",
                                color = theme.accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { onVolumeChange((volumeLevel - 0.1f).coerceIn(0f, 1f)) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(theme.surfaceColor)
                                    .border(1.dp, theme.borderColor, CircleShape)
                                    .testTag("player_volume_down_button")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Bajar volumen", tint = theme.silverDetailColor, modifier = Modifier.size(18.dp))
                            }
                            Slider(
                                value = volumeLevel.coerceIn(0f, 1f),
                                onValueChange = onVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = theme.silverDetailColor,
                                    activeTrackColor = theme.primaryColor,
                                    inactiveTrackColor = theme.cardColor
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .testTag("player_volume_slider")
                            )
                            IconButton(
                                onClick = { onVolumeChange((volumeLevel + 0.1f).coerceIn(0f, 1f)) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(theme.surfaceColor)
                                    .border(1.dp, theme.borderColor, CircleShape)
                                    .testTag("player_volume_up_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Subir volumen", tint = theme.silverDetailColor, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Acciones directas
                    GlowActionButton(
                        text = "Abrir App de Música del Teléfono",
                        theme = theme,
                        onClick = onLaunchMusicApp,
                        isPrimary = true,
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("player_launch_music_app_button")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenDsp,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("player_open_dsp_button")
                        ) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Procesador DSP", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenVisualizer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, theme.borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("player_open_visualizer_button")
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visualizador", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
