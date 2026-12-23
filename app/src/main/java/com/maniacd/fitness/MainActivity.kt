package com.maniacd.fitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.maniacd.fitness.ui.ManiacdRootApp
import com.maniacd.fitness.ui.theme.ManiacdTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ManiacdApp
        setContent {
            ManiacdTheme {
                ManiacdRootApp(
                    repository = app.fitnessRepository,
                    apiKeyVault = app.apiKeyVault,
                    aiServiceRouter = app.aiServiceRouter
                )
            }
        }
    }
}
