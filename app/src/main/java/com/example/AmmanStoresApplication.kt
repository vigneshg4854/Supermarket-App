package com.example

import android.app.Application
import androidx.appfunctions.service.AppFunctionConfiguration
import com.example.agent.AmmanAppFunctions
import com.example.data.mock.AppContainer

/**
 * Application-scoped dependency holder so both the Compose UI (MainActivity) and
 * background AI Agent services (AmmanAppFunctions, AgentActionActivity) operate
 * on the exact same live repositories, verified session, basket, and orders.
 */
class AmmanStoresApplication : Application(), AppFunctionConfiguration.Provider {
    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext, useMocks = true)
    }

    override val appFunctionConfiguration: AppFunctionConfiguration
        get() = AppFunctionConfiguration.Builder()
            .addEnclosingClassFactory(AmmanAppFunctions::class.java) {
                AmmanAppFunctions(appContainer.agentOrchestrator)
            }
            .build()
}
