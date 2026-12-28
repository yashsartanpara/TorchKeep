package com.captaintorch.vault.ui

import android.animation.ValueAnimator
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import kotlin.math.abs

private val PREMIUM = Regex(
    "\\b(private|infinia|reserve|magnus|black|metal|signature|infinite|emeralde|aurum|elite|platinum|solitaire|insignia|zenith|marquee)\\b",
    RegexOption.IGNORE_CASE,
)

internal fun isPremiumCard(name: String) = PREMIUM.containsMatchIn(name)

/** Sideways tilt of the phone, about -1..1. Only read while drawing, so a change repaints without recomposing. */
internal val LocalTilt = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

@Composable
internal fun rememberTilt(on: Boolean): State<Float> {
    val ctx = LocalContext.current
    val tilt = remember { mutableFloatStateOf(0f) }
    // Listens only while the app is on screen, unlocked, and Android's "Remove animations" is off.
    LifecycleStartEffect(on) {
        val sensors = ctx.getSystemService(SensorManager::class.java)
        val sensor = if (on && ValueAnimator.areAnimatorsEnabled()) sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null
        var smooth = tilt.floatValue
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                smooth += ((e.values[0] / 9.81f).coerceIn(-1f, 1f) - smooth) * .18f
                if (abs(smooth - tilt.floatValue) > .012f) tilt.floatValue = smooth
            }
            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onStopOrDispose { sensors.unregisterListener(listener) }
    }
    return tilt
}

/** Keeps detailed, unchanging artwork as a texture, so scrolling moves a picture instead of redrawing every line. */
internal fun Modifier.stillArt(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }

/** Brushed-metal light that slides across a premium card as the phone tilts. */
@Composable
internal fun Modifier.metal(): Modifier {
    val tilt = LocalTilt.current
    return drawBehind {
        val x = size.width * (.62f - tilt.value * 1.1f)
        val w = size.width * .34f
        drawRect(Brush.linearGradient(
            0f to Color.Transparent, .38f to Color.White.copy(.07f), .5f to Color.White.copy(.24f),
            .62f to Color.White.copy(.07f), 1f to Color.Transparent,
            start = Offset(x - w, 0f), end = Offset(x + w, size.height * .7f),
        ))
    }
}

/** The three-dot button steps aside once swiping is second nature. Screen reader users always keep it. */
@Composable
internal fun showCardDots(): Boolean {
    val ctx = LocalContext.current
    val spoken = remember { ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager }.isTouchExplorationEnabled
    return spoken || !LocalAppearance.current.swipeLearned
}
