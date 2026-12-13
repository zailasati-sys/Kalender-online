package id.darussholah.kalender

import kotlin.math.*

/** Jadwal sholat dengan kriteria Kemenag RI (sama persis dengan versi di halaman kalender). */
object PrayTimes {
    val WAJIB = listOf("subuh", "dzuhur", "ashar", "maghrib", "isya")
    private const val D2R = PI / 180
    private fun s(d: Double) = sin(d * D2R)
    private fun c(d: Double) = cos(d * D2R)
    private fun t(d: Double) = tan(d * D2R)
    private fun asinD(x: Double) = asin(x) / D2R
    private fun acosD(x: Double) = acos(x.coerceIn(-1.0, 1.0)) / D2R
    private fun atan2D(y: Double, x: Double) = atan2(y, x) / D2R
    private fun acotD(x: Double) = atan(1 / x) / D2R
    private fun fix(a: Double, b: Double) = ((a % b) + b) % b

    private fun sunPos(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545
        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * s(g) + 0.02 * s(2 * g), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = fix(atan2D(c(e) * s(l), c(l)) / 15, 24.0)
        return Pair(asinD(s(e) * s(l)), q / 15 - ra) // deklinasi, equation of time
    }

    /** n = nomor hari sejak 1970-01-01. Hasil: menit sejak 00:00 waktu setempat. */
    fun compute(n: Long, lat: Double, lon: Double, tz: Double, elev: Double): Map<String, Int> {
        val jd0 = n + 2440587.5 - lon / 360
        fun noon(tt: Double) = fix(12 - sunPos(jd0 + tt / 24).second, 24.0)
        fun at(ang: Double, tt: Double, ccw: Boolean): Double {
            val d = sunPos(jd0 + tt / 24).first
            val tm = acosD((-s(ang) - s(d) * s(lat)) / (c(d) * c(lat))) / 15
            return noon(tt) + if (ccw) -tm else tm
        }
        fun asr(tt: Double): Double {
            val d = sunPos(jd0 + tt / 24).first
            return at(-acotD(1 + t(abs(lat - d))), tt, false)
        }
        val rs = 0.8333 + 0.0347 * sqrt(max(elev, 0.0))
        var m = mapOf("subuh" to 5.0, "terbit" to 6.0, "dhuha" to 7.0, "dzuhur" to 12.0, "ashar" to 15.0, "maghrib" to 18.0, "isya" to 19.0)
        repeat(2) {
            m = mapOf(
                "subuh" to at(20.0, m["subuh"]!!, true), "terbit" to at(rs, m["terbit"]!!, true),
                "dhuha" to at(-4.5, m["dhuha"]!!, true), "dzuhur" to noon(m["dzuhur"]!!),
                "ashar" to asr(m["ashar"]!!), "maghrib" to at(rs, m["maghrib"]!!, false), "isya" to at(18.0, m["isya"]!!, false)
            )
        }
        val adj = tz - lon / 15
        val out = HashMap<String, Int>()
        for ((k, v0) in m) {
            val v = v0 + adj
            val ih = (if (k == "dzuhur") 3.0 else 2.0) / 60
            out[k] = if (k == "terbit") floor((v - ih) * 60).toInt() else ceil((v + ih) * 60).toInt()
        }
        out["imsak"] = out["subuh"]!! - 10
        return out
    }
}
