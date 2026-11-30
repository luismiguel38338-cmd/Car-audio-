package com.caraudiodsp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caraudiodsp.model.CarAudioThemeType

@Composable
fun PrivacyPolicyDialog(
    theme: CarAudioThemeType,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.cardColor,
        title = {
            Text(
                text = "Política de Privacidad y Uso de Datos",
                color = theme.textColor,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolicySection(
                    title = "1. Procesamiento 100% Local y Sin Cuentas",
                    body = "Car Audio DSP Pro funciona sin registro, sin cuentas en la nube, sin publicidad y sin rastreadores o analíticas externas. Todas tus curvas EQ (31B y 10B), perfiles por salida, snapshots A/B y ajustes permanecen exclusivamente en tu dispositivo.",
                    theme = theme
                )
                HorizontalDivider(color = theme.surfaceColor)
                PolicySection(
                    title = "2. Sesiones de Audio del Sistema (Android AudioFX)",
                    body = "La detección de reproducción y el control multimedia (Reproducir/Pausar, Siguiente, Anterior y Volumen) utilizan únicamente APIs oficiales de AudioManager y AudioPlaybackCallback. La aplicación no lee notificaciones privadas ni solicita permisos de escucha de notificaciones.",
                    theme = theme
                )
                HorizontalDivider(color = theme.surfaceColor)
                PolicySection(
                    title = "3. Micrófono RTA y Medidor SPL Relativo (Opcional)",
                    body = "El acceso al micrófono (RECORD_AUDIO) solo se solicita si activas el analizador acústico RTA. El audio se procesa en memoria en tiempo real para calcular espectro y SPL relativo no calibrado; nunca se graba ni se transmite fuera del teléfono.",
                    theme = theme
                )
                HorizontalDivider(color = theme.surfaceColor)
                PolicySection(
                    title = "4. Respaldo JSON Local (SAF)",
                    body = "Cuando exportas o importas tu configuración DSP, la aplicación utiliza el selector nativo de Android (Storage Access Framework) para leer o escribir el archivo JSON elegido por ti sin requerir permisos amplios de almacenamiento.",
                    theme = theme
                )
                HorizontalDivider(color = theme.surfaceColor)
                PolicySection(
                    title = "5. Comprobación Manual de Actualizaciones",
                    body = "Solo cuando pulsas 'Comprobar actualizaciones' en Ajustes se realiza una consulta HTTPS pública a GitHub Releases para verificar si existe una versión más reciente y abrir la descarga en tu navegador.",
                    theme = theme
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ENTENDIDO", color = theme.accentColor, fontWeight = FontWeight.Black)
            }
        }
    )
}

@Composable
private fun PolicySection(
    title: String,
    body: String,
    theme: CarAudioThemeType
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            color = theme.textColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            color = theme.textSecondaryColor,
            fontSize = 11.5.sp,
            lineHeight = 16.sp
        )
    }
}
