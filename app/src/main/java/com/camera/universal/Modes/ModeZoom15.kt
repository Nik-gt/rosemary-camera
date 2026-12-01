package com.camera.universal.modes

import android.graphics.Rect
import com.camera.universal.modes.Mode4k

object ModeZoom15 {
    val CROP = Rect(1160, 1088, 3464, 2384)
    // tonemap, common tags, non-night tags — наследуется от Mode4k
    val TONEMAP_CURVE = Mode4k.TONEMAP_CURVE
    val COMMON_TAGS = Mode4k.COMMON_TAGS
    val NON_NIGHT_TAGS = Mode4k.NON_NIGHT_TAGS
}
