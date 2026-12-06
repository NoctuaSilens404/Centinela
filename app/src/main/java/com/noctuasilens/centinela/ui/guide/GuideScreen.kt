package com.noctuasilens.centinela.ui.guide

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private const val GITHUB_REPO_URL = "https://github.com/RacostaM4/Centinela"

private data class GuidePrinciple(
    val title: String,
    val body: String
)

private val principles = listOf(
    GuidePrinciple(
        title = "La seguridad es un hábito, no un producto",
        body = "Ninguna aplicación sustituye la comprensión de los riesgos. Centinela traduce conceptos técnicos en acciones concretas para tu dispositivo."
    ),
    GuidePrinciple(
        title = "Verificación real, no declaraciones",
        body = "En lugar de listas manuales, el motor audita directamente la configuración del sistema operativo Android mediante APIs nativas."
    ),
    GuidePrinciple(
        title = "Privacidad desde la base (100% On-Device)",
        body = "Tu dispositivo no envía telemetría ni diagnósticos a servidores externos. Toda la auditoría se ejecuta localmente."
    )
)

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Sabiduría Digital",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Principios de diseño y privacidad de Centinela.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        items(principles) { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "CENTINELA · BY NOCTUA SECURITY",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "La sabiduría es tu mejor defensa",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Desarrollado por René Omar Acosta · Noctua Security",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Versión 0.1.0-alpha · Auditoría local bajo licencia MIT.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { uriHandler.openUri(GITHUB_REPO_URL) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.accentSurface,
                        contentColor = colors.accent
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Más información en GitHub",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
