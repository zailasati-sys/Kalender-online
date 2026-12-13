package id.darussholah.kalender

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlin.math.floor

object AlarmScheduler {
    private const val REQ = 4711
    val LABEL = mapOf("subuh" to "Subuh", "dzuhur" to "Dzuhur", "ashar" to "Ashar", "maghrib" to "Maghrib", "isya" to "Isya")

    data class Next(val key: String, val label: String, val at: Long, val minute: Int)

    fun next(ctx: Context, from: Long = System.currentTimeMillis()): Next? {
        val p = Prefs(ctx)
        val which = p.which.split(",").filter { it.isNotBlank() }.toSet()
        if (which.isEmpty()) return null
        val localMin = from / 60000.0 + p.tz * 60
        val today = floor(localMin / 1440).toLong()
        for (d in 0..2) {
            val n = today + d
            val times = PrayTimes.compute(n, p.lat, p.lon, p.tz, p.elev)
            for (k in PrayTimes.WAJIB) {
                if (k !in which) continue
                val m = times[k]!!
                val at = ((n * 1440 + m - p.tz * 60) * 60000).toLong()
                if (at > from + 1000) {
                    // hari Jumat: Dzuhur disebut Jumat (1970-01-01 = Kamis)
                    val fri = ((n % 7) + 7) % 7 == 1L
                    val label = if (k == "dzuhur" && fri) "Jumat" else LABEL[k]!!
                    return Next(k, label, at, m)
                }
            }
        }
        return null
    }

    private fun pi(ctx: Context, n: Next?): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java)
        if (n != null) { i.putExtra("label", n.label); i.putExtra("minute", n.minute) }
        return PendingIntent.getBroadcast(ctx, REQ, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(ctx, null))
        if (!Prefs(ctx).enabled) return
        val n = next(ctx) ?: return
        val op = pi(ctx, n)
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) {
            val show = PendingIntent.getActivity(ctx, 1, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            am.setAlarmClock(AlarmManager.AlarmClockInfo(n.at, show), op)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, n.at, op)
        }
    }
}
