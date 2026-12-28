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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp

private val PREMIUM = Regex(
    "\\b(private|infinia|reserve|magnus|black|metal|signature|infinite|emeralde|aurum|elite|platinum|solitaire|insignia|zenith|marquee)\\b",
    RegexOption.IGNORE_CASE,
)

internal fun isPremiumCard(name: String) = PREMIUM.containsMatchIn(name)

/** Sideways tilt of the phone, about -1..1. Only read while placing a layer, so a change never recomposes or redraws a card. */
internal val LocalTilt = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

/**
 * Chases the phone's tilt like a weight on a soft spring that never overshoots. The motion sensor reports in uneven
 * steps, slower than the screen refreshes; stepping this once per frame turns those steps into one even glide.
 */
internal class TiltGlide {
    var value = 0f
        private set
    var target = 0f
    private var speed = 0f

    /** Far enough from the target to be worth moving; smaller changes are sensor noise. */
    val shouldStart get() = abs(target - value) > .01f
    val settled get() = abs(target - value) < .002f && abs(speed) < .01f

    fun step(seconds: Float) {
        val gap = value - target
        val pull = speed + STIFFNESS * gap
        val fade = exp(-STIFFNESS * seconds)
        value = target + (gap + pull * seconds) * fade
        speed = (speed - STIFFNESS * pull * seconds) * fade
    }

    fun rest() { speed = 0f }

    private companion object { const val STIFFNESS = 12f }
}

@Composable
internal fun rememberTilt(on: Boolean): State<Float> {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val tilt = remember { mutableFloatStateOf(0f) }
    val glide = remember { TiltGlide() }
    // Listens only while the app is on screen, unlocked, and Android's "Remove animations" is off.
    LifecycleStartEffect(on) {
        val sensors = ctx.getSystemService(SensorManager::class.java)
        // Gravity leaves out hand shake; phones without it fall back to the raw accelerometer.
        val sensor = if (on && ValueAnimator.areAnimatorsEnabled()) {
            sensors.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } else null
        var moving: Job? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                glide.target = (e.values[0] / 9.81f).coerceIn(-1f, 1f)
                if (moving?.isActive == true || !glide.shouldStart) return
                // Frames are requested only while the light is moving; a phone lying still costs nothing.
                moving = scope.launch {
                    var last = withFrameNanos { it }
                    while (!glide.settled) withFrameNanos { now ->
                        glide.step(((now - last) / 1e9f).coerceIn(0f, .05f))
                        last = now
                        tilt.floatValue = glide.value
                    }
                    glide.rest()
                }
            }
            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onStopOrDispose {
            sensors.unregisterListener(listener)
            moving?.cancel()
            glide.rest()
        }
    }
    return tilt
}

/** Keeps detailed, unchanging artwork as a texture, so scrolling moves a picture instead of redrawing every line. */
internal fun Modifier.stillArt(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }

/** Brushed-metal light that slides across a premium card as the phone tilts. Drawn once; tilting only moves its layer. */
@Composable
internal fun Modifier.metal(): Modifier {
    val tilt = LocalTilt.current
    return graphicsLayer { translationX = size.width * (.62f - tilt.value * 1.1f) }.drawWithCache {
        val w = size.width * .34f
        val drop = size.height * .7f
        val light = Brush.linearGradient(
            0f to Color.Transparent, .38f to Color.White.copy(.07f), .5f to Color.White.copy(.24f),
            .62f to Color.White.copy(.07f), 1f to Color.Transparent,
            start = Offset(-w, 0f), end = Offset(w, drop),
        )
        // The band leans, so it reaches further left at the bottom edge than its start point.
        val left = -w - size.height * drop / (2 * w)
        val right = w + drop * drop / (2 * w)
        onDrawBehind { drawRect(light, Offset(left, 0f), Size(right - left, size.height)) }
    }
}

/** The three-dot button steps aside once swiping is second nature. Screen reader users always keep it. */
@Composable
internal fun showCardDots(): Boolean {
    val ctx = LocalContext.current
    val spoken = remember { ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager }.isTouchExplorationEnabled
    return spoken || !LocalAppearance.current.swipeLearned
}
