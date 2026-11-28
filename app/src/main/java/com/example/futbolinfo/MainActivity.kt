package com.example.futbolinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.futbolinfo.ui.AppFutbol

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color(0xFF0B1110).toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF0B1110).toArgb())
        )

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFC5F36A),
                    onPrimary = Color(0xFF19210D),
                    secondary = Color(0xFF75D9B3),
                    background = Color(0xFF0B1110),
                    surface = Color(0xFF121B19),
                    surfaceVariant = Color(0xFF1B2825),
                    onBackground = Color(0xFFF1F5EF),
                    onSurface = Color(0xFFF1F5EF),
                    onSurfaceVariant = Color(0xFFA3B2A9),
                    outline = Color(0xFF34443D),
                    error = Color(0xFFFF8A80)
                )
            ) {
                AppFutbol()
            }
        }
    }
}
