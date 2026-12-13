package id.darussholah.kalender

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("kalender", Context.MODE_PRIVATE)
    var name: String get() = sp.getString("name", "Panti, Jember")!!; set(v) = sp.edit().putString("name", v).apply()
    var lat: Double get() = sp.getFloat("lat", -8.155f).toDouble(); set(v) = sp.edit().putFloat("lat", v.toFloat()).apply()
    var lon: Double get() = sp.getFloat("lon", 113.62f).toDouble(); set(v) = sp.edit().putFloat("lon", v.toFloat()).apply()
    var tz: Double get() = sp.getFloat("tz", 7f).toDouble(); set(v) = sp.edit().putFloat("tz", v.toFloat()).apply()
    var elev: Double get() = sp.getFloat("elev", 20f).toDouble(); set(v) = sp.edit().putFloat("elev", v.toFloat()).apply()
    var enabled: Boolean get() = sp.getBoolean("enabled", false); set(v) = sp.edit().putBoolean("enabled", v).apply()
    var adzanUri: String? get() = sp.getString("adzan", null); set(v) = sp.edit().putString("adzan", v).apply()
    var adzanName: String? get() = sp.getString("adzanName", null); set(v) = sp.edit().putString("adzanName", v).apply()
    /** Sholat mana saja yang dibunyikan, misalnya "subuh,dzuhur,ashar,maghrib,isya". */
    var which: String get() = sp.getString("which", PrayTimes.WAJIB.joinToString(","))!!; set(v) = sp.edit().putString("which", v).apply()
}
