package com.niteshkumarjha.apps.miniai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.niteshkumarjha.apps.miniai.presentation.navigation.AppNavigation
import com.niteshkumarjha.apps.miniai.ui.theme.MiniAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MiniAIApplication
        setContent {
            MiniAITheme {
                AppNavigation(
                    modelRepository = app.modelRepository,
                    experimentRepository = app.experimentRepository
                )
            }
        }
    }
}
