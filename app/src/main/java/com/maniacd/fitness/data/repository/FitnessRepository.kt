package com.maniacd.fitness.data.repository

import com.maniacd.fitness.data.local.AppDatabase
import com.maniacd.fitness.data.local.DailyMetricsEntity
import com.maniacd.fitness.data.local.MealLogEntity
import com.maniacd.fitness.data.local.UserProfileEntity
import com.maniacd.fitness.data.local.WeightLogEntity
import com.maniacd.fitness.data.local.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FitnessRepository(database: AppDatabase) {

    private val dao = database.fitnessDao()

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun observeMealsForDate(dateEpochDay: Long): Flow<List<MealLogEntity>> =
        dao.observeMealsForDate(dateEpochDay)

    fun observeLast7DaysMeals(): Flow<List<MealLogEntity>> =
        dao.observeMealsSince(todayEpochDay() - 6)

    suspend fun logMeal(meal: MealLogEntity) {
        dao.insertMeal(meal)
    }

    suspend fun deleteMeal(meal: MealLogEntity) {
        dao.deleteMeal(meal)
    }

    fun observeDailyMetrics(dateEpochDay: Long): Flow<DailyMetricsEntity> =
        dao.observeDailyMetrics(dateEpochDay).map { it ?: DailyMetricsEntity(dateEpochDay = dateEpochDay) }

    suspend fun adjustWater(dateEpochDay: Long, delta: Int) {
        val current = dao.getDailyMetricsOnce(dateEpochDay) ?: DailyMetricsEntity(dateEpochDay)
        val updated = current.copy(waterGlasses = (current.waterGlasses + delta).coerceIn(0, 30))
        dao.upsertDailyMetrics(updated)
    }

    suspend fun addSteps(dateEpochDay: Long, deltaSteps: Int) {
        val current = dao.getDailyMetricsOnce(dateEpochDay) ?: DailyMetricsEntity(dateEpochDay)
        val updated = current.copy(steps = (current.steps + deltaSteps).coerceIn(0, 100_000))
        dao.upsertDailyMetrics(updated)
    }

    suspend fun setSleepHours(dateEpochDay: Long, hours: Double) {
        val current = dao.getDailyMetricsOnce(dateEpochDay) ?: DailyMetricsEntity(dateEpochDay)
        val updated = current.copy(sleepHours = hours.coerceIn(0.0, 24.0))
        dao.upsertDailyMetrics(updated)
    }

    fun observeWorkoutsForDate(dateEpochDay: Long): Flow<List<WorkoutLogEntity>> =
        dao.observeWorkoutsForDate(dateEpochDay)

    fun observeRecentWorkouts(): Flow<List<WorkoutLogEntity>> =
        dao.observeRecentWorkouts()

    suspend fun logWorkout(workout: WorkoutLogEntity) {
        dao.insertWorkout(workout)
    }

    suspend fun deleteWorkout(workout: WorkoutLogEntity) {
        dao.deleteWorkout(workout)
    }

    fun observeWeightHistory(): Flow<List<WeightLogEntity>> = dao.observeWeightHistory()

    suspend fun logWeight(weightKg: Double, note: String = "") {
        val today = todayEpochDay()
        dao.insertWeight(WeightLogEntity(dateEpochDay = today, weightKg = weightKg, note = note))
        val profile = dao.getUserProfileOnce() ?: UserProfileEntity()
        dao.upsertUserProfile(profile.copy(currentWeightKg = weightKg))
    }

    fun observeUserProfile(): Flow<UserProfileEntity> =
        dao.observeUserProfile().map { it ?: UserProfileEntity() }

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.upsertUserProfile(profile)
    }
}
