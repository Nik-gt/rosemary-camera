package com.camera.universal

import android.graphics.Rect
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.TonemapCurve
import com.camera.universal.modes.*

/**
 * Главный объект режима.
 * Вызывает ModeConfig.getXxx() → делегирует ModeXxx.kt
 *MainActivity.kt НЕ содержит hardcoded настроек режимов.
 */
object ModeConfig {
    const val MODE_4K = 0
    const val MODE_ZOOM15 = 1
    const val MODE_ZOOM20 = 2
    const val MODE_NIGHT = 3
    const val MODE_NIGHT_ZOOM = 4
    const val MODE_NIGHT_ULTRA = 5
    const val MODE_NIGHT_COLOR = 6

    fun getCropRect(mode: Int): Rect = when (mode) {
        MODE_4K -> Mode4k.CROP
        MODE_ZOOM15 -> ModeZoom15.CROP
        MODE_ZOOM20 -> ModeZoom20.CROP
        MODE_NIGHT, MODE_NIGHT_ULTRA -> ModeNight.CROP
        MODE_NIGHT_ZOOM -> ModeNightZoom.CROP
        MODE_NIGHT_COLOR -> ModeNightColor.CROP
        else -> Mode4k.CROP
    }

    fun getTonemapCurve(mode: Int): TonemapCurve? = when (mode) {
        in MODE_NIGHT..MODE_NIGHT_COLOR -> ModeNight.TONEMAP_CURVE
        else -> Mode4k.TONEMAP_CURVE
    }

    fun getTonemapMode(mode: Int): Int = if (mode >= MODE_NIGHT) CaptureRequest.TONEMAP_MODE_FAST else CaptureRequest.TONEMAP_MODE_CONTRAST_CURVE

    fun getVideoBitrate(mode: Int): Int = if (mode >= MODE_NIGHT) 70000000 else 50000000

    fun getAeFpsRange(mode: Int): Pair<Int,Int> = if (mode >= MODE_NIGHT) Pair(30,30) else Pair(30,30)

    fun getVendorTags(mode: Int): List<Pair<String,Any>> {
        val list = mutableListOf<Pair<String,Any>>()
        list += Mode4k.COMMON_TAGS
        if (mode >= MODE_NIGHT) {
            list += ModeNight.NIGHT_TAGS
            list += ModeNight.VENC_TAGS
            if (mode != MODE_NIGHT_COLOR) {
                list += BINNING_TAGS
            }
        } else {
            list += Mode4k.NON_NIGHT_TAGS
        }
        return list
    }

    // Масштабирование кропа под разрешение вывода.
    // 4K кроп = (0,434,4624,3038). Для 2K/1K урезаем ту же область сенсора
    // в той же пропорции (сохраняем центр и соотношение сторон), чтобы HAL
    // делал чистое считывание и картинка не «плыла».
    fun scaleCrop(rect: Rect, scale: Float): Rect {
        val cx = (rect.left + rect.right) / 2
        val cy = (rect.top + rect.bottom) / 2
        val nw = (rect.width() * scale).toInt()
        val nh = (rect.height() * scale).toInt()
        return Rect(
            (cx - nw / 2).coerceAtLeast(rect.left),
            (cy - nh / 2).coerceAtLeast(rect.top),
            (cx + nw / 2).coerceAtMost(rect.right),
            (cy + nh / 2).coerceAtMost(rect.bottom)
        )
    }

    // Пиксельбиннинг (только для не-color ночных режимов)
    val BINNING_TAGS = listOf(
        "com.mediatek.ispfeature.pixelBinning" to 1,
        "com.mediatek.ispfeature.binningMode" to 1,
    )
}
