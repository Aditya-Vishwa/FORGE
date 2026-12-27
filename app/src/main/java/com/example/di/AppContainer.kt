package com.example.di

import android.content.Context
import com.example.data.ai.FoodScanAiService
import com.example.data.local.ForgeDatabase
import com.example.data.local.ForgePreferences
import com.example.data.repository.ForgeRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: ForgeDatabase = ForgeDatabase.getInstance(appContext)
    val preferences: ForgePreferences = ForgePreferences(appContext)
    val repository: ForgeRepository = ForgeRepository(database.forgeDao(), preferences)
    val foodScanAiService: FoodScanAiService = FoodScanAiService()
}
