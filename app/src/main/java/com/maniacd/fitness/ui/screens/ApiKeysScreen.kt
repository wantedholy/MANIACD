package com.maniacd.fitness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maniacd.fitness.data.local.UserProfileEntity
import com.maniacd.fitness.data.security.AiConfigState
import com.maniacd.fitness.data.security.AiProvider
import com.maniacd.fitness.ui.theme.AccentAmber
import com.maniacd.fitness.ui.theme.AccentCoral
import com.maniacd.fitness.ui.theme.BrandEmerald
import com.maniacd.fitness.ui.theme.BrandObsidian
import com.maniacd.fitness.ui.theme.TextSecondary
import com.maniacd.fitness.viewmodel.KeyTestState

@Composable
fun ApiKeysScreen(
    aiConfig: AiConfigState,
    keyTestState: KeyTestState,
    profile: UserProfileEntity,
    onSelectProvider: (AiProvider) -> Unit,
    onSelectModel: (AiProvider, String) -> Unit,
    onSaveKey: (AiProvider, String) -> Unit,
    onRemoveKey: (AiProvider) -> Unit,
    onTestKey: (AiProvider, String, String) -> Unit,
    onSaveProfile: (UserProfileEntity) -> Unit
) {
    val activeProvider = aiConfig.activeProvider
    val activeModel = aiConfig.activeModel
    var keyInput by remember(activeProvider) { mutableStateOf(aiConfig.savedKeys[activeProvider].orEmpty()) }
    var showKey by remember { mutableStateOf(false) }

    LaunchedEffect(aiConfig.savedKeys[activeProvider]) {
        keyInput = aiConfig.savedKeys[activeProvider].orEmpty()
    }

    // Editable profile fields
    var name by remember(profile) { mutableStateOf(profile.name) }
    var calorieGoal by remember(profile) { mutableStateOf(profile.dailyCalorieGoal.toString()) }
    var proteinGoal by remember(profile) { mutableStateOf(profile.dailyProteinGoalG.toString()) }
    var targetWeight by remember(profile) { mutableStateOf(profile.targetWeightKg.toString()) }
    var profileSavedMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("BYOK AI Vault", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Enter your own API key to unlock AI Food Snapshots and AI Coach.",
                style = MaterialTheme.typography.labelMedium
            )
        }

        // Status Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (aiConfig.isAiUnlocked) BrandEmerald.copy(alpha = 0.14f) else AccentAmber.copy(alpha = 0.16f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (aiConfig.isAiUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (aiConfig.isAiUnlocked) BrandEmerald else Color(0xFFB45309)
                )
                Column {
                    Text(
                        text = if (aiConfig.isAiUnlocked) "AI Features Unlocked" else "AI Features Locked",
                        fontWeight = FontWeight.Bold,
                        color = BrandObsidian
                    )
                    Text(
                        text = if (aiConfig.isAiUnlocked)
                            "Active: ${activeProvider.displayName} ($activeModel)"
                        else
                            "Manual food, water, steps, sleep & workout tracking still work 100% offline.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // Provider & Key Configuration Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. Choose AI Provider", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiProvider.entries) { provider ->
                            FilterChip(
                                selected = provider == activeProvider,
                                onClick = { onSelectProvider(provider) },
                                label = { Text(provider.displayName) }
                            )
                        }
                    }

                    Text("2. Select Model", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeProvider.availableModels) { model ->
                            FilterChip(
                                selected = model == activeModel,
                                onClick = { onSelectModel(activeProvider, model) },
                                label = { Text(model, fontSize = 12.sp) }
                            )
                        }
                    }

                    Text("3. Paste Your ${activeProvider.displayName} API Key", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = "Get your key from: ${activeProvider.consoleUrl}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("${activeProvider.displayName} API Key") },
                        placeholder = { Text(activeProvider.keyHint) },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle visibility"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSaveKey(activeProvider, keyInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Key")
                        }
                        OutlinedButton(
                            onClick = { onTestKey(activeProvider, keyInput, activeModel) },
                            enabled = !keyTestState.isTesting && keyInput.trim().length >= 10,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            if (keyTestState.isTesting) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Text("Test & Verify")
                            }
                        }
                    }

                    if (aiConfig.savedKeys[activeProvider].orEmpty().isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                keyInput = ""
                                onRemoveKey(activeProvider)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete Saved Key", color = AccentCoral)
                        }
                    }

                    keyTestState.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = when (keyTestState.isSuccess) {
                                true -> BrandEmerald
                                false -> AccentCoral
                                null -> TextSecondary
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Stored locally with AES-256 EncryptedSharedPreferences. Never sent to any MANIAC'D backend.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Daily Fitness Goals Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Profile & Daily Targets", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = calorieGoal,
                            onValueChange = { calorieGoal = it.filter(Char::isDigit) },
                            label = { Text("Calorie Goal") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = proteinGoal,
                            onValueChange = { proteinGoal = it.filter(Char::isDigit) },
                            label = { Text("Protein (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = targetWeight,
                        onValueChange = { targetWeight = it },
                        label = { Text("Target Weight (kg)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    name = name.ifBlank { "Athlete" },
                                    dailyCalorieGoal = calorieGoal.toIntOrNull()?.coerceIn(1000, 6000) ?: profile.dailyCalorieGoal,
                                    dailyProteinGoalG = proteinGoal.toIntOrNull()?.coerceIn(30, 400) ?: profile.dailyProteinGoalG,
                                    targetWeightKg = targetWeight.toDoubleOrNull()?.coerceIn(30.0, 220.0) ?: profile.targetWeightKg
                                )
                            )
                            profileSavedMsg = "Targets updated!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Targets", fontWeight = FontWeight.Bold)
                    }
                    profileSavedMsg?.let {
                        Text(it, color = BrandEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
