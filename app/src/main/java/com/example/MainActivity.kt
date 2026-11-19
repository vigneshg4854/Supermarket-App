package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.mock.AppContainer
import com.example.ui.AmmanStoresApp
import com.example.ui.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = AppContainer(applicationContext, useMocks = true)
        val viewModel = ViewModelProvider(this, AppViewModel.Factory(container))[AppViewModel::class.java]

        setContent {
            AmmanStoresApp(viewModel = viewModel)
        }
    }
}
