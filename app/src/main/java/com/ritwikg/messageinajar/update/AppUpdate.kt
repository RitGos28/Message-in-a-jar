package com.ritwikg.messageinajar.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import com.ritwikg.messageinajar.BuildConfig
import com.ritwikg.messageinajar.bestEffort

private const val PREFS = "update"
private const val KEY_DECLINED = "declined_version"

object AppUpdate {
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun declined(context: Context) = prefs(context).getInt(KEY_DECLINED, 0)

    fun isOffline(context: Context) = UpdateRules.isOffline(BuildConfig.VERSION_CODE, declined(context))

    fun stayOffline(context: Context, version: Int) = prefs(context).edit().putInt(KEY_DECLINED, version).apply()

    /** Asks Play for a newer version. Silent when there is none, or the app didn't come from Play. */
    fun check(context: Context, onAvailable: (Int) -> Unit) {
        bestEffort("update check") {
            AppUpdateManagerFactory.create(context).appUpdateInfo.addOnSuccessListener { info ->
                val version = info.availableVersionCode()
                if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    UpdateRules.shouldAsk(version, BuildConfig.VERSION_CODE, declined(context))
                ) onAvailable(version)
            }
        }
    }

    fun openStore(context: Context) {
        // The Play package name, without the debug suffix.
        val id = context.packageName.removeSuffix(".debug")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$id")))
        } catch (e: ActivityNotFoundException) {
            bestEffort("open store page") {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$id"))
                )
            }
        }
    }
}
