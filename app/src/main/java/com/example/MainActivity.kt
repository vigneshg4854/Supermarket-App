package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.AmmanStoresApp
import com.example.ui.AppViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: AppViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as AmmanStoresApplication).appContainer
        viewModel = ViewModelProvider(this, AppViewModel.Factory(container))[AppViewModel::class.java]

        handleAgentDeepLink(intent)

        setContent {
            AmmanStoresApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::viewModel.isInitialized) {
            handleAgentDeepLink(intent)
        }
    }

    private fun handleAgentDeepLink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme.equals("ammanstores", ignoreCase = true) &&
            uri.host.equals("agent", ignoreCase = true)
        ) {
            viewModel.handleAgentDeepLink(uri)
        }
    }
}
