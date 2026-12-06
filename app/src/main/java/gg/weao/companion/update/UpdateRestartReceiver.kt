package gg.weao.companion.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Android sends this to the new version right after an in-place update. */
class UpdateRestartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            UpdateRelauncher.launch(context)
        }
    }
}
