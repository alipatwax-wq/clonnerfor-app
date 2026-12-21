package com.konforik.app.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/** Klonlar uchun ruxsatlar hostning nomidan beriladi. */
object PermissionBridge {
    fun hasOverlay(ctx: Context) = Settings.canDrawOverlays(ctx)

    fun requestOverlay(ctx: Context) {
        if (hasOverlay(ctx)) return
        ctx.startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /** Klon "overlay sozlamasi"ni ochmoqchi bo'lsa, hostning paketiga almashtiramiz. */
    fun rewriteIntent(i: Intent, hostPkg: String): Intent =
        if (i.action == Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            Intent(i.action, Uri.parse("package:$hostPkg"))
        else i
}
