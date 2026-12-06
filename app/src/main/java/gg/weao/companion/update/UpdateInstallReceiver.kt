package gg.weao.companion.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat

/** Receives the status of a PackageInstaller session and starts the system UI. */
class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmation = IntentCompat.getParcelableExtra(
                    intent,
                    Intent.EXTRA_INTENT,
                    Intent::class.java
                ) ?: return
                confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(confirmation)
                } catch (_: Throwable) {
                    // The system installer UI could not be opened.
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                // MY_PACKAGE_REPLACED usually follows, but some OEMs deliver
                // this first. The relauncher deduplicates both.
                UpdateRelauncher.launch(context)
            }
        }
    }

    companion object {
        const val ACTION_INSTALL_STATUS = "gg.weao.companion.action.INSTALL_STATUS"
    }
}
