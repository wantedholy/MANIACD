package com.maniacd.fitness.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maniacd.fitness.data.local.WeightLogEntity
import com.maniacd.fitness.data.local.WorkoutLogEntity
import com.maniacd.fitness.ui.theme.AccentAmber
import com.maniacd.fitness.ui.theme.BrandEmerald
import com.maniacd.fitness.ui.theme.BrandObsidian
import com.maniacd.fitness.ui.theme.TextSecondary
import com.maniacd.fitness.viewmodel.DashboardUiState

@Composable
fun ProgressScreen(
    state: DashboardUiState,
    onLogWeight: (Double, String) -> Unit,
    onDeleteWorkout: (WorkoutLogEntity) -> Unit
) {
    var showWeightDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Progress & Insights", style = MaterialTheme.typography.headlineMedium)
            Text("Track your body composition and workout consistency", style = MaterialTheme.typography.labelMedium)
        }

        // Weight & BMI Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Weight", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                "${String.format("%.1f", state.profile.currentWeightKg)} kg",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandObsidian
                            )
                            Text(
                                "Target: ${String.format("%.1f", state.profile.targetWeightKg)} kg • BMI: ${String.format("%.1f", state.bmi)}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = { showWeightDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandObsidian),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Log Weight")
                        }
                    }

                    WeightTrendChart(history = state.weightHistory)
                }
            }
        }

        // Recent Workouts
        item {
            Text("Recent Workouts", style = MaterialTheme.typography.titleMedium)
        }

        if (state.recentWorkouts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No workouts logged yet. Tap the Workout card on Home to record your first session.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.recentWorkouts) { workout ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(workout.workoutName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "${workout.category} • ${workout.durationMinutes} min",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "${workout.caloriesBurned} kcal",
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentAmber
                            )
                            TextButton(onClick = { onDeleteWorkout(workout) }) {
                                Text("Remove", fontSize = 12.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        var weightText by remember { mutableStateOf(state.profile.currentWeightKg.toString()) }
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Body Weight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Optional note (e.g. Morning fasted)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val kg = weightText.toDoubleOrNull()
                    if (kg != null && kg in 25.0..250.0) {
                        onLogWeight(kg, noteText)
                        showWeightDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WeightTrendChart(history: List<WeightLogEntity>) {
    if (history.size < 2) {
        Text(
            text = "Log at least 2 weight check-ins to plot your trend line.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        return
    }

    val recent = history.takeLast(12)
    val minW = (recent.minOf { it.weightKg } - 1.0)
    val maxW = (recent.maxOf { it.weightKg } + 1.0)
    val range = (maxW - minW).coerceAtLeast(1.0)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(top = 8.dp)
    ) {
        val stepX = size.width / (recent.size - 1).coerceAtLeast(1)
        val path = Path()
        recent.forEachIndexed { index, entry ->
            val x = index * stepX
            val normalizedY = ((entry.weightKg - minW) / range).toFloat()
            val y = size.height - (normalizedY * size.height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = BrandEmerald,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        recent.forEachIndexed { index, entry ->
            val x = index * stepX
            val normalizedY = ((entry.weightKg - minW) / range).toFloat()
            val y = size.height - (normalizedY * size.height)
            drawCircle(color = BrandObsidian, radius = 4.dp.toPx(), center = Offset(x, y))
        }
    }
}
