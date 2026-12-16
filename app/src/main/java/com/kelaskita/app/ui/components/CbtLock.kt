package com.kelaskita.app.ui.components

import android.app.ActivityManager
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.kelaskita.app.util.findActivity

/**
 * Mode ujian terkunci untuk Portal CBT (UTS/UAS):
 * - FLAG_SECURE  : mencegah screenshot & rekam layar, serta menyembunyikan isi di Recent Apps.
 * - startLockTask: Screen Pinning, siswa tidak bisa pindah aplikasi / ke Home.
 * Penguncian dilepas otomatis ketika [active] menjadi false atau layar ditinggalkan.
 */
@Composable
fun CbtLockEffect(active: Boolean) {
    val activity = LocalContext.current.findActivity()
    DisposableEffect(activity, active) {
        if (activity != null && active) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            runCatching { activity.startLockTask() }
        }
        onDispose {
            if (activity != null && active) {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                runCatching {
                    val am = activity.getSystemService(ActivityManager::class.java)
                    if (am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) activity.stopLockTask()
                }
            }
        }
    }
}

fun isScreenPinned(activityManager: ActivityManager?): Boolean =
    activityManager != null && activityManager.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
