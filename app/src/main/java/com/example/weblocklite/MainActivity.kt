
package com.example.weblocklite

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.AppNavigation
import com.example.weblocklite.ui.theme.WebLockLiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize saved website data
        SiteStore.initialize(applicationContext)

        // Light status bar icons
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            WebLockLiteTheme {
                AppNavigation()
            }
        }
    }
}
