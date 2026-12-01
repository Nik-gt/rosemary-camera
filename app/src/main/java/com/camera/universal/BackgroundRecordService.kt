package com.camera.universal

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat

/**
 * Foreground service для фоновой записи в фоне.
 * Запускается через Intent-действия от MainActivity или от виджета.
 * Сохраняет WakeLock и не даёт камере закрыться при сворачивании.
 */
class BackgroundRecordService : Service() {

    companion object {
        private const val TAG = "BackgroundRecService"
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "camera_record_channel"

        // Действия
        const val ACTION_START_4K = "com.camera.universal.START_4K"
        const val ACTION_START_ZOOM = "com.camera.universal.START_ZOOM"
        const val ACTION_STOP = "com.camera.universal.STOP"
        const val ACTION_STOP_RECORDING = "com.camera.universal.STOP_RECORDING"
    }

    private var wakeLock: PowerManager.WakeLock? = null
    private var notificationManager: NotificationManager? = null
    private var builder: NotificationCompat.Builder? = null

    // Ссылка на MainActivity — не используем напрямую, вместо этого запускаем Activity через intent
    private var cameraActivityPendingIntent: PendingIntent? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "BackgroundRecordService onCreate")

        // WakeLock — чтобы экран не гас при сворачивании
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "camera_wake_lock")

        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        startForegroundService()
    }

    private fun startForegroundService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Camera Record", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Запись видео в фоне"
                setShowBadge(false)
            }
            notificationManager?.createNotificationChannel(channel)
        }

        // Intent для открытия Activity (на случай если нужно)
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        cameraActivityPendingIntent = TaskStackBuilder.create(this).run {
            addNextIntentWithParentStack(intent)
            getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        // Stop intent — для уведомления "Stop recording"
        val stopIntent = Intent(this, BackgroundRecordService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder = NotificationCompat.Builder(this, CHANNEL_ID).apply {
            setSmallIcon(android.R.drawable.ic_media_play)
            setContentTitle("🎥 Запись видео")
            setContentText("Камера работает")
            setOngoing(true)
            setStyle(NotificationCompat.BigTextStyle().bigText("Можно свернуть — запись продолжается"))
            addAction(android.R.drawable.ic_media_pause, "Остановить", stopPendingIntent)
            setPriority(NotificationCompat.PRIORITY_LOW)
        }

        startForeground(NOTIFICATION_ID, builder?.build() ?: Notification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            } else {
                0 // для Android < 14
            }
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_4K -> startRecording(0)
            ACTION_START_ZOOM -> startRecording(1)
            ACTION_STOP, ACTION_STOP_RECORDING -> stopRecording()
        }
        return START_STICKY
    }

    private fun startRecording(mode: Int) {
        Log.d(TAG, "Starting recording mode: $mode")

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra("EXTRA_QUICK_RECORD", true)
            putExtra("MODE", mode)
        }
        startActivity(intent)

        // Start wake lock
        wakeLock?.acquire(10*60*1000L) // 10 min
        Log.d(TAG, "WakeLock acquired")

        // Update notification
        builder?.setContentText("Запись активна...")?.setProgress(0, 0, true)?.let {
            notificationManager?.notify(NOTIFICATION_ID, it.build())
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (!wakeLock?.isHeld!!) {
                Log.d(TAG, "WakeLock released")
            }
        }, 60*60*1000L) // Auto release after 1 hour
    }

    private fun stopRecording() {
        Log.d(TAG, "Stopping recording")

        wakeLock?.release(); wakeLock = null

        // Update notification
        builder?.setContentText("Запись остановлена")?.setProgress(0, 0, false)
            ?.setOngoing(false)
            ?.setStyle(NotificationCompat.BigTextStyle().bigText("Запись остановлена"))?.let {
            notificationManager?.notify(NOTIFICATION_ID, it.build())
        }

        // Stop in 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            notificationManager?.cancel(NOTIFICATION_ID)
            stopSelf()
        }, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "BackgroundRecordService onDestroy")
        wakeLock?.release()
        notificationManager?.cancel(NOTIFICATION_ID)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
