package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.ui.ResolveDeskApp
import com.example.ui.viewmodel.ResolveDeskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)
        setContent {
            val viewModel: ResolveDeskViewModel = viewModel(
                factory = ResolveDeskViewModel.Factory(appContainer.repository)
            )
            ResolveDeskApp(viewModel = viewModel)
        }
    }
}
