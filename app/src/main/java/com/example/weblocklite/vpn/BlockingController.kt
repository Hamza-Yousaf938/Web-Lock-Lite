
package com.example.weblocklite.vpn

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.widget.Toast
import com.example.weblocklite.data.SiteStore

object BlockingController {

    private var appContext: Context? = null
    private var launchPermission: ((Intent) -> Unit)? = null

    fun attach(context: Context, launcher: (Intent) -> Unit) {
        appContext = context.applicationContext
        launchPermission = launcher
    }

    fun refreshPermission() {
        val ctx = appContext ?: return
        SiteStore.vpnPermissionGranted = VpnService.prepare(ctx) == null
    }

    fun restoreOnStart() {
        val ctx = appContext ?: return
        refreshPermission()

        if (SiteStore.blockingActive) {
            if (SiteStore.vpnPermissionGranted) {
                startService(ctx)
            } else {
                SiteStore.setBlockingEnabled(false)
            }
        }
    }

    fun setBlocking(enabled: Boolean) {
        val ctx = appContext ?: return

        if (!enabled) {
            val intent = Intent(ctx, BlockVpnService::class.java).apply {
                action = BlockVpnService.ACTION_STOP
            }
            ctx.startService(intent)
            return
        }

        val permissionIntent = VpnService.prepare(ctx)

        if (permissionIntent == null) {
            SiteStore.vpnPermissionGranted = true
            startService(ctx)
        } else {
            launchPermission?.invoke(permissionIntent)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        val ctx = appContext ?: return
        SiteStore.vpnPermissionGranted = granted

        if (granted) {
            startService(ctx)
        } else {
            SiteStore.setBlockingEnabled(false)
            Toast.makeText(
                ctx,
                "VPN permission was denied, so website blocking stays off.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun startService(ctx: Context) {
        val intent = Intent(ctx, BlockVpnService::class.java).apply {
            action = BlockVpnService.ACTION_START
        }
        ctx.startService(intent)
    }
}