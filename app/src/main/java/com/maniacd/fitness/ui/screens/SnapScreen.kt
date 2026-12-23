package com.maniacd.fitness.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.maniacd.fitness.ai.FoodAnalysisResult
import com.maniacd.fitness.data.local.MealType
import com.maniacd.fitness.data.security.AiConfigState
import com.maniacd.fitness.ui.components.AiLockedGateCard
import com.maniacd.fitness.ui.theme.AccentCoral
import com.maniacd.fitness.ui.theme.BrandEmerald
import com.maniacd.fitness.ui.theme.BrandObsidian
import com.maniacd.fitness.ui.theme.TextSecondary
import com.maniacd.fitness.viewmodel.SnapUiState
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SnapScreen(
    aiConfig: AiConfigState,
    snapState: SnapUiState,
    onImageSelected: (Uri) -> Unit,
    onAnalyze: (Context, String) -> Unit,
    onLogResult: (FoodAnalysisResult, MealType, Double) -> Unit,
    onReset: () -> Unit,
    onNavigateToApiKeys: () -> Unit
) {
    // STRICT BYOK GATE: Food Snapshot AI only works after user supplies their own API key.
    if (!aiConfig.isAiUnlocked) {
        AiLockedGateCard(
            featureTitle = "AI Food Snap",
            featureDescription = "Snap a photo of your plate to get instant calories, macros, and a nutrition score powered by your own AI key.",
            onNavigateToApiKeys = onNavigateToApiKeys
        )
        return
    }

    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var portionMultiplier by remember { mutableStateOf(1.0) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onImageSelected(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempSnapUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("AI Food Snap", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Powered by your ${aiConfig.activeProvider.displayName} key (${aiConfig.activeModel})",
                style = MaterialTheme.typography.labelMedium
            )
        }

        // Camera / Gallery Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandObsidian),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Take Photo")
                }
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
            }
        }

        // Preview + Analyze Trigger
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (snapState.selectedImageUri != null) {
                        AsyncImage(
                            model = snapState.selectedImageUri,
                            contentDescription = "Food Snapshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF1F5F3)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Capture or choose a meal photo to analyze",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Optional hint (e.g. '2 rotis + low-oil dal')") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { onAnalyze(context, note) },
                        enabled = snapState.selectedImageUri != null && !snapState.isAnalyzing,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (snapState.isAnalyzing) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Analyzing macros...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Analyze Meal with AI", fontWeight = FontWeight.Bold)
                        }
                    }

                    snapState.errorMessage?.let { err ->
                        Text(text = err, color = AccentCoral, fontSize = 13.sp)
                    }
                }
            }
        }

        // Analysis Result Card
        snapState.analysisResult?.let { result ->
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(result.foodName, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${result.servingDescription} • Confidence: ${result.confidence}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandEmerald.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${result.healthScoreOutOf10}/10",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandEmerald
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MacroPill("Calories", "${(result.calories * portionMultiplier).roundToInt()}")
                            MacroPill("Protein", "${(result.proteinGrams * portionMultiplier).roundToInt()}g")
                            MacroPill("Carbs", "${(result.carbsGrams * portionMultiplier).roundToInt()}g")
                            MacroPill("Fat", "${(result.fatGrams * portionMultiplier).roundToInt()}g")
                        }

                        Text(
                            text = "Coach Tip: ${result.coachTip}",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Text("Portion size:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.5, 1.0, 1.5, 2.0).forEach { mult ->
                                FilterChip(
                                    selected = portionMultiplier == mult,
                                    onClick = { portionMultiplier = mult },
                                    label = { Text("${mult}x") }
                                )
                            }
                        }

                        Text("Log to meal:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MealType.entries) { slot ->
                                FilterChip(
                                    selected = selectedMealType == slot,
                                    onClick = { selectedMealType = slot },
                                    label = { Text(slot.displayName) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onLogResult(result, selectedMealType, portionMultiplier) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandObsidian),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Log to Today", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onReset,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Clear")
                            }
                        }

                        snapState.loggedConfirmation?.let { msg ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(18.dp))
                                Text(msg, color = BrandEmerald, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF3F6F5))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = BrandObsidian)
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}

private fun createTempSnapUri(context: Context): Uri {
    val dir = File(context.cacheDir, "snaps").apply { mkdirs() }
    val file = File(dir, "snap_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
