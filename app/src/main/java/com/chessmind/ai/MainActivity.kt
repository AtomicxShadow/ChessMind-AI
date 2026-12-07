package com.chessmind.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chessmind.shared.ApiKeyStore
import com.chessmind.shared.ChessMindApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val secureStore = SecureApiKeyStore(applicationContext)
        val sharedStore = object : ApiKeyStore {
            override val secureStorageAvailable: Boolean = true
            override fun get(name: String): String? = secureStore.get(name)
            override fun put(name: String, value: String) = secureStore.put(name, value)
            override fun remove(name: String) = secureStore.remove(name)
        }
        setContent {
            ChessMindApp(store = sharedStore, browserPreview = false)
        }
    }
}
