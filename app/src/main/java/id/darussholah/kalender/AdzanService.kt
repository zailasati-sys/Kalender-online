package id.darussholah.kalender

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

/** Memutar suara adzan sebagai layanan latar depan, tetap berbunyi saat HP terkunci. */
class AdzanService : Service() {
    private var player: MediaPlayer? = null
    private var wake: PowerManager.WakeLock? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopSelf(); return START_NOT_STICKY }
        val label = intent?.getStringExtra("label") ?: "Sholat"
        val minute = intent?.getIntExtra("minute", -1) ?: -1
        val time = if (minute >= 0) String.format(" %02d:%02d", minute / 60, minute % 60) else ""
        val n = buildNotification("Waktunya sholat $label$time", Prefs(this).name)
        if (Build.VERSION.SDK_INT >= 29) startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(NID, n)
        wake = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kalender:adzan").apply { acquire(10 * 60 * 1000L) }
        play()
        return START_NOT_STICKY
    }

    private fun play() {
        player?.release()
        val saved = Prefs(this).adzanUri
        val uri: Uri = saved?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        try {
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                setDataSource(this@AdzanService, uri)
                isLooping = saved == null // bunyi bawaan diulang, adzan diputar sekali
                setOnCompletionListener { stopSelf() }
                prepare(); start()
            }
            if (saved == null) android.os.Handler(mainLooper).postDelayed({ stopSelf() }, 60_000)
        } catch (e: Exception) {
            if (saved != null) { Prefs(this).adzanUri = null; play() } else stopSelf()
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH) == null) {
            nm.createNotificationChannel(NotificationChannel(CH, "Alarm adzan", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null); description = "Pemberitahuan saat adzan berbunyi"
            })
        }
        val stop = PendingIntent.getBroadcast(this, 2, Intent(this, AlarmReceiver::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
        val open = PendingIntent.getActivity(this, 3, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CH) else Notification.Builder(this)
        return b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title).setContentText(text)
            .setCategory(Notification.CATEGORY_ALARM)
            .setContentIntent(open).setFullScreenIntent(open, true)
            .addAction(Notification.Action.Builder(null, "Matikan", stop).build())
            .setOngoing(true).build()
    }

    override fun onDestroy() {
        player?.run { try { stop() } catch (_: Exception) {}; release() }
        player = null
        wake?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    companion object {
        const val CH = "adzan"
        const val NID = 77
        const val ACTION_STOP = "stop"
        fun stop(ctx: Context) = ctx.stopService(Intent(ctx, AdzanService::class.java))
    }
}
