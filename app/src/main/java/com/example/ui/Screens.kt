package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.callGeminiTextApi
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(viewModel: HabitViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    
    val scope = rememberCoroutineScope()
    var quote by remember { mutableStateOf("Small wins are the fuel for giant leaps. Keep pushing!") }
    
    LaunchedEffect(Unit) {
        scope.launch {
            val response = callGeminiTextApi("Give me a short, powerful motivational quote about building good habits. Just the quote.", "You are a habit coach.")
            if (!response.contains("Error")) {
                quote = response
            }
        }
    }
    
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("TODAY", style = MaterialTheme.typography.labelMedium, color = androidx.compose.ui.graphics.Color.Gray, letterSpacing = 2.sp)
            Row {
                Text("Good Day, ", style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("${profile?.username ?: "User"}", style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.AccentPurple)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                com.example.ui.theme.AccentPurple,
                                com.example.ui.theme.AccentPink,
                                androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text("Quote of the day", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Icon(androidx.compose.material.icons.Icons.Default.Refresh, contentDescription = "Refresh", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(16.dp).clickable { /* trigger refresh if needed */ })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("\"$quote\"", style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("- AI Coach", style = MaterialTheme.typography.labelMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f), modifier = Modifier.align(androidx.compose.ui.Alignment.End))
                }
            }
        }
        
        item {
            val completedCount = todayLogs.count { it.isCompleted }
            val totalHabits = if (habits.isEmpty()) 1 else habits.size
            val completionPercent = (completedCount.toFloat() / totalHabits.toFloat()) * 100f
            
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center, modifier = Modifier.size(64.dp)) {
                            CircularProgressIndicator(
                                progress = { completionPercent / 100f },
                                modifier = Modifier.fillMaxSize(),
                                color = com.example.ui.theme.AccentPink,
                                strokeWidth = 6.dp,
                                trackColor = androidx.compose.ui.graphics.Color.DarkGray
                            )
                            Text("${completionPercent.toInt()}%", style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("DAILY GOAL", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray, letterSpacing = 1.sp)
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth().height(105.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("LEVEL ${profile?.currentLevel ?: 1}", style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.AccentPurple, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text("Habit Builder", style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                        Column {
                            val maxXP = 1200
                            val xp = profile?.totalXP ?: 0
                            val progress = (xp.toFloat() / maxXP).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = com.example.ui.theme.AccentCyan,
                                trackColor = androidx.compose.ui.graphics.Color.DarkGray,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$xp / $maxXP XP", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray)
                        }
                    }
                }
            }
        }
        
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("DUE TODAY", style = MaterialTheme.typography.labelMedium, letterSpacing = 2.sp, color = androidx.compose.ui.graphics.Color.Gray, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("See All", style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.AccentPurple)
            }
        }
        
        items(habits) { habit ->
            val log = todayLogs.find { it.habitId == habit.id }
            val isCompleted = log?.isCompleted == true
            
            HabitItemCard(
                habit = habit,
                isCompletedToday = isCompleted,
                onLogClick = {
                    if (!isCompleted) {
                        viewModel.logHabit(habit.id, true, habit.targetValue, habit.xpReward)
                    }
                },
                onLongClick = { /* TODO Context Menu */ }
            )
        }
    }
}

@Composable
fun HabitsScreen(viewModel: HabitViewModel) {
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    
    val filteredHabits = if (selectedCategoryId == null) habits else habits.filter { it.categoryId == selectedCategoryId }
    
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("My Habits", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isSelected = selectedCategoryId == null
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryId = null },
                        label = { Text("All", color = androidx.compose.ui.graphics.Color.White) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = com.example.ui.theme.AccentPink,
                            containerColor = com.example.ui.theme.CardDark
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = null
                    )
                }
                items(categories) { category ->
                    val isSelected = selectedCategoryId == category.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text(category.name, color = androidx.compose.ui.graphics.Color.White) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = com.example.ui.theme.AccentPink,
                            containerColor = com.example.ui.theme.CardDark
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = null
                    )
                }
            }
        }
        
        if (filteredHabits.isEmpty()) {
            item { Text("No habits yet.", color = androidx.compose.ui.graphics.Color.Gray) }
        } else {
            items(filteredHabits) { habit ->
                val log = todayLogs.find { it.habitId == habit.id }
                HabitItemCard(
                    habit = habit,
                    isCompletedToday = log?.isCompleted == true,
                    onLogClick = {
                        if (log?.isCompleted != true) {
                            viewModel.logHabit(habit.id, true, habit.targetValue, habit.xpReward)
                        }
                    },
                    onLongClick = {}
                )
            }
        }
    }
}

@Composable
fun StatsScreen(viewModel: HabitViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()
    
    var selectedFilter by remember { mutableStateOf("Month") }
    val filters = listOf("Day", "Week", "Month", "3M", "6M", "Year")

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Statistics", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, color = androidx.compose.ui.graphics.Color.White) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = com.example.ui.theme.AccentPink,
                            containerColor = com.example.ui.theme.CardDark
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = null
                    )
                }
            }
        }
        
        item {
            // 2x2 Grid of Stat Cards
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Current Streak", value = "${profile?.streakCount ?: 0}", icon = "💧", iconColor = androidx.compose.ui.graphics.Color(0xFFFFA500))
                    StatCard(modifier = Modifier.weight(1f), title = "Best Streak", value = "${profile?.streakCount ?: 0}", icon = "🏆", iconColor = androidx.compose.ui.graphics.Color(0xFFFFD700))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Completion", value = "78%", icon = "📊", iconColor = androidx.compose.ui.graphics.Color(0xFF00FF00))
                    StatCard(modifier = Modifier.weight(1f), title = "Total XP", value = "${profile?.totalXP ?: 0}", icon = "⭐", iconColor = com.example.ui.theme.AccentPurple)
                }
            }
        }
        
        item {
            Text("Activity Heatmap", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth()) {
                        item {
                            // Mock Heatmap Grid
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                val colors = listOf(
                                    com.example.ui.theme.CardDark,
                                    androidx.compose.ui.graphics.Color(0xFF4B0082),
                                    com.example.ui.theme.AccentPurple,
                                    com.example.ui.theme.AccentPink
                                )
                                for (week in 0..12) { // Just a few columns for mock representation
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (day in 0..6) {
                                            val colorIndex = (Math.random() * colors.size).toInt()
                                            Box(
                                                modifier = Modifier.size(14.dp).clip(RoundedCornerShape(2.dp)).background(colors[colorIndex])
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Less", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        listOf(com.example.ui.theme.CardDark, androidx.compose.ui.graphics.Color(0xFF4B0082), com.example.ui.theme.AccentPurple, com.example.ui.theme.AccentPink).forEach {
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(it))
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("More", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray)
                    }
                }
            }
        }
        
        item {
            Text("Habit Completion", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        items(habits) { habit ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(habit.name, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.bodyMedium)
                    Text("85%", color = androidx.compose.ui.graphics.Color.Gray, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { 0.85f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = com.example.ui.theme.AccentPink,
                    trackColor = com.example.ui.theme.CardDark,
                )
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, icon: String, iconColor: androidx.compose.ui.graphics.Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).background(iconColor.copy(alpha = 0.15f), CircleShape), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(icon, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
        }
    }
}

@Composable
fun CoachScreen(viewModel: HabitViewModel) {
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var response by remember { mutableStateOf("Ask me for habit advice or weekly insights!") }
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("AI Coach", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Text(if(isLoading) "Thinking..." else response)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        Row {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask for advice...") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val userPrompt = input
                    input = ""
                    isLoading = true
                    scope.launch {
                        val habitListString = habits.joinToString { it.name }
                        val systemContext = "You are a personal habit coach. User's habits: $habitListString."
                        response = callGeminiTextApi(userPrompt, systemContext)
                        isLoading = false
                    }
                },
                enabled = !isLoading && input.isNotBlank()
            ) {
                Text("Ask")
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: HabitViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(64.dp).background(com.example.ui.theme.AccentPurple, CircleShape), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(profile?.username?.firstOrNull()?.toString()?.uppercase() ?: "U", style = MaterialTheme.typography.headlineMedium, color = androidx.compose.ui.graphics.Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("${profile?.username}", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                        Text("Level ${profile?.currentLevel} Habit Builder", style = MaterialTheme.typography.bodyMedium, color = com.example.ui.theme.AccentPink)
                        val joinedDate = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(profile?.memberSince ?: System.currentTimeMillis()))
                        Text("Member since $joinedDate", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.Gray)
                    }
                }
            }
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF0D2A1C)),
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF00FF00).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(androidx.compose.material.icons.Icons.Default.Notifications, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF00FF00))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notifications Enabled ✓", color = androidx.compose.ui.graphics.Color(0xFF00FF00), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
        
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Achievements", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                Text("View All", style = MaterialTheme.typography.labelMedium, color = com.example.ui.theme.AccentPink)
            }
        }
        
        item {
            val achievements = listOf(
                Pair("First Habit", true), Pair("7 Day Streak", true), Pair("30 Day Streak", false), Pair("100 Habits", false)
            )
            androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(achievements) { (name, unlocked) ->
                    val color = if (unlocked) com.example.ui.theme.AccentPink else androidx.compose.ui.graphics.Color.Gray
                    val containerColor = if (unlocked) com.example.ui.theme.CardDark else com.example.ui.theme.BgDark
                    Card(
                        modifier = Modifier.width(120.dp).height(120.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = if (unlocked) 1f else 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(androidx.compose.material.icons.Icons.Default.Star, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(name, style = MaterialTheme.typography.labelSmall, color = color, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }
        }
        
        item {
            Text("Settings", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CardDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    SettingsRow(icon = androidx.compose.material.icons.Icons.Default.Settings, iconColor = androidx.compose.ui.graphics.Color(0xFFFFA500), text = "Theme Preferences")
                    HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f))
                    SettingsRow(icon = androidx.compose.material.icons.Icons.Default.Info, iconColor = androidx.compose.ui.graphics.Color(0xFF00D4FF), text = "Data & Backup")
                    HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.05f))
                    SettingsRow(icon = androidx.compose.material.icons.Icons.Default.Face, iconColor = androidx.compose.ui.graphics.Color.Gray, text = "About HabitForge")
                }
            }
        }
        
        item {
            OutlinedButton(
                onClick = { /* Reset Data Logic */ },
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = androidx.compose.ui.graphics.Color.Red),
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.Red)
            ) {
                Text("Reset All Data", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: androidx.compose.ui.graphics.Color, text: String) {
    Row(modifier = Modifier.fillMaxWidth().clickable {}.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconColor)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, color = androidx.compose.ui.graphics.Color.White)
    }
}
