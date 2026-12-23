package com.maniacd.fitness.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MealType(val displayName: String, val defaultShare: Double) {
    BREAKFAST("Breakfast", 0.25),
    MORNING_SNACK("Morning Snack", 0.10),
    LUNCH("Lunch", 0.30),
    EVENING_SNACK("Evening Snack", 0.10),
    DINNER("Dinner", 0.25)
}

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val mealType: String,
    val foodName: String,
    val servingDescription: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double,
    val loggedViaAiSnap: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_metrics")
data class DailyMetricsEntity(
    @PrimaryKey val dateEpochDay: Long,
    val waterGlasses: Int = 0,
    val steps: Int = 0,
    val sleepHours: Double = 0.0
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val workoutName: String,
    val category: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val weightKg: Double,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 26,
    val heightCm: Double = 172.0,
    val currentWeightKg: Double = 72.0,
    val targetWeightKg: Double = 67.0,
    val dailyCalorieGoal: Int = 2000,
    val dailyProteinGoalG: Int = 120,
    val dailyCarbsGoalG: Int = 220,
    val dailyFatGoalG: Int = 65,
    val dailyFiberGoalG: Int = 30,
    val dailyWaterGoalGlasses: Int = 10,
    val dailyStepsGoal: Int = 8000,
    val dailySleepGoalHours: Double = 7.5
)
