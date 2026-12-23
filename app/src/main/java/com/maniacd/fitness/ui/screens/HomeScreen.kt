package com.maniacd.fitness.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maniacd.fitness.data.local.FoodCatalog
import com.maniacd.fitness.data.local.FoodCatalogItem
import com.maniacd.fitness.data.local.MealLogEntity
import com.maniacd.fitness.data.local.MealType
import com.maniacd.fitness.data.local.WorkoutCatalog
import com.maniacd.fitness.data.local.WorkoutPreset
import com.maniacd.fitness.data.security.AiConfigState
import com.maniacd.fitness.ui.theme.AccentAmber
import com.maniacd.fitness.ui.theme.AccentBlue
import com.maniacd.fitness.ui.theme.AccentCoral
import com.maniacd.fitness.ui.theme.AccentPurple
import com.maniacd.fitness.ui.theme.BrandEmerald
import com.maniacd.fitness.ui.theme.BrandObsidian
import com.maniacd.fitness.ui.theme.TextSecondary
import com.maniacd.fitness.viewmodel.DashboardUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: DashboardUiState,
    aiConfig: AiConfigState,
    onLogCatalogFood: (FoodCatalogItem, MealType, Double) -> Unit,
    onDeleteMeal: (MealLogEntity) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onUpdateSleep: (Double) -> Unit,
    onLogWorkout: (WorkoutPreset, Int) -> Unit,
    onOpenSnap: () -> Unit,
    onOpenApiKeys: () -> Unit
) {
    var activeMealDialog by remember { mutableStateOf<MealType?>(null) }
    var showWorkoutDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + AI Key Status Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MANIAC'D",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = BrandObsidian,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Hey ${state.profile.name}, let's hit your targets",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (aiConfig.isAiUnlocked) BrandEmerald.copy(alpha = 0.14f) else AccentAmber.copy(alpha = 0.16f),
                    modifier = Modifier.clickable { onOpenApiKeys() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = if (aiConfig.isAiUnlocked) BrandEmerald else AccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (aiConfig.isAiUnlocked) "${aiConfig.activeProvider.displayName.split(" ").first()} AI" else "AI Locked",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (aiConfig.isAiUnlocked) BrandEmerald else Color(0xFFB45309)
                        )
                    }
                }
            }
        }

        // Calorie Ring & Macros Card (HealthifyMe Hero Card)
        item {
            CalorieHeroCard(state = state, onOpenSnap = onOpenSnap)
        }

        // Quick Trackers Grid: Water, Steps, Sleep, Workout
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WaterTrackerCard(
                    modifier = Modifier.weight(1f),
                    glasses = state.metrics.waterGlasses,
                    goal = state.profile.dailyWaterGoalGlasses,
                    onAdjust = onAdjustWater
                )
                StepsTrackerCard(
                    modifier = Modifier.weight(1f),
                    steps = state.metrics.steps,
                    goal = state.profile.dailyStepsGoal,
                    onAddSteps = { onAddSteps(1000) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SleepTrackerCard(
                    modifier = Modifier.weight(1f),
                    hours = state.metrics.sleepHours,
                    goal = state.profile.dailySleepGoalHours,
                    onClick = { showSleepDialog = true }
                )
                WorkoutQuickCard(
                    modifier = Modifier.weight(1f),
                    burned = state.workouts.sumOf { it.caloriesBurned },
                    workoutCount = state.workouts.size,
                    onClick = { showWorkoutDialog = true }
                )
            }
        }

        // Meals Section (HealthifyMe-style meal slots)
        item {
            Text(
                text = "Today's Nutrition",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(MealType.entries) { mealType ->
            val slotMeals = state.meals.filter { it.mealType == mealType.name }
            val slotCals = slotMeals.sumOf { it.calories }
            val targetCals = (state.profile.dailyCalorieGoal * mealType.defaultShare).roundToInt()

            MealSlotCard(
                mealType = mealType,
                meals = slotMeals,
                caloriesLogged = slotCals,
                targetCalories = targetCals,
                onAddClick = { activeMealDialog = mealType },
                onDeleteMeal = onDeleteMeal
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    activeMealDialog?.let { slot ->
        ManualFoodPickerDialog(
            mealType = slot,
            onDismiss = { activeMealDialog = null },
            onSelect = { item, servings ->
                onLogCatalogFood(item, slot, servings)
                activeMealDialog = null
            }
        )
    }

    if (showWorkoutDialog) {
        WorkoutLogDialog(
            onDismiss = { showWorkoutDialog = false },
            onLog = { preset, mins ->
                onLogWorkout(preset, mins)
                showWorkoutDialog = false
            }
        )
    }

    if (showSleepDialog) {
        SleepLogDialog(
            currentHours = state.metrics.sleepHours,
            onDismiss = { showSleepDialog = false },
            onSave = { hrs ->
                onUpdateSleep(hrs)
                showSleepDialog = false
            }
        )
    }
}

@Composable
private fun CalorieHeroCard(state: DashboardUiState, onOpenSnap: () -> Unit) {
    val progress = (state.caloriesEaten.toFloat() / state.profile.dailyCalorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(116.dp)) {
                    Canvas(modifier = Modifier.size(116.dp)) {
                        drawArc(
                            color = Color(0xFFE5EFEA),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (state.caloriesRemaining < 0) AccentCoral else BrandEmerald,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.caloriesEaten}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandObsidian
                        )
                        Text(
                            text = "of ${state.profile.dailyCalorieGoal}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (state.caloriesRemaining >= 0) "${state.caloriesRemaining} kcal left"
                        else "${-state.caloriesRemaining} kcal over",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (state.caloriesRemaining >= 0) BrandObsidian else AccentCoral
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Burned: ${state.caloriesBurned} kcal",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Button(
                        onClick = onOpenSnap,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandObsidian),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Snap Food AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Macros Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MacroBar("Protein", state.proteinEaten, state.profile.dailyProteinGoalG, BrandEmerald, Modifier.weight(1f))
                MacroBar("Carbs", state.carbsEaten, state.profile.dailyCarbsGoalG, AccentBlue, Modifier.weight(1f))
                MacroBar("Fat", state.fatEaten, state.profile.dailyFatGoalG, AccentAmber, Modifier.weight(1f))
                MacroBar("Fiber", state.fiberEaten, state.profile.dailyFiberGoalG, AccentPurple, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, current: Double, goal: Int, color: Color, modifier: Modifier) {
    val ratio = (current / goal.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
        LinearProgressIndicator(
            progress = { ratio },
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
        Text(
            text = "${current.roundToInt()}/${goal}g",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = BrandObsidian
        )
    }
}

@Composable
private fun WaterTrackerCard(
    modifier: Modifier,
    glasses: Int,
    goal: Int,
    onAdjust: (Int) -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                Text("Water", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("$glasses / $goal glasses", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { onAdjust(-1) },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF3F4F6))
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Remove glass", modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = { onAdjust(1) },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AccentBlue.copy(alpha = 0.14f))
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add glass", tint = AccentBlue, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StepsTrackerCard(
    modifier: Modifier,
    steps: Int,
    goal: Int,
    onAddSteps: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(18.dp))
                Text("Steps", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("$steps / $goal", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            TextButton(
                onClick = onAddSteps,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("+1,000 steps", color = BrandEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SleepTrackerCard(
    modifier: Modifier,
    hours: Double,
    goal: Double,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(18.dp))
                Text("Sleep", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("${String.format("%.1f", hours)} / ${goal}h", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("Tap to log sleep", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun WorkoutQuickCard(
    modifier: Modifier,
    burned: Int,
    workoutCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                Text("Workout", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text("$burned kcal", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (workoutCount == 0) "Tap to log session" else "$workoutCount session(s) today",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MealSlotCard(
    mealType: MealType,
    meals: List<MealLogEntity>,
    caloriesLogged: Int,
    targetCalories: Int,
    onAddClick: () -> Unit,
    onDeleteMeal: (MealLogEntity) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(mealType.displayName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("$caloriesLogged / $targetCalories kcal", fontSize = 12.sp, color = TextSecondary)
                }
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(BrandEmerald.copy(alpha = 0.15f))
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Log ${mealType.displayName}", tint = BrandEmerald)
                }
            }

            meals.forEach { meal ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF8FAF9))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (meal.loggedViaAiSnap) "${meal.foodName} (AI Snap)" else meal.foodName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${meal.servingDescription} • P:${meal.proteinGrams.roundToInt()}g C:${meal.carbsGrams.roundToInt()}g F:${meal.fatGrams.roundToInt()}g",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${meal.calories} kcal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onDeleteMeal(meal) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualFoodPickerDialog(
    mealType: MealType,
    onDismiss: () -> Unit,
    onSelect: (FoodCatalogItem, Double) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("1.0") }
    val results = remember(query) { FoodCatalog.search(query) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to ${mealType.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search Indian & global foods") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = servings,
                    onValueChange = { servings = it },
                    label = { Text("Servings multiplier (e.g. 1.0, 1.5)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(results) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val mult = servings.toDoubleOrNull()?.coerceIn(0.25, 10.0) ?: 1.0
                                    onSelect(item, mult)
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(item.serving, fontSize = 11.sp, color = TextSecondary)
                            }
                            Text("${item.calories} kcal", fontWeight = FontWeight.Bold, color = BrandEmerald, fontSize = 13.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkoutLogDialog(
    onDismiss: () -> Unit,
    onLog: (WorkoutPreset, Int) -> Unit
) {
    var selected by remember { mutableStateOf(WorkoutCatalog.presets.first()) }
    var duration by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Workout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyColumn(modifier = Modifier.height(180.dp)) {
                    items(WorkoutCatalog.presets) { preset ->
                        FilterChip(
                            selected = preset == selected,
                            onClick = { selected = preset },
                            label = { Text("${preset.name} (${preset.category})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Duration (minutes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onLog(selected, duration.toIntOrNull()?.coerceIn(5, 300) ?: 30) }) {
                Text("Log Session")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SleepLogDialog(
    currentHours: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var hoursText by remember { mutableStateOf(if (currentHours > 0) currentHours.toString() else "7.5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Sleep") },
        text = {
            OutlinedTextField(
                value = hoursText,
                onValueChange = { hoursText = it },
                label = { Text("Hours slept (e.g. 7.5)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(hoursText.toDoubleOrNull() ?: 7.5) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
