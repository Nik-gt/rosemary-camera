package com.camera.universal.modes

import android.graphics.Rect
import com.camera.universal.modes.ModeNight

object ModeNightColor {
    // Night Ultra Color: crop 4K + ночные теги (цветной режим без night matrix)
    val CROP = Rect(0, 434, 4624, 3038)
    // NOT using MATRIX — this is a color mode, not monochrome night
    val USE_MATRIX = false
}
