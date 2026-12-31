package com.example.launcher.ui

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.example.launcher.theme.PseudoOsConfig
import com.example.launcher.theme.PseudoOsMotionStyle
import com.example.launcher.theme.PseudoOsTokens

/**
 * OS-tuned animation specs, system sound cues, safe haptic vibration,
 * and zero-root Android Settings/Panel intent helpers.
 */
object PseudoOsFeedback {

    fun performTap(
        view: View,
        context: Context,
        config: PseudoOsConfig,
        tokens: PseudoOsTokens,
        heavy: Boolean = false,
    ) {
        if (config.enableSystemSounds) {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        }
        if (config.enableHaptics) {
            if (heavy) {
                vibrateSafe(context, durationMs = (28 * tokens.hapticStrength).toLong().coerceAtLeast(10L), amplitude = 175)
            } else {
                view.performHapticFeedback(
                    if (tokens.motionStyle == PseudoOsMotionStyle.NOTHING_CRISP) {
                        HapticFeedbackConstants.CLOCK_TICK
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    },
                )
            }
        }
    }

    fun performConfirm(
        view: View,
        context: Context,
        config: PseudoOsConfig,
        tokens: PseudoOsTokens,
    ) {
        if (config.enableSystemSounds) {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        }
        if (config.enableHaptics) {
            val ms = (24 * tokens.hapticStrength).toLong().coerceAtLeast(12L)
            vibrateSafe(context, durationMs = ms, amplitude = 140)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateSafe(context: Context, durationMs: Long, amplitude: Int) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() != true) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)),
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun durationMs(config: PseudoOsConfig, tokens: PseudoOsTokens): Int =
        if (config.enableOsAnimations) tokens.animationDurationMs else 0

    fun <T> springSpec(config: PseudoOsConfig, tokens: PseudoOsTokens): FiniteAnimationSpec<T> {
        if (!config.enableOsAnimations) return tween(durationMillis = 0)
        return spring(
            dampingRatio = tokens.springDampingRatio,
            stiffness = tokens.springStiffness,
        )
    }

    fun <T> tweenSpec(
        config: PseudoOsConfig,
        tokens: PseudoOsTokens,
        multiplier: Float = 1f,
    ): FiniteAnimationSpec<T> {
        val ms = (durationMs(config, tokens) * multiplier).toInt().coerceAtLeast(0)
        if (ms == 0) return tween(durationMillis = 0)
        val easing = when (tokens.motionStyle) {
            PseudoOsMotionStyle.ONE_UI_SETTLE -> CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
            PseudoOsMotionStyle.HYPER_OS_SPRING -> CubicBezierEasing(0.18f, 0.9f, 0.2f, 1.0f)
            PseudoOsMotionStyle.COLOR_OS_FLUID -> CubicBezierEasing(0.25f, 0.85f, 0.3f, 1.0f)
            PseudoOsMotionStyle.NOTHING_CRISP -> CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
            PseudoOsMotionStyle.PIXEL_EXPRESSIVE -> CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
            PseudoOsMotionStyle.VYOM_TACTILE -> CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)
        }
        return tween(durationMillis = ms, easing = easing)
    }

    fun getMusicVolumeFraction(context: Context): Float {
        return runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        }.getOrDefault(0.5f)
    }

    fun setMusicVolumeFraction(context: Context, fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        return runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (clamped * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            target.toFloat() / max.toFloat()
        }.getOrDefault(clamped)
    }

    fun launchSystemIntent(context: Context, intent: Intent): Boolean = runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openWifiPanel(context: Context): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        return launchSystemIntent(context, intent) ||
            launchSystemIntent(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openInternetPanel(context: Context): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        return launchSystemIntent(context, intent) ||
            launchSystemIntent(context, Intent(Settings.ACTION_WIRELESS_SETTINGS))
    }

    fun openBluetoothSettings(context: Context): Boolean =
        launchSystemIntent(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

    fun openDisplaySettings(context: Context): Boolean =
        launchSystemIntent(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))

    fun openSoundSettings(context: Context): Boolean =
        launchSystemIntent(context, Intent(Settings.ACTION_SOUND_SETTINGS))

    fun openDeviceSettings(context: Context): Boolean =
        launchSystemIntent(context, Intent(Settings.ACTION_SETTINGS))
}
