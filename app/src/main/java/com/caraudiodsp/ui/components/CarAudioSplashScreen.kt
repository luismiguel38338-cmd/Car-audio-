package com.caraudiodsp.ui.components

import android.net.Uri
import android.view.TextureView
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.caraudiodsp.R
import com.caraudiodsp.model.CarAudioThemeType
import kotlinx.coroutines.delay

/**
 * Pantalla de bienvenida con video MP4 offline (~5 segundos) integrado localmente en res/raw,
 * sin dependencias de red y con salto inmediato o cierre automático al finalizar.
 */
@Composable
fun CarAudioSplashScreen(
    theme: CarAudioThemeType,
    onEnterApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestOnEnterApp by rememberUpdatedState(onEnterApp)
    var hasFinished by remember { mutableStateOf(false) }
    var progressFraction by remember { mutableFloatStateOf(0f) }

    val finishOnce = remember {
        {
            if (!hasFinished) {
                hasFinished = true
                latestOnEnterApp()
            }
        }
    }

    val exoPlayer = remember(context) {
        try {
            val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.welcome_dsp_intro}")
            ExoPlayer.Builder(context).build().apply {
                repeatMode = Player.REPEAT_MODE_OFF
                volume = 0f
                setMediaItem(MediaItem.fromUri(videoUri))
                prepare()
                playWhenReady = true
            }
        } catch (_: Throwable) {
            null
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    finishOnce()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                finishOnce()
            }
        }
        exoPlayer?.addListener(listener)
        onDispose {
            try {
                exoPlayer?.removeListener(listener)
                exoPlayer?.release()
            } catch (_: Throwable) {}
        }
    }

    // Barra de progreso morada (~5.0 s) + respaldo de seguridad (~5.4 s) para entornos sin decodificador HW
    LaunchedEffect(Unit) {
        val totalDurationMs = 5000L
        val stepMs = 50L
        var elapsed = 0L
        while (elapsed < totalDurationMs && !hasFinished) {
            delay(stepMs)
            elapsed += stepMs
            progressFraction = (elapsed.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
        }
        if (!hasFinished) {
            delay(400L)
            finishOnce()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF05040A))
            .testTag("audio_dsp_welcome_screen")
    ) {
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        exoPlayer.setVideoTextureView(this)
                    }
                },
                update = { textureView ->
                    exoPlayer.setVideoTextureView(textureView)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("welcome_video_surface")
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_car_audio_cockpit_1794912323387),
                contentDescription = "Car Audio DSP Pro",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Degradado sutil negro-morado para mantener legibilidad inferior y superior
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF05040A).copy(alpha = 0.55f),
                            Color.Transparent,
                            Color(0xFF05040A).copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabecera discreta con botón Saltar >= 48.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(theme.surfaceColor.copy(alpha = 0.82f))
                        .border(1.dp, theme.borderColor, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(theme.accentColor)
                    )
                    Text(
                        text = "CAR AUDIO DSP PRO",
                        color = theme.silverDetailColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp
                    )
                }

                OutlinedButton(
                    onClick = { finishOnce() },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = theme.surfaceColor.copy(alpha = 0.88f),
                        contentColor = theme.silverDetailColor
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_skip_welcome")
                ) {
                    Text(
                        text = "Saltar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Saltar bienvenida",
                        tint = theme.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Pie de pantalla con branding oficial y progreso de intro
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.surfaceColor.copy(alpha = 0.86f))
                        .border(1.dp, theme.borderColor, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_car_audio_pro_logo),
                        contentDescription = "Logo Car Audio DSP Pro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, theme.accentColor, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "POTENCIA TU MÚSICA",
                            color = theme.accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            text = "Car Audio DSP Pro • Studio 31B",
                            color = theme.textColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "LM Produce — Producción de Luis Miguel",
                            color = theme.textSecondaryColor,
                            fontSize = 11.sp
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = theme.primaryColor,
                    trackColor = theme.cardColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("welcome_progress_bar")
                )
            }
        }
    }
}
