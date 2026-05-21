package com.sahyadrisiri.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sahyadrisiri.app.ui.map.HealthMapScreen
import com.sahyadrisiri.app.ui.reportslist.ReportsListScreen
import com.sahyadrisiri.app.ui.theme.SahyadriBlue

@Composable
fun MainTabScreen(
    onReportClick: (String, String, Double, Double) -> Unit,
    onWikiClick: () -> Unit,
    onTrendClick: (String, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.Map else Icons.Outlined.Map,
                            contentDescription = "Map View"
                        )
                    },
                    label = { Text("Health Map") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SahyadriBlue,
                        selectedTextColor = SahyadriBlue,
                        indicatorColor = SahyadriBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Filled.ListAlt else Icons.Outlined.ListAlt,
                            contentDescription = "Reports View"
                        )
                    },
                    label = { Text("Submissions") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SahyadriBlue,
                        selectedTextColor = SahyadriBlue,
                        indicatorColor = SahyadriBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> {
                    HealthMapScreen(
                        onReportClick = onReportClick,
                        onWikiClick = onWikiClick,
                        onTrendClick = onTrendClick
                    )
                }
                1 -> {
                    ReportsListScreen()
                }
            }
        }
    }
}
