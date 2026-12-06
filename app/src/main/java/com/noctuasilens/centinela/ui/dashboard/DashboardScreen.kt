package com.noctuasilens.centinela.ui.dashboard

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.ui.dashboard.components.CheckDetailSheet
import com.noctuasilens.centinela.ui.dashboard.components.RankHeader
import com.noctuasilens.centinela.ui.dashboard.components.SecurityCheckCard
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onRemedyClick: (Context, RemedyAction.OpenSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    var selectedCheck by remember { mutableStateOf<SecurityCheck?>(null) }

    selectedCheck?.let { check ->
        CheckDetailSheet(
            check = check,
            onDismiss = { selectedCheck = null },
            onRemedyClick = { action -> onRemedyClick(context, action) }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        when (uiState) {
            is DashboardUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Auditando configuración del dispositivo...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            is DashboardUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No se pudo completar el diagnóstico",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            is DashboardUiState.Success -> {
                val groupedChecks = remember(uiState.report.checks) {
                    uiState.report.checks.groupBy { it.rank }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        RankHeader(report = uiState.report)
                    }

                    item {
                        Text(
                            text = "Toca cualquier verificación para abrir su guía paso a paso.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted
                        )
                    }

                    groupedChecks.forEach { (rank, checks) ->
                        val passedInRank = checks.count { it.status == CheckStatus.SECURE }

                        item(key = "header_${rank.name}") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Nivel ${rank.levelNumber} · ${rank.title}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = rank.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textMuted
                                    )
                                }
                                Text(
                                    text = "$passedInRank/${checks.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (passedInRank == checks.size) {
                                        colors.securityGreen
                                    } else {
                                        colors.accent
                                    }
                                )
                            }
                        }

                        items(
                            items = checks,
                            key = { it.id }
                        ) { check ->
                            SecurityCheckCard(
                                check = check,
                                onCardClick = { selectedCheck = check },
                                onRemedyClick = { action ->
                                    onRemedyClick(context, action)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
