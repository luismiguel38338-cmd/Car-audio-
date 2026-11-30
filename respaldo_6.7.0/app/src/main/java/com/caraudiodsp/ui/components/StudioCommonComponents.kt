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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caraudiodsp.model.AbSlot
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DspAbSnapshot
import com.caraudiodsp.model.ExternalSessionState
import com.caraudiodsp.model.OutputDeviceStatus

@Composable
fun MiniPlayerBar(
    externalSession: ExternalSessionState,
    outputDeviceStatus: OutputDeviceStatus,
    activePresetName: String,
    theme: CarAudioThemeType,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    sessionArtwork: Bitmap? = null,
    sourceAppIcon: Bitmap? = null,
    modifier: Modifier = Modifier
) {
    val isPlaying = externalSession.isPlaying || externalSession.isSystemMusicActive

    Surface(
        color = theme.surfaceColor.copy(alpha = 0.94f),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenPlayer() }
            .testTag("mini_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                theme.primaryColor.copy(alpha = if (isPlaying) 0.78f else 0.30f),
                                theme.silverDetailColor.copy(alpha = 0.28f),
                                theme.accentColor.copy(alpha = if (isPlaying) 0.78f else 0.30f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val artworkImage = remember(sessionArtwork) { sessionArtwork?.asImageBitmap() }
                val sourceIconImage = remember(sourceAppIcon) { sourceAppIcon?.asImageBitmap() }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardColor)
                        .border(1.dp, theme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        artworkImage != null -> {
                            Image(
                                bitmap = artworkImage,
                                contentDescription = externalSession.trackTitle ?: "Carátula de canción",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        sourceIconImage != null -> {
                            Image(
                                bitmap = sourceIconImage,
                                contentDescription = externalSession.sourceDisplayName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Sesión de audio activa",
                                tint = theme.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = externalSession.trackTitle
                            ?: if (isPlaying) "Reproducción Activa en Sistema" else "Sesión del Sistema",
                        color = theme.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = externalSession.artistName
                            ?: "${outputDeviceStatus.label} • $activePresetName",
                        color = theme.textSecondaryColor,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    theme.primaryColor.copy(alpha = 0.34f),
                                    theme.accentColor.copy(alpha = 0.20f)
                                )
                            )
                        )
                        .border(1.dp, theme.accentColor.copy(alpha = 0.65f), CircleShape)
                        .testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar o alternar" else "Reproducir o alternar",
                        tint = theme.silverDetailColor
                    )
                }
                IconButton(
                    onClick = onNextTrack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_player_next")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Siguiente canción",
                        tint = theme.textColor
                    )
                }
            }
        }
    }
}

@Composable
fun DspSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    enabled: Boolean,
    theme: CarAudioThemeType,
    decimals: Int = 1,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = if (enabled) theme.textColor else theme.textSecondaryColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = theme.backgroundColor.copy(alpha = 0.92f),
                border = BorderStroke(
                    0.8.dp,
                    if (enabled) theme.primaryColor.copy(alpha = 0.55f) else theme.borderColor
                )
            ) {
                val formatted = if (decimals == 0) {
                    "${value.toInt()} $unit"
                } else {
                    "%.${decimals}f %s".format(value, unit)
                }
                Text(
                    text = formatted.trim(),
                    color = if (enabled) theme.silverDetailColor else theme.textSecondaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = theme.silverDetailColor,
                activeTrackColor = theme.primaryColor,
                inactiveTrackColor = theme.cardColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
        )
    }
}

fun formatDurationSeconds(sec: Int): String {
    val s = sec.coerceAtLeast(0)
    val mins = s / 60
    val rem = s % 60
    return "%d:%02d".format(mins, rem)
}

fun formatMinutesSecondsClock(totalSec: Int): String {
    val s = totalSec.coerceAtLeast(0)
    val hrs = s / 3600
    val mins = (s % 3600) / 60
    val rem = s % 60
    return if (hrs > 0) "%d:%02d:%02d".format(hrs, mins, rem) else "%d:%02d".format(mins, rem)
}

@Composable
fun AbQuickComparisonBar(
    theme: CarAudioThemeType,
    slotA: DspAbSnapshot?,
    slotB: DspAbSnapshot?,
    activeSlot: AbSlot?,
    onCaptureSlot: (AbSlot) -> Unit,
    onApplySlot: (AbSlot) -> Unit,
    onToggleAb: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassStudioCard(
        theme = theme,
        highlightBorder = activeSlot != null,
        modifier = modifier.testTag("ab_comparison_bar")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = "Comparación A/B",
                        tint = theme.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Comparador A / B",
                        color = theme.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = when (activeSlot) {
                        AbSlot.A -> "Activo: A"
                        AbSlot.B -> "Activo: B"
                        null -> "Sin captura"
                    },
                    color = theme.accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val isA = activeSlot == AbSlot.A
                val isB = activeSlot == AbSlot.B

                OutlinedButton(
                    onClick = { if (slotA != null) onApplySlot(AbSlot.A) else onCaptureSlot(AbSlot.A) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isA) theme.accentColor else theme.cardColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ab_apply_a_button")
                ) {
                    Text(
                        text = if (slotA != null) "Usar A" else "Guardar A",
                        color = if (isA) theme.accentColor else theme.textColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = { if (slotB != null) onApplySlot(AbSlot.B) else onCaptureSlot(AbSlot.B) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isB) theme.accentColor else theme.cardColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ab_apply_b_button")
                ) {
                    Text(
                        text = if (slotB != null) "Usar B" else "Guardar B",
                        color = if (isB) theme.accentColor else theme.textColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onToggleAb,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.primaryColor,
                        contentColor = theme.onPrimaryColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ab_swap_button")
                ) {
                    Text(
                        text = "A ↔ B",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Guardar actual en:",
                    color = theme.textSecondaryColor,
                    fontSize = 10.5.sp
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.backgroundColor)
                        .border(1.dp, theme.borderColor, RoundedCornerShape(10.dp))
                        .clickable { onCaptureSlot(AbSlot.A) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("ab_capture_a_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Fijar A", color = theme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.backgroundColor)
                        .border(1.dp, theme.borderColor, RoundedCornerShape(10.dp))
                        .clickable { onCaptureSlot(AbSlot.B) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("ab_capture_b_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Fijar B", color = theme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryNotice(
    theme: CarAudioThemeType,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    GlassStudioCard(
        theme = theme,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = theme.textColor, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = theme.textSecondaryColor, fontSize = 11.5.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
fun GlassStudioCard(
    theme: CarAudioThemeType,
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    content: @Composable () -> Unit
) {
    val borderBrush = Brush.linearGradient(
        listOf(
            theme.silverDetailColor.copy(alpha = if (highlightBorder) 0.48f else 0.16f),
            theme.primaryColor.copy(alpha = if (highlightBorder) 0.85f else 0.34f),
            theme.accentColor.copy(alpha = if (highlightBorder) 0.72f else 0.24f)
        )
    )
    val glassBg = Brush.verticalGradient(
        listOf(
            theme.cardColor.copy(alpha = 0.76f),
            theme.surfaceColor.copy(alpha = 0.90f),
            theme.backgroundColor.copy(alpha = 0.96f)
        )
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderBrush, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(glassBg)
        ) {
            content()
        }
    }
}

@Composable
fun BrandFooterBadge(
    theme: CarAudioThemeType,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = theme.surfaceColor.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, theme.borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CAR AUDIO DSP PRO • POTENCIA TU MÚSICA",
                    color = theme.primaryColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp
                )
                Text(
                    text = "LM Produce — Producción de Luis Miguel",
                    color = theme.textSecondaryColor,
                    fontSize = 10.sp
                )
            }
            Text(
                text = "v6.7.0",
                color = theme.accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

fun formatStorageBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> "%.2f GB".format(gb)
        mb >= 1.0 -> "%.1f MB".format(mb)
        else -> "%.0f KB".format(kb.coerceAtLeast(1.0))
    }
}
