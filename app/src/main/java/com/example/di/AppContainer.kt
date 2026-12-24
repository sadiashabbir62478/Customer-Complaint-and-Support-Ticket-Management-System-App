package com.example.di

import android.content.Context
import com.example.data.local.ResolveDeskDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.ResolveDeskRepository

class AppContainer(context: Context) {
    private val database: ResolveDeskDatabase = ResolveDeskDatabase.getInstance(context)
    private val preferences: SessionPreferences = SessionPreferences(context)
    val repository: ResolveDeskRepository = ResolveDeskRepository(database, preferences)
}
