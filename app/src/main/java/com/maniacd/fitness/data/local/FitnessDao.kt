package com.maniacd.fitness.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // Meals
    @Query("SELECT * FROM meal_logs WHERE dateEpochDay = :dateEpochDay ORDER BY timestampMillis DESC")
    fun observeMealsForDate(dateEpochDay: Long): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateEpochDay >= :startEpochDay ORDER BY dateEpochDay ASC")
    fun observeMealsSince(startEpochDay: Long): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealLogEntity): Long

    @Delete
    suspend fun deleteMeal(meal: MealLogEntity)

    // Daily Metrics (Water, Steps, Sleep)
    @Query("SELECT * FROM daily_metrics WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun observeDailyMetrics(dateEpochDay: Long): Flow<DailyMetricsEntity?>

    @Query("SELECT * FROM daily_metrics WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getDailyMetricsOnce(dateEpochDay: Long): DailyMetricsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMetrics(metrics: DailyMetricsEntity)

    // Workouts
    @Query("SELECT * FROM workout_logs WHERE dateEpochDay = :dateEpochDay ORDER BY timestampMillis DESC")
    fun observeWorkoutsForDate(dateEpochDay: Long): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs ORDER BY timestampMillis DESC LIMIT 25")
    fun observeRecentWorkouts(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutLogEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutLogEntity)

    // Weight
    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, timestampMillis ASC")
    fun observeWeightHistory(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weight: WeightLogEntity): Long

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)
}
