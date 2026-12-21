package com.konforik.app.clone

import android.content.Context
import android.content.Intent

/**
 * Klonlash dvigateli.
 * TODO: bu yerga virtual konteyner kutubxonasi (masalan VirtualApp) ulanadi.
 * Dvigatel quyidagi nuqtalarda CloneHooks'ni chaqirishi kerak.
 */
object CloneEngine {
    data class AppItem(val label: String, val pkg: String)

    fun listApps(ctx: Context): List<AppItem> {
        val pm = ctx.packageManager
        val q = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(q, 0)
            .map { AppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != ctx.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    /** Hozircha dvigatel ulanmagan, shuning uchun false qaytaradi. */
    fun clone(ctx: Context, pkg: String): Boolean = false
}
