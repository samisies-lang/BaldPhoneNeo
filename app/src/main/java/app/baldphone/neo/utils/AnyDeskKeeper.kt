// SPDX-License-Identifier: Apache-2.0

package app.baldphone.neo.utils

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log

/**
 * Abuela: keeps the AnyDesk remote-control accessibility service switched on.
 *
 * Android turns an accessibility service off when its app is updated or killed, which
 * silently breaks remote help. When BaldPhone has been granted WRITE_SECURE_SETTINGS
 * (once, over adb: `pm grant app.baldphone.neo android.permission.WRITE_SECURE_SETTINGS`),
 * this switches the AnyDesk plugin back on. Without that grant it does nothing.
 */
object AnyDeskKeeper {
    private const val TAG = "AnyDeskKeeper"
    private val SERVICE = ComponentName(
        "com.anydesk.adcontrol.ad1",
        "com.anydesk.adcontrol.AccService"
    )

    fun ensureEnabled(context: Context) {
        try {
            if (context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                != PackageManager.PERMISSION_GRANTED
            ) return
            context.packageManager.getPackageInfo(SERVICE.packageName, 0)

            val resolver = context.contentResolver
            val current = Settings.Secure.getString(
                resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
            val enabled = current.split(':').filter { it.isNotBlank() }
            val alreadyOn = enabled.any {
                ComponentName.unflattenFromString(it) == SERVICE
            }
            if (alreadyOn &&
                Settings.Secure.getInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1
            ) return

            val updated = if (alreadyOn) enabled else enabled + SERVICE.flattenToString()
            Settings.Secure.putString(
                resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                updated.joinToString(":")
            )
            Settings.Secure.putInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            Log.i(TAG, "AnyDesk accessibility service re-enabled")
        } catch (e: PackageManager.NameNotFoundException) {
            // AnyDesk plugin not installed.
        } catch (e: Exception) {
            Log.w(TAG, "Could not re-enable AnyDesk accessibility service", e)
        }
    }
}
