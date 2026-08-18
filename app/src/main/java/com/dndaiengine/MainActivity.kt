package com.dndaiengine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.dndaiengine.data.remote.KeyStoreManager
import com.dndaiengine.ui.navigation.AppNavigation
import com.dndaiengine.ui.theme.DnDAIEngineTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var keyStore: KeyStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DnDAIEngineTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController, keyStore = keyStore)
            }
        }
    }
}
