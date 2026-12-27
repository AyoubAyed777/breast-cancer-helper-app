package com.chifaa.app

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import java.io.IOException

class ApiError(val status: Int) : Exception()

fun friendly(c: Context, e: Exception): String = c.getString(
    when {
        e is IOException -> R.string.e_network
        e !is ApiError -> R.string.e_other
        e.status == 401 -> R.string.e_auth
        e.status == 403 -> R.string.e_forbidden
        e.status == 404 -> R.string.e_missing
        e.status == 409 -> R.string.e_exists
        e.status == 422 || e.status == 400 -> R.string.e_input
        else -> R.string.e_other
    }
)

object AppLock {
    var leftAt = 0L  // 0 = the app has just started
    var unlocked = false
}

private fun settings(c: Context) = c.getSharedPreferences("lock", Context.MODE_PRIVATE)

/** Asks for the phone's PIN or biometrics at start and after 30 s away. */
@Composable
fun Locked(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val keyguard = context.getSystemService(KeyguardManager::class.java)
    val needed = settings(context).getBoolean("on", false) && keyguard.isDeviceSecure
    val lifecycle = (context as androidx.activity.ComponentActivity).lifecycle
    var open by remember { mutableStateOf(!needed || AppLock.unlocked) }

    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            val away = SystemClock.elapsedRealtime() - AppLock.leftAt
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START && AppLock.leftAt > 0 && away > 30_000
                && settings(context).getBoolean("on", false) && keyguard.isDeviceSecure) {
                AppLock.unlocked = false
                open = false
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val prompt = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            AppLock.unlocked = true
            open = true
        }
    }
    if (open) content()
    else Button({
        @Suppress("DEPRECATION")
        prompt.launch(keyguard.createConfirmDeviceCredentialIntent("CHIFAA", ""))
    }) { Text(stringResource(R.string.unlock)) }
}

@Composable
fun LockSwitch() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(settings(context).getBoolean("on", false)) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(on, {
            on = it
            AppLock.unlocked = true
            settings(context).edit().putBoolean("on", it).apply()
        })
        Spacer(Modifier.width(androidx.compose.ui.unit.Dp(8f)))
        Text(stringResource(R.string.app_lock))
    }
}
