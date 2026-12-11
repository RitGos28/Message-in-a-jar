package com.ritwikg.messageinajar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ritwikg.messageinajar.ui.AppRoot
import com.ritwikg.messageinajar.ui.theme.MessageInAJarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MessageInAJarTheme {
                AppRoot()
            }
        }
    }
}
