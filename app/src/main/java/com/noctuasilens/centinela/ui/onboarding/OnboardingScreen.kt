package com.noctuasilens.centinela.ui.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.ranks.components.RankEmblem
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private data class OnboardingPage(
    val kicker: String,
    val title: String,
    val body: String
)

private val onboardingPages = listOf(
    OnboardingPage(
        kicker = "VERIFICACIÓN REAL",
        title = "Auditoría nativa de tu Android",
        body = "Centinela no confía en listas manuales. Inspecciona directamente la configuración real de tu sistema operativo y te explica paso a paso cómo fortalecer cada punto."
    ),
    OnboardingPage(
        kicker = "100% ON-DEVICE",
        title = "Sin Internet, sin cuentas, sin telemetría",
        body = "Esta aplicación no solicita permiso de red ni se conecta a servidores externos. Todo diagnóstico, récord y herramienta del Arsenal ocurre exclusivamente dentro de tu teléfono."
    ),
    OnboardingPage(
        kicker = "PROGRESIÓN Y ARSENAL",
        title = "Evoluciona de Polluelo a Gran Búho",
        body = "Supera verificaciones reales para subir de rango, medir tu posición mundial en higiene digital y desbloquear temas Pro, tarjetas compartibles y herramientas de privacidad offline."
    )
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    var pageIndex by remember { mutableIntStateOf(0) }
    val isLastPage = pageIndex == onboardingPages.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CENTINELA",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = colors.accent
            )

            TextButton(onClick = onFinish) {
                Text(
                    text = "Omitir",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textMuted
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Crossfade(
            targetState = pageIndex,
            label = "onboardingPageCrossfade"
        ) { index ->
            val page = onboardingPages[index]
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (index) {
                    0 -> OnboardingIconBadge(Icons.Outlined.VerifiedUser)
                    1 -> OnboardingIconBadge(Icons.Outlined.Lock)
                    else -> RankEmblem(
                        rank = UserRank.CENTINELA,
                        isActive = true,
                        size = 112.dp
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = page.kicker,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = colors.accent
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = page.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Indicadores de página
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            onboardingPages.indices.forEach { idx ->
                val active = idx == pageIndex
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 24.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) colors.accent else colors.surfaceBorder)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isLastPage) {
                    onFinish()
                } else {
                    pageIndex++
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = colors.background
            )
        ) {
            Text(
                text = if (isLastPage) "Comenzar auditoría" else "Siguiente",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "by Noctua Security",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
    }
}

@Composable
private fun OnboardingIconBadge(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colors = CentinelaThemeTokens.colors
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.accentSurface)
            .border(BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(44.dp)
        )
    }
}
