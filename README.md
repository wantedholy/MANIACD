# MANIAC'D — BYOK AI Fitness Tracker (Android)

**MANIAC'D** is a native Android fitness tracking app (Kotlin + Jetpack Compose + Material 3 + Room) inspired by **HealthifyMe's** daily calorie, macro, and habit tracking UX, built around a **Bring Your Own API Key (BYOK)** AI architecture.

## How the BYOK Twist Works
- **100% Offline Core Tracking**: Manual food logging (with a built-in Indian + Global nutrition catalog), daily calorie budget ring, macro progress bars (Protein, Carbs, Fat, Fiber), Water, Steps, Sleep, Workouts, and Weight trend chart work out of the box with **zero API key**.
- **Strictly Gated AI Features**: **AI Food Snap** (photo-to-macros) and **MANIAC'D AI Coach** remain locked until you enter your own API key in the **API Keys** tab.
- **Multi-Provider Support**: Plug in a key from **Google Gemini**, **OpenAI**, or **Anthropic Claude**, pick your model, and verify connectivity with the built-in **Test & Verify** button.
- **Local Encrypted Vault**: Keys are stored strictly on-device using AndroidX `EncryptedSharedPreferences` (AES-256-GCM backed by Android Keystore) and are sent only to your selected AI provider.

## Opening in Android Studio
1. Unzip `MANIACD_Android_Studio_Project.zip`.
2. Open **Android Studio** (Ladybug / Meerkat / newer with JDK 17).
3. Click **File -> Open** and select the `MANIACD` folder.
4. Wait for **Gradle Sync** to download dependencies (`Compose BOM`, `Room`, `OkHttp`, `Coil`, `Security-Crypto`).
5. Click **Run** on an Android Emulator or physical device (Android 8.0 / API 26+).

## Project Structure
- `app/src/main/java/com/maniacd/fitness/data/local/` — Room entities, DAO, database, and offline Indian + Global food & workout catalogs.
- `app/src/main/java/com/maniacd/fitness/data/security/ApiKeyVault.kt` — AES-256 encrypted BYOK storage and `isAiUnlocked` reactive gate.
- `app/src/main/java/com/maniacd/fitness/ai/AiServiceRouter.kt` — Direct multimodal Vision + Chat HTTP clients for Gemini, OpenAI, and Anthropic.
- `app/src/main/java/com/maniacd/fitness/ui/screens/` — `HomeScreen`, `SnapScreen`, `CoachScreen`, `ProgressScreen`, and `ApiKeysScreen`.
