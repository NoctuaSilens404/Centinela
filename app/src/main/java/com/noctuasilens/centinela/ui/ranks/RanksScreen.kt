package com.noctuasilens.centinela.ui.ranks

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AppShortcut
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.core.rewards.WallpaperGenerator
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.data.preferences.UserProgress
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RankReward
import com.noctuasilens.centinela.domain.model.RewardKind
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.domain.model.calculateGlobalStanding
import com.noctuasilens.centinela.domain.model.rewardsForRank
import com.noctuasilens.centinela.ui.ranks.components.RankEmblem
import com.noctuasilens.centinela.ui.rewards.AppIconSwitcherSheet
import com.noctuasilens.centinela.ui.rewards.EmergencyProtocolSheet
import com.noctuasilens.centinela.ui.rewards.ExifCleanerSheet
import com.noctuasilens.centinela.ui.rewards.FamilyContingencySheet
import com.noctuasilens.centinela.ui.rewards.PasswordGeneratorSheet
import com.noctuasilens.centinela.ui.rewards.RankCardPreviewSheet
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import kotlinx.coroutines.launch

@Composable
fun RanksScreen(
    currentRank: UserRank,
    report: AuditReport?,
    progress: UserProgress,
    activeThemeMode: ThemeMode,
    onApplyTheme: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val standing = calculateGlobalStanding(report)
    val animatedPercentile by animateFloatAsState(
        targetValue = standing.aheadOfPercent / 100f,
        label = "globalPercentileAnimation"
    )

    val liveCompletedLevel = report?.let { AuditEngine.resolveCompletedRankLevel(it.checks) } ?: 0
    val effectiveCompletedLevel = maxOf(liveCompletedLevel, progress.highestCompletedRankLevel)
    val heroRank = if (effectiveCompletedLevel >= 1) {
        UserRank.fromLevel(effectiveCompletedLevel)
    } else {
        UserRank.POLLUELO
    }

    var showPasswordGenerator by remember { mutableStateOf(false) }
    var showEmergencyProtocol by remember { mutableStateOf(false) }
    var showExifCleaner by remember { mutableStateOf(false) }
    var showIconSwitcher by remember { mutableStateOf(false) }
    var showFamilyProtocol by remember { mutableStateOf(false) }
    var rankCardPreviewTarget by remember { mutableStateOf<UserRank?>(null) }

    if (showPasswordGenerator) {
        PasswordGeneratorSheet(onDismiss = { showPasswordGenerator = false })
    }
    if (showEmergencyProtocol) {
        EmergencyProtocolSheet(onDismiss = { showEmergencyProtocol = false })
    }
    if (showExifCleaner) {
        ExifCleanerSheet(onDismiss = { showExifCleaner = false })
    }
    if (showIconSwitcher) {
        AppIconSwitcherSheet(onDismiss = { showIconSwitcher = false })
    }
    if (showFamilyProtocol) {
        FamilyContingencySheet(onDismiss = { showFamilyProtocol = false })
    }
    rankCardPreviewTarget?.let { targetRank ->
        RankCardPreviewSheet(
            rank = targetRank,
            standing = standing,
            onDismiss = { rankCardPreviewTarget = null }
        )
    }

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
                    rank = heroRank,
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

                val rankStatusLine = when {
                    effectiveCompletedLevel >= 5 -> "Rango conquistado: Gran Búho · Defensa de Élite"
                    effectiveCompletedLevel >= 1 -> {
                        val nextTarget = UserRank.fromLevel(effectiveCompletedLevel + 1)
                        "Rango conquistado: ${heroRank.title} · Rumbo a: ${nextTarget.title}"
                    }
                    else -> "En curso: Polluelo · Nivel 1"
                }

                Text(
                    text = rankStatusLine,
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

        // Tarjeta motivadora: Misión de próximo ascenso o reconocimiento de cima conquistada
        item {
            NextRankMotivatorCard(
                effectiveCompletedLevel = effectiveCompletedLevel,
                report = report
            )
        }

        item {
            Text(
                text = "Evolución de Rangos y Recompensas",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Cada nivel fortalece tu escudo frente a amenazas reales y desbloquea herramientas, temas y fondos exclusivos.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        items(UserRank.entries) { rank ->
            val rankThreshold = AuditEngine.requiredScoreForRank(rank)
            val currentScore = report?.securityScore ?: 0
            val isCompleted = effectiveCompletedLevel >= rank.levelNumber
            val isInProgress = rank.levelNumber == (effectiveCompletedLevel + 1) && !isCompleted
            val isUnlocked = isCompleted
            val isHighlighted = isCompleted || isInProgress
            val rewards = rewardsForRank(rank)

            val borderColor = when {
                isCompleted -> colors.securityGreen.copy(alpha = 0.45f)
                isInProgress -> colors.accent.copy(alpha = 0.55f)
                else -> colors.surfaceBorder
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                isCompleted -> "Conquistado" to colors.securityGreen
                                isInProgress -> "En curso ($currentScore%/$rankThreshold%)" to colors.accent
                                else -> "Meta: $rankThreshold%" to colors.textMuted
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isCompleted) colors.securityGreen.copy(alpha = 0.08f)
                            else colors.surfaceElevated
                        )
                        .border(
                            1.dp,
                            if (isCompleted) colors.securityGreen.copy(alpha = 0.25f)
                            else colors.surfaceBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GppGood,
                        contentDescription = null,
                        tint = if (isCompleted) colors.securityGreen else colors.accent,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = shieldProtectionForRank(rank),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighlighted) colors.textPrimary else colors.textSecondary
                    )
                }

                if (rewards.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = colors.surfaceBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = when {
                            isUnlocked -> "RECOMPENSAS DESBLOQUEADAS"
                            isInProgress -> "ALCANZA $rankThreshold% DE DEFENSA PARA DESBLOQUEAR"
                            else -> "RECOMPENSAS AL ALCANZAR $rankThreshold% DE DEFENSA"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = if (isUnlocked) colors.accent else colors.textMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rewards.forEach { reward ->
                            RewardRow(
                                reward = reward,
                                isUnlocked = isUnlocked,
                                isThemeApplied = reward.themeMode != null && reward.themeMode == activeThemeMode,
                                onClick = {
                                    if (!isUnlocked) {
                                        Toast.makeText(
                                            context,
                                            "Alcanza $rankThreshold% de defensa en Auditoría para desbloquear ${rank.title}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@RewardRow
                                    }

                                    when (reward.kind) {
                                        RewardKind.THEME -> {
                                            reward.themeMode?.let { mode ->
                                                onApplyTheme(mode)
                                                Toast.makeText(
                                                    context,
                                                    "Tema '${mode.label}' activado",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                        RewardKind.PASSWORD_GENERATOR -> {
                                            showPasswordGenerator = true
                                        }
                                        RewardKind.EMERGENCY_PROTOCOL -> {
                                            showEmergencyProtocol = true
                                        }
                                        RewardKind.SHARE_RANK_CARD -> {
                                            rankCardPreviewTarget = rank
                                        }
                                        RewardKind.WALLPAPER -> {
                                            scope.launch {
                                                val result = WallpaperGenerator.saveRankWallpaper(context, rank)
                                                result.onSuccess { fileName ->
                                                    Toast.makeText(
                                                        context,
                                                        "Fondo guardado en Galería/Centinela ($fileName)",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }.onFailure {
                                                    Toast.makeText(
                                                        context,
                                                        "No se pudo guardar el fondo en la galería",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                        RewardKind.EXIF_CLEANER -> {
                                            showExifCleaner = true
                                        }
                                        RewardKind.APP_ICON_SWITCHER -> {
                                            showIconSwitcher = true
                                        }
                                        RewardKind.FAMILY_PROTOCOL -> {
                                            showFamilyProtocol = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardRow(
    reward: RankReward,
    isUnlocked: Boolean,
    isThemeApplied: Boolean,
    onClick: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val icon = when (reward.kind) {
        RewardKind.THEME -> Icons.Outlined.Palette
        RewardKind.WALLPAPER -> Icons.Outlined.Wallpaper
        RewardKind.PASSWORD_GENERATOR -> Icons.Outlined.Password
        RewardKind.EMERGENCY_PROTOCOL -> Icons.Outlined.Shield
        RewardKind.SHARE_RANK_CARD -> Icons.Outlined.Share
        RewardKind.EXIF_CLEANER -> Icons.Outlined.CleaningServices
        RewardKind.APP_ICON_SWITCHER -> Icons.Outlined.AppShortcut
        RewardKind.FAMILY_PROTOCOL -> Icons.Outlined.Groups
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceElevated)
            .border(
                1.dp,
                if (isUnlocked) colors.accent.copy(alpha = 0.22f) else colors.surfaceBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isUnlocked) icon else Icons.Outlined.Lock,
            contentDescription = null,
            tint = if (isUnlocked) colors.accent else colors.textMuted,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reward.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (isUnlocked) colors.textPrimary else colors.textSecondary
            )
            Text(
                text = reward.description,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }

        if (isThemeApplied) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Activo",
                tint = colors.securityGreen,
                modifier = Modifier.size(18.dp)
            )
        } else if (isUnlocked) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (reward.kind) {
                    RewardKind.THEME -> "Aplicar"
                    RewardKind.WALLPAPER -> "Guardar"
                    RewardKind.SHARE_RANK_CARD -> "Compartir"
                    else -> "Abrir"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.accent
            )
        }
    }
}

private fun shieldProtectionForRank(rank: UserRank): String = when (rank) {
    UserRank.POLLUELO ->
        "Blindaje: frena acceso físico casual por robo o extravío, extracción de archivos sin cifrar y manipulación vía cable USB."
    UserRank.APRENDIZ ->
        "Blindaje: frena espionaje de navegación DNS por operadoras, robo por contraseñas repetidas y apps con permisos abusivos."
    UserRank.VIGILANTE ->
        "Blindaje: frena secuestro de cuentas por SIM Swapping, espionaje en redes Wi-Fi públicas e instalación de troyanos APK."
    UserRank.CENTINELA ->
        "Blindaje: frena lectura de códigos 2FA en pantalla bloqueada, rastreo inalámbrico BLE/NFC y alteraciones de integridad del sistema."
    UserRank.GRAN_BUHO ->
        "Blindaje: frena stalkerware por abuso de accesibilidad, degradación silenciosa de defensas y ataques de ingeniería social."
}

@Composable
private fun NextRankMotivatorCard(
    effectiveCompletedLevel: Int,
    report: AuditReport?
) {
    val colors = CentinelaThemeTokens.colors

    if (effectiveCompletedLevel >= 5) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceCard)
                .border(1.dp, colors.securityGreen.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.GppGood,
                    contentDescription = null,
                    tint = colors.securityGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CIMA CONQUISTADA · GRAN BÚHO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = colors.securityGreen
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Perteneces al Top 1% mundial en higiene digital",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Todas las recompensas y herramientas están activas. Mantén tu hábito de auditoría periódica y comparte tu tarjeta oficial.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
        return
    }

    val nextRank = UserRank.fromLevel(effectiveCompletedLevel + 1)
    val targetThreshold = AuditEngine.requiredScoreForRank(nextRank)
    val currentScore = report?.securityScore ?: 0
    val maxPts = report?.maxPoints ?: 0
    val earnedPts = report?.earnedPoints ?: 0
    val requiredPts = if (maxPts > 0) ((targetThreshold * maxPts) + 99) / 100 else 0
    val missingPts = (requiredPts - earnedPts).coerceAtLeast(1)
    val missingPct = (targetThreshold - currentScore).coerceAtLeast(1)
    val topNextPercentile = (100 - nextRank.benchmarkAheadPercent).coerceAtLeast(1)

    val animatedGoalProgress by animateFloatAsState(
        targetValue = if (targetThreshold > 0) {
            (currentScore.toFloat() / targetThreshold.toFloat()).coerceIn(0f, 1f)
        } else 0f,
        label = "nextRankGoalProgress"
    )

    val topPendingChecks: List<SecurityCheck> = report?.checks
        ?.filter { it.resolvedEarnedPoints < it.pointsWeight }
        ?.sortedByDescending { it.pointsWeight - it.resolvedEarnedPoints }
        ?.take(3)
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentSurface)
                    .border(1.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.TrendingUp,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PRÓXIMO ASCENSO · META $targetThreshold%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    ),
                    color = colors.accent
                )
                Text(
                    text = "Rumbo a ${nextRank.title} (Top $topNextPercentile% mundial)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (maxPts > 0) {
                "Te faltan solo +$missingPts pts ($missingPct% de defensa) para conquistar ${nextRank.title} y desbloquear sus ${rewardsForRank(nextRank).size} recompensas."
            } else {
                "Completa tu auditoría en la primera pestaña para calcular los puntos hacia ${nextRank.title}."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { animatedGoalProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = colors.accent,
            trackColor = colors.surfaceElevated,
            strokeCap = StrokeCap.Round
        )

        if (topPendingChecks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.surfaceBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "ACCIONES DE MAYOR IMPACTO PARA SUBIR AHORA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = colors.accent
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                topPendingChecks.forEach { pendingCheck ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceElevated)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pendingCheck.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+${(pendingCheck.pointsWeight - pendingCheck.resolvedEarnedPoints).coerceAtLeast(1)} pts",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.securityGreen
                        )
                    }
                }
            }
        }
    }
}
