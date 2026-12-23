package com.maniacd.fitness.ai

data class FoodAnalysisResult(
    val foodName: String,
    val servingDescription: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double,
    val healthScoreOutOf10: Int,
    val confidence: String,
    val coachTip: String
)

data class CoachMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed class AiResult<out T> {
    data class Success<T>(val data: T) : AiResult<T>()
    data class Locked(val reason: String = "Add your own API key in the API Keys tab to unlock AI features.") : AiResult<Nothing>()
    data class Error(val message: String) : AiResult<Nothing>()
}
