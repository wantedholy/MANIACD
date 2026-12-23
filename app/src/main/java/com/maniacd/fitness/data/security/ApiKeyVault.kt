package com.maniacd.fitness.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AiProvider(
    val id: String,
    val displayName: String,
    val defaultModel: String,
    val availableModels: List<String>,
    val keyHint: String,
    val consoleUrl: String
) {
    GEMINI(
        id = "gemini",
        displayName = "Google Gemini",
        defaultModel = "gemini-2.5-flash",
        availableModels = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.0-flash"),
        keyHint = "AIzaSy...",
        consoleUrl = "aistudio.google.com/apikey"
    ),
    OPENAI(
        id = "openai",
        displayName = "OpenAI",
        defaultModel = "gpt-4o-mini",
        availableModels = listOf("gpt-4o-mini", "gpt-4o"),
        keyHint = "sk-proj-...",
        consoleUrl = "platform.openai.com/api-keys"
    ),
    ANTHROPIC(
        id = "anthropic",
        displayName = "Anthropic Claude",
        defaultModel = "claude-3-5-haiku-latest",
        availableModels = listOf("claude-3-5-haiku-latest", "claude-3-5-sonnet-latest"),
        keyHint = "sk-ant-...",
        consoleUrl = "console.anthropic.com/settings/keys"
    );

    companion object {
        fun fromId(id: String?): AiProvider =
            entries.firstOrNull { it.id == id } ?: GEMINI
    }
}

data class AiConfigState(
    val activeProvider: AiProvider = AiProvider.GEMINI,
    val selectedModels: Map<AiProvider, String> = AiProvider.entries.associateWith { it.defaultModel },
    val savedKeys: Map<AiProvider, String> = emptyMap()
) {
    val activeApiKey: String
        get() = savedKeys[activeProvider].orEmpty().trim()

    val activeModel: String
        get() = selectedModels[activeProvider] ?: activeProvider.defaultModel

    /**
     * Core MANIAC'D rule: AI features (Food Snap, AI Coach) are strictly unlocked
     * ONLY when the user has supplied an API key for the active provider.
     */
    val isAiUnlocked: Boolean
        get() = activeApiKey.length >= 10
}

class ApiKeyVault(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context)

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<AiConfigState> = _state.asStateFlow()

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            // Fallback for emulators or devices with broken Keystore state
            context.getSharedPreferences("${PREFS_NAME}_fallback", Context.MODE_PRIVATE)
        }
    }

    private fun loadState(): AiConfigState {
        val active = AiProvider.fromId(prefs.getString(KEY_ACTIVE_PROVIDER, AiProvider.GEMINI.id))
        val keys = AiProvider.entries.associateWith { provider ->
            prefs.getString(keyPrefName(provider), "").orEmpty()
        }
        val models = AiProvider.entries.associateWith { provider ->
            prefs.getString(modelPrefName(provider), provider.defaultModel) ?: provider.defaultModel
        }
        return AiConfigState(
            activeProvider = active,
            selectedModels = models,
            savedKeys = keys
        )
    }

    fun setActiveProvider(provider: AiProvider) {
        prefs.edit().putString(KEY_ACTIVE_PROVIDER, provider.id).apply()
        _state.value = loadState()
    }

    fun saveApiKey(provider: AiProvider, rawKey: String) {
        val cleaned = rawKey.trim()
        prefs.edit().putString(keyPrefName(provider), cleaned).apply()
        _state.value = loadState()
    }

    fun clearApiKey(provider: AiProvider) {
        prefs.edit().remove(keyPrefName(provider)).apply()
        _state.value = loadState()
    }

    fun setModel(provider: AiProvider, model: String) {
        prefs.edit().putString(modelPrefName(provider), model).apply()
        _state.value = loadState()
    }

    private fun keyPrefName(provider: AiProvider) = "api_key_${provider.id}"
    private fun modelPrefName(provider: AiProvider) = "model_${provider.id}"

    companion object {
        private const val PREFS_NAME = "maniacd_byok_vault"
        private const val KEY_ACTIVE_PROVIDER = "active_provider"
    }
}
