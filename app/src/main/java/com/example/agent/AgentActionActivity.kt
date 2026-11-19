package com.example.agent

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.AmmanStoresApplication
import kotlinx.coroutines.launch

/**
 * Backward-compatible structured Intent bridge (API 24+) so local Android automation agents
 * and mobile assistants on pre-Android 16 devices can query products, calculate totals, and
 * place orders via startActivityForResult using action `com.example.action.AGENT_CALL`.
 *
 * Input Extras:
 * - `action`: "get_store_info" | "list_categories" | "search_products" | "get_quote" | "place_order" | "get_orders"
 * - `payload_json`: Optional JSON string with tool parameters
 *
 * Output Extras (RESULT_OK):
 * - `response_json`: Structured JSON tool result
 */
class AgentActionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val actionName = intent?.getStringExtra(EXTRA_ACTION).orEmpty()
        val payloadJson = intent?.getStringExtra(EXTRA_PAYLOAD_JSON)
        val orchestrator = (application as AmmanStoresApplication).appContainer.agentOrchestrator

        lifecycleScope.launch {
            val response = orchestrator.executeJsonAction(actionName, payloadJson)
            val resultIntent = Intent().apply {
                putExtra(EXTRA_RESPONSE_JSON, response.toString())
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    companion object {
        const val ACTION_AGENT_CALL = "com.example.action.AGENT_CALL"
        const val EXTRA_ACTION = "action"
        const val EXTRA_PAYLOAD_JSON = "payload_json"
        const val EXTRA_RESPONSE_JSON = "response_json"
    }
}
