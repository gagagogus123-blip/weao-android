package gg.weao.companion.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import androidx.core.content.FileProvider
import gg.weao.companion.update.UpdateInstallReceiver
import java.io.File
import java.io.FileInputStream

object UpdateInstaller {

    /**
     * Installs the downloaded APK in place through a PackageInstaller session.
     * Android still shows its own confirmation for a normal sideloaded app and
     * kills the process while replacing the APK, but it does not require an
     * uninstall and the new version is relaunched after the update.
     */
    fun install(context: Context, file: File): Boolean {
        if (!file.exists() || file.length() <= 0L) return false
        return try {
            installWithSession(context, file)
        } catch (_: Throwable) {
            // Some OEMs restrict sessions; the classic installer still updates
            // in place and keeps the manual flow working.
            installWithIntent(context, file)
        }
    }

    private fun installWithSession(context: Context, file: File): Boolean {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        ).apply {
            setAppPackageName(context.packageName)
            setSize(file.length())
        }
        val sessionId = installer.createSession(params)
        val session = installer.openSession(sessionId)
        try {
            FileInputStream(file).use { input ->
                session.openWrite("base.apk", 0L, file.length()).use { output ->
                    input.copyTo(output)
                    session.fsync(output)
                }
            }
            val callback = android.app.PendingIntent.getBroadcast(
                context,
                sessionId,
                Intent(context, UpdateInstallReceiver::class.java)
                    .setAction(UpdateInstallReceiver.ACTION_INSTALL_STATUS),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    android.app.PendingIntent.FLAG_MUTABLE
            )
            session.commit(callback.intentSender)
            return true
        } finally {
            session.close()
        }
    }

    private fun installWithIntent(context: Context, file: File): Boolean {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
