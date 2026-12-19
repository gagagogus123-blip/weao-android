package gg.weao.companion.update

import androidx.core.content.edit
import android.content.Context
import android.content.Intent
import gg.weao.companion.MainActivity

/**
 * Best-effort relaunch after an in-place update. Android kills the old process
 * when its APK is replaced, so the app cannot literally stay open; this opens
 * the new version as soon as the replacement broadcast arrives.
 */
object UpdateRelauncher {

    private const val PREFS = "weao_prefs"
    private const val KEY_LAST_LAUNCH = "update_relaunch_at"

    fun launch(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(KEY_LAST_LAUNCH, 0L) < 4_000L) return
        prefs.edit { putLong(KEY_LAST_LAUNCH, now) }

        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(EXTRA_FROM_UPDATE, true)
        }
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
            // Some OEMs block background activity starts. The user can still
            // open WEAO manually; the update itself has already been applied.
        }
    }

    const val EXTRA_FROM_UPDATE = "from_update"
}
