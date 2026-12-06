package com.noctuasilens.centinela.ui.ranks

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.data.preferences.UserProgress
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.domain.model.calculateGlobalStanding
import com.noctuasilens.centinela.ui.ranks.components.RankEmblem
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

@Composable
fun RanksScreen(
    currentRank: UserRank,
    report: AuditReport?,
    progress: UserProgress,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val standing = calculateGlobalStanding(report)
    val animatedPercentile by animateFloatAsState(
        targetValue = standing.aheadOfPercent / 100f,
        label = "globalPercentileAnimation"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabecera abierta (sin cuadro): emblema imponente arriba y posición global abajo
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RankEmblem(
                    rank = currentRank,
                    isActive = true,
                    size = 128.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.accentSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "TOP ${standing.topPercent}% MUNDIAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = colors.accent
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Por encima del ${standing.aheadOfPercent}%",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Rango actual: ${currentRank.title} · Nivel ${currentRank.levelNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.accent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { animatedPercentile },
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = colors.accent,
                    trackColor = colors.surfaceElevated,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = standing.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                if (progress.bestSecurityScore > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Récord personal: ${progress.bestSecurityScore}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.securityGreen
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.surfaceBorder, thickness = 1.dp)
            }
        }

        item {
            Text(
                text = "Evolución de Rangos",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Cada nivel fortalece tu escudo y te coloca por delante de millones de usuarios.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        items(UserRank.entries) { rank ->
            val isCompleted = rank.levelNumber < currentRank.levelNumber
            val isCurrent = rank == currentRank
            val isAvailableNext = rank == UserRank.APRENDIZ && currentRank == UserRank.POLLUELO
            val isHighlighted = isCurrent || isCompleted

            val borderColor = when {
                isCurrent -> colors.accent.copy(alpha = 0.55f)
                isCompleted -> colors.securityGreen.copy(alpha = 0.4f)
                else -> colors.surfaceBorder
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RankEmblem(
                    rank = rank,
                    isActive = isHighlighted,
                    size = 54.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${rank.levelNumber}. ${rank.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )

                        val (badgeLabel, badgeColor) = when {
                            isCompleted -> "Superado" to colors.securityGreen
                            isCurrent -> "Activo" to colors.accent
                            isAvailableNext -> "Disponible" to colors.accent
                            else -> "Próximamente" to colors.textMuted
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${rank.subtitle} · Supera al ${rank.benchmarkAheadPercent}% mundial",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighlighted) colors.accent else colors.textSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = rank.focusDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}
