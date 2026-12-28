package com.kukuflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kukuflow.app.ui.KukuFlowApp
import com.kukuflow.app.ui.theme.KukuFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KukuFlowTheme {
                KukuFlowApp()
            }
        }
    }
}
