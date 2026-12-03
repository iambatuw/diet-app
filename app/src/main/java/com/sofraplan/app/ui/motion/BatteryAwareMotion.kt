package com.sofraplan.app.ui.motion

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

@Immutable
data class MotionConfig(
    val userBatteryFriendlyMode: Boolean = false,
    val systemPowerSaveMode: Boolean = false,
    val isLowBattery: Boolean = false,
    val systemAnimatorScale: Float = 1f,
    val isScreenForeground: Boolean = true
) {
    val reduceMotion: Boolean
        get() = userBatteryFriendlyMode || systemPowerSaveMode || isLowBattery || systemAnimatorScale <= 0.1f

    val allowAmbientLoops: Boolean
        get() = !reduceMotion && isScreenForeground

    val shortDurationMs: Int
        get() = if (reduceMotion) 90 else 220

    val mediumDurationMs: Int
        get() = if (reduceMotion) 130 else 340

    fun <T> snappySpring(): FiniteAnimationSpec<T> = if (reduceMotion) {
        tween(durationMillis = 90)
    } else {
        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    }

    fun <T> softTween(durationMillis: Int = 260): FiniteAnimationSpec<T> =
        tween(durationMillis = if (reduceMotion) (durationMillis / 3).coerceAtLeast(60) else durationMillis)
}

val LocalMotionConfig = staticCompositionLocalOf { MotionConfig() }

@Composable
fun rememberBatteryAwareMotionConfig(userBatteryFriendlyMode: Boolean): MotionConfig {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val isForeground = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    var powerSave by remember { mutableStateOf(readPowerSaveMode(context)) }
    var lowBattery by remember { mutableStateOf(readLowBattery(context)) }
    var animScale by remember { mutableStateOf(readAnimatorScale(context)) }

    LaunchedEffect(isForeground) {
        if (isForeground) {
            powerSave = readPowerSaveMode(context)
            lowBattery = readLowBattery(context)
            animScale = readAnimatorScale(context)
        }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                powerSave = readPowerSaveMode(context)
                lowBattery = readLowBattery(context)
                animScale = readAnimatorScale(context)
            }
        }
        val filter = IntentFilter().apply {
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
        }
        context.registerReceiver(receiver, filter)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return remember(userBatteryFriendlyMode, powerSave, lowBattery, animScale, isForeground) {
        MotionConfig(
            userBatteryFriendlyMode = userBatteryFriendlyMode,
            systemPowerSaveMode = powerSave,
            isLowBattery = lowBattery,
            systemAnimatorScale = animScale,
            isScreenForeground = isForeground
        )
    }
}

private fun readPowerSaveMode(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
    return pm.isPowerSaveMode
}

private fun readLowBattery(context: Context): Boolean {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return false
    val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    return level in 1..15
}

private fun readAnimatorScale(context: Context): Float {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    }.getOrDefault(1f)
}
