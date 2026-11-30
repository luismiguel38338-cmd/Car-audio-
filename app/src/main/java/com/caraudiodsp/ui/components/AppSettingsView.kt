package com.caraudiodsp.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.caraudiodsp.data.GitHubReleaseUpdateChecker
import com.caraudiodsp.model.AppUpdateCheckState
import com.caraudiodsp.model.AudioSessionTarget
import com.caraudiodsp.model.CarAudioThemeType
import com.caraudiodsp.model.DspCapabilityReport
import com.caraudiodsp.model.DspEngineStatus
import com.caraudiodsp.model.FaultSeverity
import com.caraudiodsp.model.OutputDeviceStatus
import com.caraudiodsp.model.OutputKind
import com.caraudiodsp.model.SystemFaultAlert
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppSettingsView(
    theme: CarAudioThemeType,
    liteVisuals: Boolean,
    onToggleLiteVisuals: (Boolean) -> Unit,
    keepScreenOn: Boolean,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onReplayIntro: () -> Unit,
    onResetDspDefaults: () -> Unit,
    outputDeviceStatus: OutputDeviceStatus,
    sessionTarget: AudioSessionTarget,
    capabilityReport: DspCapabilityReport,
    hasAudioPermission: Boolean,
    hasNotificationPermission: Boolean,
    faultAlerts: List<SystemFaultAlert>,
    onRequestNotificationPermission: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onClearFaults: () -> Unit,
    autoProfileByOutput: Boolean,
    onToggleAutoProfileByOutput: (Boolean) -> Unit,
    savedOutputProfileKinds: Set<OutputKind>,
    onSaveProfileForCurrentOutput: () -> Unit,
    onClearProfileForOutput: (OutputKind) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    backupStatusMessage: String?,
    onClearBackupStatus: () -> Unit,
    updateCheckState: AppUpdateCheckState,
    onCheckForUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showResetDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTutorialsDialog by remember { mutableStateOf(false) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(theme = theme, onDismiss = { showPrivacyDialog = false })
    }

    if (showTutorialsDialog) {
        Dialog(
            onDismissRequest = { showTutorialsDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = RoundedCornerShape(18.dp),
                color = theme.backgroundColor,
                border = BorderStroke(1.dp, theme.borderColor)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(theme.surfaceColor)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GUÍAS Y TUTORIALES DEL ESTUDIO",
                            color = theme.textColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        TextButton(onClick = { showTutorialsDialog = false }) {
                            Text("Cerrar", color = theme.accentColor, fontWeight = FontWeight.Bold)
                        }
                    }
                    TutorialCenterView(
                        theme = theme,
                        onReplayQuickGuide = {
                            showTutorialsDialog = false
                            onReplayIntro()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = theme.cardColor,
            title = { Text("Restablecer Laboratorio DSP", fontWeight = FontWeight.Bold, color = theme.textColor) },
            text = {
                Text(
                    "Esta acción regresará las 10 y 31 bandas, filtros y dinámica a valores planos (Flat).",
                    color = theme.textSecondaryColor
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDspDefaults()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = theme.onPrimaryColor)
                ) {
                    Text("Restablecer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancelar", color = theme.textSecondaryColor)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(14.dp)
            .testTag("app_settings_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Rendimiento y Pantalla
        GlassStudioCard(
            theme = theme,
            highlightBorder = true,
            modifier = Modifier.testTag("settings_performance_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.BatterySaver, contentDescription = null, tint = theme.accentColor)
                    Column {
                        Text(
                            text = "Rendimiento y Pantalla",
                            color = theme.textColor,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Fluidez visual y control de pantalla en vehículo",
                            color = theme.textSecondaryColor,
                            fontSize = 11.sp
                        )
                    }
                }

                SettingsToggleRow(
                    title = "Modo Ligero (Ahorro y Fluidez)",
                    subtitle = "Reduce brillo/animaciones intensivas para máxima fluidez y menor consumo",
                    checked = liteVisuals,
                    onCheckedChange = onToggleLiteVisuals,
                    theme = theme,
                    modifier = Modifier.testTag("settings_lite_visuals_switch")
                )

                SettingsToggleRow(
                    title = "Mantener Pantalla Encendida",
                    subtitle = "Evita que el teléfono se apague mientras está montado en el tablero",
                    checked = keepScreenOn,
                    onCheckedChange = onToggleKeepScreenOn,
                    theme = theme,
                    modifier = Modifier.testTag("settings_keep_screen_switch")
                )
            }
        }

        // 2. Diagnóstico de AudioFX y Permisos
        GlassStudioCard(
            theme = theme,
            modifier = Modifier.testTag("settings_diagnostics_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Headphones, contentDescription = null, tint = theme.accentColor)
                        Column {
                            Text("Diagnóstico AudioFX y Permisos", color = theme.textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(3.dp))
                            SmartStatusLedBadge(
                                status = when (capabilityReport.engineStatus) {
                                    DspEngineStatus.ACTIVE_EXTERNAL -> SmartLightStatus.ACTIVE_READY
                                    DspEngineStatus.LIMITED_FALLBACK -> SmartLightStatus.AVAILABLE
                                    DspEngineStatus.BYPASSED -> SmartLightStatus.DISABLED
                                },
                                text = capabilityReport.engineStatus.label,
                                theme = theme,
                                liteVisuals = liteVisuals
                            )
                        }
                    }
                    TextButton(
                        onClick = onRefreshDiagnostics,
                        modifier = Modifier.testTag("settings_refresh_diagnostics_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Revisar", color = theme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                DiagnosticStatusRow("Motor DSP", capabilityReport.engineSummary, theme)
                DiagnosticStatusRow("Sesión AudioFX", sessionTarget.label, theme)
                DiagnosticStatusRow("Salida Activa", "${outputDeviceStatus.label} (${outputDeviceStatus.kind.displayLabel})", theme)
                DiagnosticStatusRow("Anti Doble Proceso", if (capabilityReport.antiDoubleProcessingSafe) "Verificado y Seguro" else "Revisar", theme)

                val limitedOnDevice = mutableListOf<String>()
                if (!capabilityReport.dynamicsProcessingSupported) {
                    limitedOnDevice += "DynamicsProcessing 31B (requiere Android 9+)"
                }
                if (!capabilityReport.bassBoostSupported) {
                    limitedOnDevice += "BassBoost hardware"
                }
                if (!capabilityReport.virtualizerSupported) {
                    limitedOnDevice += "Anchura estéreo hardware"
                }
                DiagnosticStatusRow(
                    "Límites del Dispositivo",
                    if (limitedOnDevice.isEmpty()) {
                        "Sin limitaciones detectadas en este equipo"
                    } else {
                        "No disponible: ${limitedOnDevice.joinToString(" • ")}. " +
                            "Esas funciones quedan desactivadas o simuladas por software, no se aplican al audio real."
                    },
                    theme
                )
                DiagnosticStatusRow(
                    "Modo de Procesamiento",
                    if (capabilityReport.dynamicsProcessingActive) {
                        "Hardware (DynamicsProcessing) aplicado a la sesión activa"
                    } else if (capabilityReport.usingFallbackEqualizer) {
                        "Compatibilidad: ecualizador del sistema, limitado en bandas y sin crossover real"
                    } else {
                        "Sin efectos aplicados: abre una sesión de música o activa el DSP"
                    },
                    theme
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onRequestAudioPermission,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (hasAudioPermission) theme.accentColor.copy(alpha = 0.5f) else theme.clipAlertColor),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_perm_audio_button")
                    ) {
                        Icon(
                            imageVector = if (hasAudioPermission) Icons.Default.CheckCircle else Icons.Default.Mic,
                            contentDescription = null,
                            tint = if (hasAudioPermission) theme.accentColor else theme.clipAlertColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasAudioPermission) "Mic/RTA OK" else "Permiso Mic RTA",
                            color = theme.textColor,
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onRequestNotificationPermission,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (hasNotificationPermission) theme.accentColor.copy(alpha = 0.5f) else theme.clipAlertColor),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_perm_notif_button")
                    ) {
                        Icon(
                            imageVector = if (hasNotificationPermission) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (hasNotificationPermission) theme.accentColor else theme.clipAlertColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasNotificationPermission) "Alertas OK" else "Notificaciones",
                            color = theme.textColor,
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Perfiles Automáticos por Dispositivo de Salida
        GlassStudioCard(
            theme = theme,
            modifier = Modifier.testTag("settings_output_profiles_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsToggleRow(
                    title = "Perfiles Automáticos por Salida",
                    subtitle = "Carga tus ajustes guardados al cambiar entre Bluetooth, Cable/AUX, USB o Altavoz",
                    checked = autoProfileByOutput,
                    onCheckedChange = onToggleAutoProfileByOutput,
                    theme = theme,
                    modifier = Modifier.testTag("settings_auto_output_profile_switch")
                )

                OutlinedButton(
                    onClick = onSaveProfileForCurrentOutput,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_save_output_profile_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Guardar perfil actual para ${outputDeviceStatus.kind.displayLabel}",
                        color = theme.textColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (savedOutputProfileKinds.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        savedOutputProfileKinds.forEach { kind ->
                            FilterChip(
                                selected = kind == outputDeviceStatus.kind,
                                onClick = { onClearProfileForOutput(kind) },
                                label = { Text("${kind.displayLabel} ✕", fontSize = 10.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = theme.primaryColor,
                                    selectedLabelColor = theme.onPrimaryColor,
                                    containerColor = theme.backgroundColor,
                                    labelColor = theme.textColor
                                ),
                                modifier = Modifier.testTag("settings_saved_output_chip_${kind.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 4. Respaldo JSON Local (SAF)
        GlassStudioCard(
            theme = theme,
            modifier = Modifier.testTag("settings_backup_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = theme.accentColor)
                    Column {
                        Text("Respaldo JSON Local", color = theme.textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Exporta o importa tus curvas EQ, perfiles y ajustes sin cuentas", color = theme.textSecondaryColor, fontSize = 11.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlowActionButton(
                        text = "Exportar JSON",
                        theme = theme,
                        onClick = onExportJsonBackup,
                        isPrimary = true,
                        leadingIcon = {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_export_backup_button")
                    )
                    OutlinedButton(
                        onClick = onImportJsonBackup,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_import_backup_button")
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Importar JSON", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                if (!backupStatusMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = theme.backgroundColor,
                        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_backup_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = backupStatusMessage,
                                color = theme.accentColor,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onClearBackupStatus) {
                                Text("OK", color = theme.silverDetailColor, fontSize = 10.5.sp)
                            }
                        }
                    }
                }
            }
        }

        // 5. Actualizaciones vía GitHub Releases
        GlassStudioCard(
            theme = theme,
            modifier = Modifier.testTag("settings_updates_card")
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = theme.accentColor)
                        Column {
                            Text("Actualizaciones Oficiales", color = theme.textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Versión instalada: v${updateCheckState.currentVersion} • GitHub Releases", color = theme.textSecondaryColor, fontSize = 11.sp)
                        }
                    }
                }

                GlowActionButton(
                    text = if (updateCheckState.isChecking) "Comprobando..." else "Comprobar Actualizaciones",
                    theme = theme,
                    enabled = !updateCheckState.isChecking,
                    onClick = onCheckForUpdates,
                    isPrimary = false,
                    leadingIcon = {
                        if (updateCheckState.isChecking) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = theme.accentColor)
                        } else {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(17.dp))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_check_updates_button")
                )

                Text(
                    text = updateCheckState.statusMessage,
                    color = if (updateCheckState.errorMessage != null) theme.clipAlertColor else theme.accentColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )

                if (!updateCheckState.releaseNotes.isNullOrBlank()) {
                    Text(
                        text = updateCheckState.releaseNotes.take(260),
                        color = theme.textSecondaryColor,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    )
                }

                val targetUrl = updateCheckState.apkDownloadUrl ?: updateCheckState.releaseUrl
                if (!targetUrl.isNullOrBlank() || updateCheckState.updateAvailable) {
                    OutlinedButton(
                        onClick = {
                            val uri = Uri.parse(targetUrl ?: GitHubReleaseUpdateChecker.RELEASES_WEB_URL)
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (_: Throwable) {}
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_release_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (updateCheckState.apkDownloadUrl != null) "Descargar APK en Navegador" else "Abrir GitHub Releases",
                            color = theme.textColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 6. Guías, Privacidad, Acerca de y Restablecimiento
        GlassStudioCard(
            theme = theme,
            modifier = Modifier.testTag("settings_guides_privacy_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlowActionButton(
                    text = "Centro de Tutoriales (7 Guías DSP)",
                    theme = theme,
                    onClick = { showTutorialsDialog = true },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_tutorials_button")
                )

                OutlinedButton(
                    onClick = onReplayIntro,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, theme.borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_replay_intro_button")
                ) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ver Video de Bienvenida", color = theme.textColor, fontSize = 11.5.sp)
                }

                OutlinedButton(
                    onClick = { showPrivacyDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, theme.borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_privacy_button")
                ) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Política de Privacidad y Seguridad de Datos", color = theme.textColor, fontSize = 11.5.sp)
                }

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, theme.clipAlertColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_reset_flat_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = theme.clipAlertColor, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restablecer Laboratorio DSP a Plano (Flat)", color = theme.clipAlertColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = theme.borderColor)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Car Audio DSP Pro v6.7.0 • LM Produce — Producción de Luis Miguel",
                        color = theme.textSecondaryColor,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Registro de eventos de diagnóstico/clipping
        if (faultAlerts.isNotEmpty()) {
            GlassStudioCard(theme = theme) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("REGISTRO DE EVENTOS (${faultAlerts.size})", color = theme.textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                        TextButton(onClick = onClearFaults) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Limpiar eventos", tint = theme.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpiar", color = theme.accentColor, fontSize = 11.sp)
                        }
                    }
                    faultAlerts.take(6).forEach { alert ->
                        val sevColor = when (alert.severity) {
                            FaultSeverity.ERROR -> theme.errorColor
                            FaultSeverity.WARNING -> theme.clipAlertColor
                            FaultSeverity.INFO -> theme.accentColor
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (alert.severity == FaultSeverity.ERROR) Icons.Default.Error else Icons.Default.Warning,
                                contentDescription = null,
                                tint = sevColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Column {
                                Text("${alert.title} • ${timeFormatter.format(Date(alert.timestampMs))}", color = theme.textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(alert.message, color = theme.textSecondaryColor, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    theme: CarAudioThemeType,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = theme.textColor, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = theme.textSecondaryColor, fontSize = 10.5.sp, lineHeight = 14.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.primaryColor,
                checkedTrackColor = theme.accentColor.copy(alpha = 0.45f)
            )
        )
    }
}

@Composable
private fun DiagnosticStatusRow(label: String, value: String, theme: CarAudioThemeType) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(theme.backgroundColor)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = theme.textSecondaryColor, fontSize = 11.sp)
        Text(value, color = theme.textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
