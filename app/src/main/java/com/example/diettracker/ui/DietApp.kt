package com.example.diettracker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diettracker.ui.screens.ExerciseScreen
import com.example.diettracker.ui.screens.HomeScreen
import com.example.diettracker.ui.screens.MealScreen
import com.example.diettracker.ui.screens.TimerScreen
import com.example.diettracker.ui.screens.WeightScreen

private data class TabItem(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietApp(viewModel: DietViewModel = viewModel()) {
    val tabs = listOf(
        TabItem("ホーム", Icons.Filled.Home),
        TabItem("体重", Icons.Filled.MonitorWeight),
        TabItem("食事", Icons.Filled.Restaurant),
        TabItem("運動", Icons.Filled.DirectionsRun),
        TabItem("タイマー", Icons.Filled.Timer)
    )
    var currentTab by rememberSaveable { mutableStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ダイエット記録") },
                actions = {
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "プロフィール・目標設定")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = { currentTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (currentTab) {
                0 -> HomeScreen(viewModel)
                1 -> WeightScreen(viewModel)
                2 -> MealScreen(viewModel)
                3 -> ExerciseScreen(viewModel)
                4 -> TimerScreen(viewModel)
            }
        }
    }

    if (showProfileDialog) {
        ProfileDialog(
            viewModel = viewModel,
            onDismiss = { showProfileDialog = false }
        )
    }
}
