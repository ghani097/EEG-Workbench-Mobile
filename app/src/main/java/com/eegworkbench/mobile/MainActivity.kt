package com.eegworkbench.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eegworkbench.mobile.ui.EEGWorkbenchNavHost
import com.eegworkbench.mobile.ui.theme.EEGWorkbenchTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity - Entry point for the EEG Workbench Mobile app.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EEGWorkbenchTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EEGWorkbenchNavHost()
                }
            }
        }
    }
}
