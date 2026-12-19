package com.example.weblocklite

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.weblocklite.data.SiteStore
import com.example.weblocklite.navigation.AppNavigation
import com.example.weblocklite.ui.theme.WebLockLiteTheme
import com.example.weblocklite.vpn.BlockingController

class MainActivity : ComponentActivity() {

    // Result of the Android "VPN connection request" window
    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        BlockingController.onPermissionResult(result.resultCode == Activity.RESULT_OK)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Open the database and load the saved sites
        SiteStore.init(applicationContext)
        BlockingController.attach(applicationContext) { intent ->
            vpnPermissionLauncher.launch(intent)
        }
        BlockingController.restoreOnStart()

        // Light status bar icons, because our top bar is dark blue
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            WebLockLiteTheme {
                AppNavigation()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BlockingController.refreshPermission()
    }
}
