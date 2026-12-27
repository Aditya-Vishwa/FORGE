package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ForgeApp
import com.example.ui.theme.ForgeTheme
import com.example.ui.viewmodel.ForgeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Initialize Firebase App Check with launch intent BEFORE setContent, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Dark pure-black edge-to-edge system bars
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )

        val app = application as ForgeApplication
        val factory = ForgeViewModel.Factory(
            repository = app.container.repository,
            aiService = app.container.foodScanAiService
        )

        setContent {
            ForgeTheme {
                val forgeViewModel: ForgeViewModel = viewModel(factory = factory)
                ForgeApp(viewModel = forgeViewModel)
            }
        }
    }
}
