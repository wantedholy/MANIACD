package com.maniacd.fitness.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.maniacd.fitness.ai.AiResult
import com.maniacd.fitness.ai.AiServiceRouter
import com.maniacd.fitness.ai.CoachMessage
import com.maniacd.fitness.ai.FoodAnalysisResult
import com.maniacd.fitness.ai.ImageUtils
import com.maniacd.fitness.data.local.DailyMetricsEntity
import com.maniacd.fitness.data.local.FoodCatalogItem
import com.maniacd.fitness.data.local.MealLogEntity
import com.maniacd.fitness.data.local.MealType
import com.maniacd.fitness.data.local.UserProfileEntity
import com.maniacd.fitness.data.local.WeightLogEntity
import com.maniacd.fitness.data.local.WorkoutCatalog
import com.maniacd.fitness.data.local.WorkoutLogEntity
import com.maniacd.fitness.data.local.WorkoutPreset
import com.maniacd.fitness.data.repository.FitnessRepository
import com.maniacd.fitness.data.security.AiConfigState
import com.maniacd.fitness.data.security.AiProvider
import com.maniacd.fitness.data.security.ApiKeyVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class DashboardUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val meals: List<MealLogEntity> = emptyList(),
    val metrics: DailyMetricsEntity = DailyMetricsEntity(0),
    val workouts: List<WorkoutLogEntity> = emptyList(),
    val recentWorkouts: List<WorkoutLogEntity> = emptyList(),
    val weightHistory: List<WeightLogEntity> = emptyList(),
    val last7DaysMeals: List<MealLogEntity> = emptyList()
) {
    val caloriesEaten: Int get() = meals.sumOf { it.calories }
    val caloriesBurned: Int get() = workouts.sumOf { it.caloriesBurned } + (metrics.steps * 0.04).roundToInt()
    val caloriesRemaining: Int get() = (profile.dailyCalorieGoal - caloriesEaten + caloriesBurned)
    val proteinEaten: Double get() = meals.sumOf { it.proteinGrams }
    val carbsEaten: Double get() = meals.sumOf { it.carbsGrams }
    val fatEaten: Double get() = meals.sumOf { it.fatGrams }
    val fiberEaten: Double get() = meals.sumOf { it.fiberGrams }
    val bmi: Double
        get() {
            val hMeters = profile.heightCm / 100.0
            return if (hMeters > 0) profile.currentWeightKg / (hMeters * hMeters) else 0.0
        }
}

data class SnapUiState(
    val selectedImageUri: Uri? = null,
    val isAnalyzing: Boolean = false,
    val analysisResult: FoodAnalysisResult? = null,
    val errorMessage: String? = null,
    val loggedConfirmation: String? = null
)

data class KeyTestState(
    val isTesting: Boolean = false,
    val statusMessage: String? = null,
    val isSuccess: Boolean? = null
)

class ManiacdViewModel(
    private val repository: FitnessRepository,
    private val apiKeyVault: ApiKeyVault,
    private val aiServiceRouter: AiServiceRouter
) : ViewModel() {

    private val today = repository.todayEpochDay()

    val aiConfig: StateFlow<AiConfigState> = apiKeyVault.state

    val dashboardState: StateFlow<DashboardUiState> = combine(
        repository.observeUserProfile(),
        repository.observeMealsForDate(today),
        repository.observeDailyMetrics(today),
        repository.observeWorkoutsForDate(today),
        repository.observeRecentWorkouts(),
        repository.observeWeightHistory(),
        repository.observeLast7DaysMeals()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        DashboardUiState(
            profile = values[0] as UserProfileEntity,
            meals = values[1] as List<MealLogEntity>,
            metrics = values[2] as DailyMetricsEntity,
            workouts = values[3] as List<WorkoutLogEntity>,
            recentWorkouts = values[4] as List<WorkoutLogEntity>,
            weightHistory = values[5] as List<WeightLogEntity>,
            last7DaysMeals = values[6] as List<MealLogEntity>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(metrics = DailyMetricsEntity(today))
    )

    private val _snapState = MutableStateFlow(SnapUiState())
    val snapState: StateFlow<SnapUiState> = _snapState.asStateFlow()

    private val _coachMessages = MutableStateFlow(
        listOf(
            CoachMessage(
                isUser = false,
                text = "Hey! I'm your MANIAC'D AI Coach. Ask me for meal swaps, protein targets, workout plans, or feedback on today's log."
            )
        )
    )
    val coachMessages: StateFlow<List<CoachMessage>> = _coachMessages.asStateFlow()

    private val _isCoachTyping = MutableStateFlow(false)
    val isCoachTyping: StateFlow<Boolean> = _isCoachTyping.asStateFlow()

    private val _keyTestState = MutableStateFlow(KeyTestState())
    val keyTestState: StateFlow<KeyTestState> = _keyTestState.asStateFlow()

    // ----- Offline Fitness Tracking Actions -----

    fun logCatalogFood(item: FoodCatalogItem, mealType: MealType, servings: Double) {
        viewModelScope.launch {
            repository.logMeal(
                MealLogEntity(
                    dateEpochDay = today,
                    mealType = mealType.name,
                    foodName = item.name,
                    servingDescription = "${String.format("%.1f", servings)} x ${item.serving}",
                    calories = (item.calories * servings).roundToInt(),
                    proteinGrams = item.proteinG * servings,
                    carbsGrams = item.carbsG * servings,
                    fatGrams = item.fatG * servings,
                    fiberGrams = item.fiberG * servings,
                    loggedViaAiSnap = false
                )
            )
        }
    }

    fun logCustomFood(
        name: String,
        serving: String,
        mealType: MealType,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        fiber: Double
    ) {
        viewModelScope.launch {
            repository.logMeal(
                MealLogEntity(
                    dateEpochDay = today,
                    mealType = mealType.name,
                    foodName = name.trim(),
                    servingDescription = serving.ifBlank { "1 serving" },
                    calories = calories.coerceAtLeast(0),
                    proteinGrams = protein.coerceAtLeast(0.0),
                    carbsGrams = carbs.coerceAtLeast(0.0),
                    fatGrams = fat.coerceAtLeast(0.0),
                    fiberGrams = fiber.coerceAtLeast(0.0),
                    loggedViaAiSnap = false
                )
            )
        }
    }

    fun deleteMeal(meal: MealLogEntity) {
        viewModelScope.launch { repository.deleteMeal(meal) }
    }

    fun adjustWater(delta: Int) {
        viewModelScope.launch { repository.adjustWater(today, delta) }
    }

    fun addSteps(delta: Int) {
        viewModelScope.launch { repository.addSteps(today, delta) }
    }

    fun updateSleep(hours: Double) {
        viewModelScope.launch { repository.setSleepHours(today, hours) }
    }

    fun logWorkout(preset: WorkoutPreset, durationMinutes: Int) {
        viewModelScope.launch {
            val weight = dashboardState.value.profile.currentWeightKg
            val burned = WorkoutCatalog.estimateCalories(preset.met, weight, durationMinutes)
            repository.logWorkout(
                WorkoutLogEntity(
                    dateEpochDay = today,
                    workoutName = preset.name,
                    category = preset.category,
                    durationMinutes = durationMinutes,
                    caloriesBurned = burned
                )
            )
        }
    }

    fun deleteWorkout(workout: WorkoutLogEntity) {
        viewModelScope.launch { repository.deleteWorkout(workout) }
    }

    fun logWeight(weightKg: Double, note: String = "") {
        viewModelScope.launch { repository.logWeight(weightKg, note) }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch { repository.saveUserProfile(profile) }
    }

    // ----- BYOK AI Food Snapshot Actions -----

    fun onFoodImageSelected(uri: Uri) {
        _snapState.value = SnapUiState(selectedImageUri = uri)
    }

    fun analyzeSelectedFoodImage(context: Context, optionalNote: String) {
        val uri = _snapState.value.selectedImageUri ?: return
        viewModelScope.launch {
            _snapState.value = _snapState.value.copy(
                isAnalyzing = true,
                errorMessage = null,
                loggedConfirmation = null
            )
            val jpeg = ImageUtils.uriToCompressedJpeg(context, uri)
            if (jpeg == null) {
                _snapState.value = _snapState.value.copy(
                    isAnalyzing = false,
                    errorMessage = "Could not read the selected image."
                )
                return@launch
            }
            when (val result = aiServiceRouter.analyzeFoodSnapshot(jpeg, optionalNote)) {
                is AiResult.Success -> {
                    _snapState.value = _snapState.value.copy(
                        isAnalyzing = false,
                        analysisResult = result.data,
                        errorMessage = null
                    )
                }
                is AiResult.Locked -> {
                    _snapState.value = _snapState.value.copy(
                        isAnalyzing = false,
                        errorMessage = result.reason
                    )
                }
                is AiResult.Error -> {
                    _snapState.value = _snapState.value.copy(
                        isAnalyzing = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun logSnapResult(result: FoodAnalysisResult, mealType: MealType, multiplier: Double) {
        viewModelScope.launch {
            repository.logMeal(
                MealLogEntity(
                    dateEpochDay = today,
                    mealType = mealType.name,
                    foodName = result.foodName,
                    servingDescription = if (multiplier == 1.0) result.servingDescription
                    else "${String.format("%.1f", multiplier)} x ${result.servingDescription}",
                    calories = (result.calories * multiplier).roundToInt(),
                    proteinGrams = result.proteinGrams * multiplier,
                    carbsGrams = result.carbsGrams * multiplier,
                    fatGrams = result.fatGrams * multiplier,
                    fiberGrams = result.fiberGrams * multiplier,
                    loggedViaAiSnap = true
                )
            )
            _snapState.value = _snapState.value.copy(
                loggedConfirmation = "Logged ${result.foodName} to ${mealType.displayName}!"
            )
        }
    }

    fun resetSnap() {
        _snapState.value = SnapUiState()
    }

    // ----- BYOK AI Coach Actions -----

    fun askCoach(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isCoachTyping.value) return

        val updatedHistory = _coachMessages.value + CoachMessage(isUser = true, text = trimmed)
        _coachMessages.value = updatedHistory
        _isCoachTyping.value = true

        viewModelScope.launch {
            val d = dashboardState.value
            val summary = buildString {
                appendLine("Name: ${d.profile.name}, Weight: ${d.profile.currentWeightKg}kg (Goal: ${d.profile.targetWeightKg}kg), Height: ${d.profile.heightCm}cm")
                appendLine("Calories today: ${d.caloriesEaten} / ${d.profile.dailyCalorieGoal} kcal (Burned: ${d.caloriesBurned} kcal)")
                appendLine("Macros today: Protein ${d.proteinEaten.roundToInt()}/${d.profile.dailyProteinGoalG}g, Carbs ${d.carbsEaten.roundToInt()}/${d.profile.dailyCarbsGoalG}g, Fat ${d.fatEaten.roundToInt()}/${d.profile.dailyFatGoalG}g, Fiber ${d.fiberEaten.roundToInt()}/${d.profile.dailyFiberGoalG}g")
                appendLine("Water: ${d.metrics.waterGlasses}/${d.profile.dailyWaterGoalGlasses} glasses, Steps: ${d.metrics.steps}/${d.profile.dailyStepsGoal}, Sleep: ${d.metrics.sleepHours}h")
                if (d.meals.isNotEmpty()) {
                    appendLine("Meals logged today: ${d.meals.joinToString { "${it.foodName} (${it.calories} kcal)" }}")
                }
            }

            when (val res = aiServiceRouter.sendCoachPrompt(trimmed, summary, updatedHistory.dropLast(1))) {
                is AiResult.Success -> {
                    _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = res.data)
                }
                is AiResult.Locked -> {
                    _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = res.reason)
                }
                is AiResult.Error -> {
                    _coachMessages.value = _coachMessages.value + CoachMessage(isUser = false, text = "AI Error: ${res.message}")
                }
            }
            _isCoachTyping.value = false
        }
    }

    // ----- API Key Vault Management -----

    fun selectProvider(provider: AiProvider) {
        apiKeyVault.setActiveProvider(provider)
        _keyTestState.value = KeyTestState()
    }

    fun selectModel(provider: AiProvider, model: String) {
        apiKeyVault.setModel(provider, model)
    }

    fun saveApiKey(provider: AiProvider, key: String) {
        apiKeyVault.saveApiKey(provider, key)
        _keyTestState.value = KeyTestState(
            statusMessage = "Key saved locally in encrypted vault.",
            isSuccess = true
        )
    }

    fun removeApiKey(provider: AiProvider) {
        apiKeyVault.clearApiKey(provider)
        _keyTestState.value = KeyTestState(
            statusMessage = "API key removed. AI features are now locked.",
            isSuccess = null
        )
    }

    fun testProviderKey(provider: AiProvider, key: String, model: String) {
        viewModelScope.launch {
            _keyTestState.value = KeyTestState(isTesting = true, statusMessage = "Testing ${provider.displayName}...")
            when (val res = aiServiceRouter.testConnection(provider, key, model)) {
                is AiResult.Success -> {
                    apiKeyVault.saveApiKey(provider, key)
                    _keyTestState.value = KeyTestState(
                        isTesting = false,
                        statusMessage = res.data,
                        isSuccess = true
                    )
                }
                is AiResult.Error -> {
                    _keyTestState.value = KeyTestState(
                        isTesting = false,
                        statusMessage = res.message,
                        isSuccess = false
                    )
                }
                is AiResult.Locked -> {
                    _keyTestState.value = KeyTestState(
                        isTesting = false,
                        statusMessage = res.reason,
                        isSuccess = false
                    )
                }
            }
        }
    }

    class Factory(
        private val repository: FitnessRepository,
        private val apiKeyVault: ApiKeyVault,
        private val aiServiceRouter: AiServiceRouter
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ManiacdViewModel(repository, apiKeyVault, aiServiceRouter) as T
        }
    }
}
