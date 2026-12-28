package com.kukuflow.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kukuflow.app.ui.screens.*
import com.kukuflow.app.ui.theme.*
import com.kukuflow.app.viewmodel.KukuFlowViewModel

enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    BATCHES("Batches", Icons.Rounded.Inventory2),
    CARE("Care", Icons.Rounded.HealthAndSafety),
    MONEY("Money", Icons.Rounded.AccountBalanceWallet)
}

@Composable
fun KukuFlowApp(viewModel: KukuFlowViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(NavTab.HOME) }

    Scaffold(
        containerColor = ObsidianBg,
        bottomBar = {
            NavigationBar(containerColor = ObsidianSurface, tonalElevation = 0.dp) {
                NavTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldAccent,
                            selectedTextColor = GoldAccent,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = GoldAccent.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianBg)
        ) {
            when (currentTab) {
                NavTab.HOME -> HomeScreen(
                    uiState = uiState,
                    onNavigateToBatches = { currentTab = NavTab.BATCHES },
                    onNavigateToMoney = { currentTab = NavTab.MONEY },
                    onNavigateToCare = { currentTab = NavTab.CARE }
                )
                NavTab.BATCHES -> BatchesScreen(uiState = uiState, viewModel = viewModel)
                NavTab.CARE -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Care, Mortality & Vaccines", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Coming right up in Phase 3", color = TextMuted, fontSize = 13.sp)
                    }
                }
                NavTab.MONEY -> MoneyScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateToBatches = { currentTab = NavTab.BATCHES }
                )
            }
        }
    }
}
