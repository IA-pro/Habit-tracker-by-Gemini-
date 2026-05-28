package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import kotlinx.serialization.Serializable

@Serializable object HomeDest
@Serializable object HabitsDest
@Serializable object StatsDest
@Serializable object ProfileDest
@Serializable object CoachDest

@Composable
fun MainScreen(viewModel: HabitViewModel, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    var showAddHabitSheet by remember { mutableStateOf(false) }
    
    // Check if user is onboarded
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    if (profile == null) {
        OnboardingScreen(
            onComplete = { name -> viewModel.initProfile(name) },
            modifier = modifier
        )
        return
    }

    Scaffold(
        modifier = modifier.drawBehind {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val spacing = 24.dp.toPx()
            val gridColor = Color.White.copy(alpha = 0.03f)
            val strokeWidth = 1.dp.toPx()
            
            var x = 0f
            while (x < canvasWidth) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, canvasHeight),
                    strokeWidth = strokeWidth
                )
                x += spacing
            }
            
            var y = 0f
            while (y < canvasHeight) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(canvasWidth, y),
                    strokeWidth = strokeWidth
                )
                y += spacing
            }
        },
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF141414)) {
                val currentDestination = navBackStackEntry?.destination?.route
                
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                    selected = currentDestination?.contains("Home") == true,
                    onClick = { navController.navigate(HomeDest) { launchSingleTop = true; restoreState = true } },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.AccentPink,
                        selectedTextColor = com.example.ui.theme.AccentPink,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Habits") },
                    label = { Text("Habits", style = MaterialTheme.typography.labelSmall) },
                    selected = currentDestination?.contains("Habits") == true,
                    onClick = { navController.navigate(HabitsDest) { launchSingleTop = true; restoreState = true } },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.AccentPink,
                        selectedTextColor = com.example.ui.theme.AccentPink,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Face, contentDescription = "AI Coach") },
                    label = { Text("Coach", style = MaterialTheme.typography.labelSmall) },
                    selected = currentDestination?.contains("Coach") == true,
                    onClick = { navController.navigate(CoachDest) { launchSingleTop = true; restoreState = true } },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.AccentPink,
                        selectedTextColor = com.example.ui.theme.AccentPink,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Stats") },
                    label = { Text("Stats", style = MaterialTheme.typography.labelSmall) },
                    selected = currentDestination?.contains("Stats") == true,
                    onClick = { navController.navigate(StatsDest) { launchSingleTop = true; restoreState = true } },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.AccentPink,
                        selectedTextColor = com.example.ui.theme.AccentPink,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
                    selected = currentDestination?.contains("Profile") == true,
                    onClick = { navController.navigate(ProfileDest) { launchSingleTop = true; restoreState = true } },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.AccentPink,
                        selectedTextColor = com.example.ui.theme.AccentPink,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )
            }
        },
        floatingActionButton = {
            val currentDestination = navBackStackEntry?.destination?.route
            if (currentDestination?.contains("Habits") == true || currentDestination?.contains("Home") == true) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = com.example.ui.theme.AccentPurple,
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                        .clickable { showAddHabitSheet = true },
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Habit", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeDest,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeDest> { HomeScreen(viewModel) }
            composable<HabitsDest> { HabitsScreen(viewModel) }
            composable<StatsDest> { StatsScreen(viewModel) }
            composable<CoachDest> { CoachScreen(viewModel) }
            composable<ProfileDest> { ProfileScreen(viewModel) }
        }
        
        if (showAddHabitSheet) {
            val categories by viewModel.categories.collectAsStateWithLifecycle()
            val context = androidx.compose.ui.platform.LocalContext.current
            AddHabitBottomSheet(
                categories = categories,
                onAddCategory = { name -> viewModel.addCategory(name) },
                onDismiss = { showAddHabitSheet = false },
                onSave = { habit -> 
                    viewModel.addHabit(habit, context)
                    showAddHabitSheet = false
                }
            )
        }
    }
}
