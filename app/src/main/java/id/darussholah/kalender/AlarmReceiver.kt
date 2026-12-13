package id.darussholah.kalender

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == AdzanService.ACTION_STOP) { AdzanService.stop(ctx); return }
        val label = intent.getStringExtra("label") ?: "Sholat"
        val minute = intent.getIntExtra("minute", -1)
        val s = Intent(ctx, AdzanService::class.java).putExtra("label", label).putExtra("minute", minute)
        if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(s) else ctx.startService(s)
        AlarmScheduler.schedule(ctx) // jadwalkan waktu sholat berikutnya
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) = AlarmScheduler.schedule(ctx)
}
