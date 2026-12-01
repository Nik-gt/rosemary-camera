package com.camera.universal

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import androidx.core.content.ContextCompat
import java.util.*

/**
 * Виджет на рабочий стол.
 * 2 режима:
 *   - 4K EIS (иконка зелёная)
 *   - Zoom 1080 (иконка синяя)
 * Кликабельны — запускают фоновую запись камеры.
 */
class CameraWidgetProvider : android.appwidget.AppWidgetProvider() {

    companion object {
        const val MODE_4K = 0
        const val MODE_ZOOM = 1

        private const val INTENT_RECORD_4K = "com.camera.universal.4K_RECORD"
        private const val INTENT_RECORD_ZOOM = "com.camera.universal.ZOOM_RECORD"
        private const val INTENT_STOP = "com.camera.universal.STOP_RECORD"

        fun startRecording(context: android.content.Context, mode: Int) {
            val intent = android.content.Intent(context, BackgroundRecordService::class.java).apply {
                action = when (mode) {
                    MODE_4K -> "com.camera.universal.START_4K"
                    MODE_ZOOM -> "com.camera.universal.START_ZOOM"
                    else -> "com.camera.universal.START_4K"
                }
                putExtra("MODE", mode)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopRecording(context: android.content.Context) {
            val intent = android.content.Intent(context, BackgroundRecordService::class.java).apply {
                action = "com.camera.universal.STOP"
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }

    override fun onUpdate(context: android.content.Context, appWidgetManager: android.appwidget.AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, MODE_4K)
            updateAppWidget(context, appWidgetManager, appWidgetId, MODE_ZOOM)
        }
    }

    private fun updateAppWidget(context: android.content.Context, appWidgetManager: android.appwidget.AppWidgetManager, appWidgetId: Int, mode: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        // Иконка
        val bitmap = createIconBitmap(mode)
        views.setBitmap(R.id.ivIcon, "setBitmap", bitmap)

        // Click
        val intent = android.content.Intent().apply {
            action = when (mode) {
                MODE_4K -> INTENT_RECORD_4K
                MODE_ZOOM -> INTENT_RECORD_ZOOM
                else -> INTENT_RECORD_4K
            }
            putExtra("WIDGET_ID", appWidgetId)
            putExtra("MODE", mode)
        }

        val pendingIntent = android.app.PendingIntent.getService(
            context,
            appWidgetId,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.ivIcon, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun createIconBitmap(mode: Int): Bitmap {
        val size = 300
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = if (mode == MODE_4K) Color.parseColor("#4CAF50") else Color.parseColor("#2196F3")
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        val icon = if (mode == MODE_4K) "📷" else "🔍"
        val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = size * 0.4f; isFakeBoldText = true
        }
        val bounds = android.graphics.Rect().also { textPaint.getTextBounds(icon, 0, icon.length, it) }
        val x = size / 2f - (bounds.right - bounds.left) / 2f
        val y = size / 2f - (bounds.bottom - bounds.top) / 2f
        canvas.drawText(icon, x, y, paint)
        return bitmap
    }

    override fun onReceive(context: android.content.Context, intent: android.content.Intent) {
        super.onReceive(context, intent)
        val action = intent.action

        when (action) {
            INTENT_RECORD_4K, INTENT_RECORD_ZOOM, "com.camera.universal.START_4K" -> startRecording(context, MODE_4K)
            "com.camera.universal.START_ZOOM" -> startRecording(context, MODE_ZOOM)
            INTENT_STOP, "com.camera.universal.STOP", "com.camera.universal.STOP_RECORDING" -> stopRecording(context)
            "android.appwidget.action.APPWIDGET_UPDATE" -> {
            }
        }
    }
}
