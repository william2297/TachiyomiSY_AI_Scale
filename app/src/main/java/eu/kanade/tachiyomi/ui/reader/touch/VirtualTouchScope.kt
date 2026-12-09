package eu.kanade.tachiyomi.ui.reader.touch

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log

/**
 * Keeps [VirtualTouchService] on only while the reader is on screen. Any enabled accessibility service changes how
 * other apps behave (YouTube keeps its player controls up), so outside the reader the service is off.
 *
 * Switching it needs WRITE_SECURE_SETTINGS, which only ADB can grant, once:
 * `adb shell pm grant app.mihon android.permission.WRITE_SECURE_SETTINGS`. Without it nothing changes here and the
 * user keeps turning the service on in the accessibility settings, as before.
 */
object VirtualTouchScope {

    fun canSwitch(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    /** Adds the service to, or removes it from, the enabled services; other services are left as they are. */
    fun setEnabled(context: Context, enabled: Boolean) {
        if (!canSwitch(context)) return
        val resolver = context.contentResolver
        val own = ComponentName(context, VirtualTouchService::class.java)
        val current = Settings.Secure.getString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty()
            .split(':')
            .filter { it.isNotBlank() }
        val others = current.filterNot { ComponentName.unflattenFromString(it) == own }
        val next = if (enabled) others + own.flattenToString() else others
        if (next == current) return
        runCatching {
            Settings.Secure.putString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, next.joinToString(":"))
            if (enabled) Settings.Secure.putInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        }.onFailure { Log.w(VirtualTouch.TAG, "could not switch the service", it) }
    }
}
