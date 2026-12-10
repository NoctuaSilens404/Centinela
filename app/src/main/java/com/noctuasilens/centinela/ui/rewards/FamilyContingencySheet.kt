package com.noctuasilens.centinela.ui.rewards

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private val familyRules = listOf(
    "Palabra clave familiar contra estafas" to "Acuerden una palabra o pregunta secreta que solo conozca la familia. Si alguien llama pidiendo dinero urgente (incluso con voz clonada por IA), pidan la clave antes de actuar.",
    "PIN de verificación en WhatsApp" to "Activen la verificación en dos pasos (6 dígitos) en WhatsApp para toda la familia: evita el secuestro de cuentas por robo de código SMS.",
    "Regla de oro ante códigos y bancos" to "Ningún banco, familiar ni soporte técnico legítimo pedirá jamás un código que llegó por SMS ni instalar apps de control remoto.",
    "Contactos y números bancarios en papel" to "Tengan anotados fuera del teléfono los teléfonos de bloqueo de tarjetas y operadora móvil para actuar en menos de 5 minutos ante un robo.",
    "Revisión periódica de higiene digital" to "Una vez al mes, revisen juntos apps desconocidas, actualizaciones pendientes y copias de seguridad de fotos importantes."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyContingencySheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "MENTORÍA · NIVEL GRAN BÚHO",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = "Protocolo de Contingencia Familiar",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = "La ciberseguridad se multiplica cuando se comparte. Comparte estas 5 reglas clave con tu familia para prevenir estafas y emergencias digitales.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            HorizontalDivider(color = colors.surfaceBorder)

            familyRules.forEachIndexed { index, (title, body) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${index + 1}. $title",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = {
                    val shareText = buildString {
                        appendLine("PROTOCOLO FAMILIAR DE CIBERSEGURIDAD · Centinela (by Noctua Security)")
                        appendLine()
                        familyRules.forEachIndexed { idx, (t, b) ->
                            appendLine("${idx + 1}. $t: $b")
                            appendLine()
                        }
                        append("“La sabiduría es tu mejor defensa” · https://racostam4.github.io/Centinela/")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Protocolo Familiar de Seguridad Digital")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Compartir protocolo familiar"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.accentSurface,
                    contentColor = colors.accent
                )
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compartir guía con mi familia")
            }
        }
    }
}
