package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitType
import com.example.ui.theme.CardDark

@Composable
fun HabitItemCard(
    habit: Habit,
    isCompletedToday: Boolean,
    onLogClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val habitColor = try {
        Color(android.graphics.Color.parseColor(if (habit.colorHex.startsWith("#")) habit.colorHex else "#${habit.colorHex}"))
    } catch (e: Exception) {
        Color(0xFF00D4FF) // Fallback color
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(habitColor))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(habitColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = habit.emoji, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = habit.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        val targetText = if (habit.type != HabitType.CHECKBOX) {
                            "${habit.targetValue} ${habit.unit.orEmpty()}"
                        } else "Daily Goal"
                        Text(text = targetText, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
                
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onLogClick() }
                        .background(if (isCompletedToday) habitColor else Color.Transparent)
                        .then(
                            if (!isCompletedToday) Modifier.background(Color.Transparent, RoundedCornerShape(8.dp)).padding(2.dp).background(habitColor.copy(alpha=0.2f), RoundedCornerShape(6.dp)) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompletedToday) {
                        Text("✓", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    } else {
                        // Empty inner outline for uncompleted
                        Box(modifier = Modifier.size(12.dp).background(habitColor, RoundedCornerShape(2.dp)))
                    }
                }
            }
        }
    }
}
