package com.maniacd.fitness.ai

import android.util.Base64
import com.maniacd.fitness.data.security.AiProvider
import com.maniacd.fitness.data.security.ApiKeyVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Routes Food Snapshot Vision analysis and AI Coach chat directly from the user's device
 * to their chosen AI provider using ONLY the user's own API key.
 */
class AiServiceRouter(
    private val apiKeyVault: ApiKeyVault
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(provider: AiProvider, apiKey: String, model: String): AiResult<String> =
        withContext(Dispatchers.IO) {
            val trimmed = apiKey.trim()
            if (trimmed.length < 10) {
                return@withContext AiResult.Error("Please enter a valid API key first.")
            }
            try {
                val reply = sendTextRequest(
                    provider = provider,
                    apiKey = trimmed,
                    model = model,
                    systemPrompt = "You are a connectivity test endpoint.",
                    userPrompt = "Reply with exactly: MANIAC'D AI Ready"
                )
                AiResult.Success("Connected to ${provider.displayName} ($model): ${reply.take(60)}")
            } catch (e: Exception) {
                AiResult.Error(e.message ?: "Connection failed")
            }
        }

    suspend fun analyzeFoodSnapshot(
        jpegBytes: ByteArray,
        optionalNote: String = ""
    ): AiResult<FoodAnalysisResult> = withContext(Dispatchers.IO) {
        val config = apiKeyVault.state.value
        if (!config.isAiUnlocked) {
            return@withContext AiResult.Locked()
        }

        val base64Image = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        val prompt = buildString {
            appendLine("Analyze the food in this photograph as a registered sports nutritionist.")
            if (optionalNote.isNotBlank()) {
                appendLine("User note about portion/ingredients: $optionalNote")
            }
            appendLine("Return ONLY raw valid JSON (no markdown fences, no commentary) with exact keys:")
            appendLine("""
            {
              "foodName": "Short clear dish name",
              "servingDescription": "Estimated visible portion e.g. 1 bowl (250g)",
              "calories": 420,
              "proteinGrams": 22.5,
              "carbsGrams": 45.0,
              "fatGrams": 14.0,
              "fiberGrams": 6.0,
              "healthScoreOutOf10": 8,
              "confidence": "High | Medium | Low",
              "coachTip": "One practical 1-sentence nutrition tip for this meal."
            }
            """.trimIndent())
        }

        try {
            val rawResponse = sendVisionRequest(
                provider = config.activeProvider,
                apiKey = config.activeApiKey,
                model = config.activeModel,
                prompt = prompt,
                base64Jpeg = base64Image
            )
            val parsed = parseFoodAnalysisJson(rawResponse)
            AiResult.Success(parsed)
        } catch (e: Exception) {
            AiResult.Error(e.message ?: "Could not analyze food photo.")
        }
    }

    suspend fun sendCoachPrompt(
        userMessage: String,
        dailyContextSummary: String,
        recentHistory: List<CoachMessage>
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val config = apiKeyVault.state.value
        if (!config.isAiUnlocked) {
            return@withContext AiResult.Locked()
        }

        val systemPrompt = """
            You are MANIAC'D AI Coach, a supportive, no-nonsense personal nutritionist and fitness coach
            (inspired by HealthifyMe's Ria). Keep answers practical, concise (3-6 sentences or tight bullets),
            and tailored to the user's live fitness data below. Give realistic Indian and global food suggestions
            when appropriate. Never diagnose medical conditions.

            LIVE USER FITNESS CONTEXT:
            $dailyContextSummary
        """.trimIndent()

        val conversationPrompt = buildString {
            recentHistory.takeLast(6).forEach { msg ->
                appendLine(if (msg.isUser) "User: ${msg.text}" else "Coach: ${msg.text}")
            }
            append("User: $userMessage")
        }

        try {
            val reply = sendTextRequest(
                provider = config.activeProvider,
                apiKey = config.activeApiKey,
                model = config.activeModel,
                systemPrompt = systemPrompt,
                userPrompt = conversationPrompt
            )
            AiResult.Success(reply.trim())
        } catch (e: Exception) {
            AiResult.Error(e.message ?: "Coach request failed.")
        }
    }

    private fun sendTextRequest(
        provider: AiProvider,
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String
    ): String {
        return when (provider) {
            AiProvider.GEMINI -> callGemini(apiKey, model, systemPrompt, userPrompt, null)
            AiProvider.OPENAI -> callOpenAi(apiKey, model, systemPrompt, userPrompt, null)
            AiProvider.ANTHROPIC -> callAnthropic(apiKey, model, systemPrompt, userPrompt, null)
        }
    }

    private fun sendVisionRequest(
        provider: AiProvider,
        apiKey: String,
        model: String,
        prompt: String,
        base64Jpeg: String
    ): String {
        val sys = "You are a precise nutrition vision model. Respond with valid JSON only."
        return when (provider) {
            AiProvider.GEMINI -> callGemini(apiKey, model, sys, prompt, base64Jpeg)
            AiProvider.OPENAI -> callOpenAi(apiKey, model, sys, prompt, base64Jpeg)
            AiProvider.ANTHROPIC -> callAnthropic(apiKey, model, sys, prompt, base64Jpeg)
        }
    }

    private fun callGemini(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        base64Jpeg: String?
    ): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val parts = JSONArray().apply {
            put(JSONObject().put("text", userPrompt))
            if (base64Jpeg != null) {
                put(
                    JSONObject().put(
                        "inline_data",
                        JSONObject()
                            .put("mime_type", "image/jpeg")
                            .put("data", base64Jpeg)
                    )
                )
            }
        }
        val bodyJson = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            put("generationConfig", JSONObject().put("temperature", 0.3))
        }

        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        val responseStr = executeOrThrow(request, "Gemini")
        val root = JSONObject(responseStr)
        val candidates = root.optJSONArray("candidates")
            ?: throw IllegalStateException("Gemini returned no candidates.")
        val content = candidates.getJSONObject(0).getJSONObject("content")
        val resParts = content.getJSONArray("parts")
        return resParts.getJSONObject(0).getString("text")
    }

    private fun callOpenAi(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        base64Jpeg: String?
    ): String {
        val url = "https://api.openai.com/v1/chat/completions"
        val userContent: Any = if (base64Jpeg != null) {
            JSONArray().apply {
                put(JSONObject().put("type", "text").put("text", userPrompt))
                put(
                    JSONObject()
                        .put("type", "image_url")
                        .put(
                            "image_url",
                            JSONObject().put("url", "data:image/jpeg;base64,$base64Jpeg")
                        )
                )
            }
        } else {
            userPrompt
        }

        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            put(JSONObject().put("role", "user").put("content", userContent))
        }

        val bodyJson = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.3)
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        val responseStr = executeOrThrow(request, "OpenAI")
        val root = JSONObject(responseStr)
        return root.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
    }

    private fun callAnthropic(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        base64Jpeg: String?
    ): String {
        val url = "https://api.anthropic.com/v1/messages"
        val contentArray = JSONArray().apply {
            if (base64Jpeg != null) {
                put(
                    JSONObject()
                        .put("type", "image")
                        .put(
                            "source",
                            JSONObject()
                                .put("type", "base64")
                                .put("media_type", "image/jpeg")
                                .put("data", base64Jpeg)
                        )
                )
            }
            put(JSONObject().put("type", "text").put("text", userPrompt))
        }

        val bodyJson = JSONObject().apply {
            put("model", model)
            put("max_tokens", 1024)
            put("system", systemPrompt)
            put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", contentArray)))
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        val responseStr = executeOrThrow(request, "Anthropic")
        val root = JSONObject(responseStr)
        val content = root.getJSONArray("content")
        return content.getJSONObject(0).getString("text")
    }

    private fun executeOrThrow(request: Request, providerLabel: String): String {
        httpClient.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = runCatching {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifBlank { raw.take(180) }
                throw IllegalStateException("$providerLabel HTTP ${response.code}: $detail")
            }
            return raw
        }
    }

    private fun parseFoodAnalysisJson(raw: String): FoodAnalysisResult {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start == -1 || end <= start) {
            throw IllegalStateException("AI response was not structured JSON. Please retry.")
        }
        val obj = JSONObject(raw.substring(start, end + 1))
        return FoodAnalysisResult(
            foodName = obj.optString("foodName", "Analyzed Meal"),
            servingDescription = obj.optString("servingDescription", "1 serving"),
            calories = obj.optInt("calories", 250).coerceAtLeast(0),
            proteinGrams = obj.optDouble("proteinGrams", 10.0).coerceAtLeast(0.0),
            carbsGrams = obj.optDouble("carbsGrams", 25.0).coerceAtLeast(0.0),
            fatGrams = obj.optDouble("fatGrams", 8.0).coerceAtLeast(0.0),
            fiberGrams = obj.optDouble("fiberGrams", 3.0).coerceAtLeast(0.0),
            healthScoreOutOf10 = obj.optInt("healthScoreOutOf10", 7).coerceIn(1, 10),
            confidence = obj.optString("confidence", "Medium"),
            coachTip = obj.optString("coachTip", "Pair with lean protein or fiber for steady energy.")
        )
    }
}
