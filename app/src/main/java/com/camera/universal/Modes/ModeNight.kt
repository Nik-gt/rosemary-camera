package com.camera.universal.modes

import android.graphics.Rect
import android.hardware.camera2.params.TonemapCurve
import com.camera.universal.modes.Mode4k

object ModeNight {
    val CROP = Rect(0, 434, 4624, 3038)
    val MATRIX = intArrayOf(0,1000,0,1000,0,1000, 213,1000,0,1000, 0,1000,0,1000, 0,1000)
    val TONEMAP_CURVE = TonemapCurve(
        floatArrayOf(0f,0f, 0.1f,0.1f, 0.3f,0.3f, 0.5f,0.5f, 0.6f,0.6f, 0.7f,0.72f, 0.8f,0.82f, 0.9f,0.88f, 1f,1f),
        floatArrayOf(0f,0f, 0.1f,0.1f, 0.3f,0.3f, 0.5f,0.5f, 0.6f,0.6f, 0.7f,0.72f, 0.8f,0.82f, 0.9f,0.88f, 1f,1f),
        floatArrayOf(0f,0f, 0.1f,0.1f, 0.3f,0.3f, 0.5f,0.5f, 0.6f,0.6f, 0.7f,0.72f, 0.8f,0.82f, 0.9f,0.88f, 1f,1f)
    )

    // Ночные теги — отключение шумоподавления
    val NIGHT_TAGS = listOf(
        "com.mediatek.nrfeature.3dnrmode" to 0,
        "xiaomi.ainr.enabled" to 0,
        "com.mediatek.nrfeature.3dnr.enable" to false,
        "com.mediatek.nrfeature.tnrmode" to 0,
        "com.mediatek.nrfeature.tnrenable" to false,
        "com.mediatek.nrfeature.spatialnrmode" to 0,
        "com.mediatek.nrfeature.spatialnr.enable" to false,
        "xiaomi.pro.video.3dnr.enabled" to false,
        "com.xiaomi.camera.supportedfeatures.videoNR" to false,
        "com.mediatek.control.capture.nr.enable" to false,
        "com.mediatek.control.capture.3dnr.enable" to false,
    )

    // Ночные вендорные теги — включение deblocking/sao
    val VENC_TAGS = listOf(
        "com.mediatek.vencfeature.deblocking" to 1,
        "com.mediatek.vencfeature.sao" to 1,
        "com.mediatek.streamingfeature.deblocking" to 1,
        "com.mediatek.ispfeature.pixelBinning" to 1,
        "com.mediatek.ispfeature.binningMode" to 1,
    )
}
