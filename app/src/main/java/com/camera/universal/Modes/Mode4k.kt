package com.camera.universal.modes

import android.graphics.Rect
import android.hardware.camera2.params.TonemapCurve

object Mode4k {
    const val MODE_ID = 0
    val CROP = Rect(0, 434, 4624, 3038)
    val TONEMAP_CURVE = TonemapCurve(
        floatArrayOf(0f,0f, 0.02f,0.15f, 0.05f,0.35f, 0.1f,0.50f,
            0.2f,0.65f, 0.3f,0.75f, 0.4f,0.82f, 0.5f,0.85f,
            0.7f,0.92f, 0.85f,0.97f, 1f,1f),
        floatArrayOf(0f,0f, 0.02f,0.15f, 0.05f,0.35f, 0.1f,0.50f,
            0.2f,0.65f, 0.3f,0.75f, 0.4f,0.82f, 0.5f,0.85f,
            0.7f,0.92f, 0.85f,0.97f, 1f,1f),
        floatArrayOf(0f,0f, 0.02f,0.15f, 0.05f,0.35f, 0.1f,0.50f,
            0.2f,0.65f, 0.3f,0.75f, 0.4f,0.82f, 0.5f,0.85f,
            0.7f,0.92f, 0.85f,0.97f, 1f,1f)
    )

    // Общие теги (применяются ко всем режимам кроме ночных)
    val COMMON_TAGS = listOf(
        "xiaomi.pro.video.histogram.stats.enabled" to 0,
        "com.mediatek.eisfeature.eismode" to 0,
        "com.mediatek.eisfeature.previeweis" to 0,
        "com.vidhance.stabilizer.mode" to 0,
        "xiaomi.remosaic.enabled" to 0,
        "com.mediatek.control.capture.remosaicenable" to 0,
        "xiaomi.ai.asd.enabled" to 0,
        "com.mediatek.mfnrfeature.mfbmode" to 0,
        "com.xiaomi.camera.supportedfeatures.videoBeauty" to 0,
        "com.xiaomi.camera.supportedfeatures.videofilter" to 0,
        "com.xiaomi.camera.supportedfeatures.colorenhancement" to 0,
        "com.xiaomi.camera.supportedfeatures.videomimovie" to 0,
        "com.xiaomi.camera.supportedfeatures.beautyMakeup" to 0,
        "com.mediatek.streamingfeature.cropOuterLinesEnable" to 0,
        "com.mediatek.control.capture.ispMetaEnable" to 0,
        "com.mediatek.streamingfeature.hdr10" to 0,
        "com.mediatek.bgservicefeature.prerelease" to 0,
        "com.mediatek.3afeature.aeSmoothTransition" to 1,
        "com.mediatek.3afeature.aeSmoothEnable" to 1,
        "com.mediatek.3afeature.aeConvergeSpeed" to 1,
        "xiaomi.pro.video.ae.smooth" to 1,
        "xiaomi.pro.video.ae.stable" to 1,
        "com.mediatek.3afeature.aeSensorGain" to 3424,
        "com.xiaomi.sensorbps.gain" to 3.34375000f,
        "com.mediatek.3afeature.adrcGain" to 3213312,
    )

    // Не-ночные теги (3dnr, deblocking)
    val NON_NIGHT_TAGS = listOf(
        "com.mediatek.nrfeature.3dnrmode" to 1,
        "xiaomi.ainr.enabled" to 1,
        "com.mediatek.vencfeature.deblocking" to 1,
        "com.mediatek.vencfeature.sao" to 1,
        "com.mediatek.streamingfeature.deblocking" to 1,
    )
}
