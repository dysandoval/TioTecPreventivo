package com.example.tiotecpreventivo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.tiotecpreventivo.ui.navigation.AppNavigation
import ui.theme.TioTecPreventivoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                "recordatorios",
                "Recordatorios preventivos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos para revisar las acciones pendientes del checklist"
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(canal)
        }

        setContent {
            TioTecPreventivoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}