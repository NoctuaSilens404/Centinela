package com.noctuasilens.centinela.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.dashboard.DashboardScreen
import com.noctuasilens.centinela.ui.dashboard.DashboardUiState
import com.noctuasilens.centinela.ui.dashboard.DashboardViewModel
import com.noctuasilens.centinela.ui.guide.GuideScreen
import com.noctuasilens.centinela.ui.ranks.RanksScreen
import com.noctuasilens.centinela.ui.theme.AccentCyan
import com.noctuasilens.centinela.ui.theme.AccentCyanSurface
import com.noctuasilens.centinela.ui.theme.BackgroundDark
import com.noctuasilens.centinela.ui.theme.SurfaceBorder
import com.noctuasilens.centinela.ui.theme.SurfaceDark
import com.noctuasilens.centinela.ui.theme.TextMuted
import com.noctuasilens.centinela.ui.theme.TextPrimary

private enum class CentinelaTab(
    val label: String,
    val icon: ImageVector
) {
    AUDIT("Auditoría", Icons.Outlined.Shield),
    RANKS("Rangos", Icons.Outlined.MilitaryTech),
    GUIDE("Sabiduría", Icons.Outlined.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentinelaShell(
    dashboardViewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(CentinelaTab.AUDIT) }
    val uiState by dashboardViewModel.uiState.collectAsState()

    val currentRank = when (val state = uiState) {
        is DashboardUiState.Success -> state.report.rank
        else -> UserRank.POLLUELO
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Centinela",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Auditoría local · On-device",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    },
                    actions = {
                        if (selectedTab == CentinelaTab.AUDIT) {
                            IconButton(onClick = { dashboardViewModel.runAudit() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Volver a auditar",
                                    tint = AccentCyan
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BackgroundDark
                    )
                )
                HorizontalDivider(color = SurfaceBorder, thickness = 1.dp)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = SurfaceBorder, thickness = 1.dp)
                NavigationBar(
                    containerColor = SurfaceDark,
                    tonalElevation = 0.dp
                ) {
                    CentinelaTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentCyan,
                                selectedTextColor = AccentCyan,
                                indicatorColor = AccentCyanSurface,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                CentinelaTab.AUDIT -> DashboardScreen(
                    uiState = uiState,
                    onRemedyClick = { context, action ->
                        dashboardViewModel.executeRemedy(context, action)
                    }
                )
                CentinelaTab.RANKS -> RanksScreen(currentRank = currentRank)
                CentinelaTab.GUIDE -> GuideScreen()
            }
        }
    }
}
