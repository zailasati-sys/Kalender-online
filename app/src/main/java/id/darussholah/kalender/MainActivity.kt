package id.darussholah.kalender

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val PICK = 31

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, url: String): Boolean {
                if (url.startsWith("file:")) return false
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))); return true
            }
        }
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "Android")
        web.loadUrl("file:///android_asset/index.html")
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        AlarmScheduler.schedule(this)
    }

    override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req != PICK || res != RESULT_OK) return
        val uri = data?.data ?: return
        try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
        var name = "adzan"
        contentResolver.query(uri, null, null, null, null)?.use { c ->
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (i >= 0 && c.moveToFirst()) name = c.getString(i)
        }
        val p = Prefs(this); p.adzanUri = uri.toString(); p.adzanName = name
        web.evaluateJavascript("window.onAndroidState&&window.onAndroidState()", null)
    }

    inner class Bridge {
        @JavascriptInterface fun state(): String {
            val p = Prefs(this@MainActivity)
            val n = AlarmScheduler.next(this@MainActivity)
            return JSONObject().put("enabled", p.enabled).put("adzan", p.adzanName ?: "")
                .put("which", p.which).put("next", n?.let { "${it.label} ${String.format("%02d:%02d", it.minute / 60, it.minute % 60)}" } ?: "")
                .toString()
        }
        @JavascriptInterface fun setLocation(name: String, lat: Double, lon: Double, tz: Double, elev: Double) {
            val p = Prefs(this@MainActivity); p.name = name; p.lat = lat; p.lon = lon; p.tz = tz; p.elev = elev
            AlarmScheduler.schedule(this@MainActivity)
        }
        @JavascriptInterface fun setAlarm(on: Boolean) {
            Prefs(this@MainActivity).enabled = on; AlarmScheduler.schedule(this@MainActivity)
        }
        @JavascriptInterface fun setWhich(csv: String) {
            Prefs(this@MainActivity).which = csv; AlarmScheduler.schedule(this@MainActivity)
        }
        @JavascriptInterface fun pickAdzan() = runOnUiThread {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*")
            @Suppress("DEPRECATION") startActivityForResult(i, PICK)
        }
        @JavascriptInterface fun test() {
            val s = Intent(this@MainActivity, AdzanService::class.java).putExtra("label", "Tes suara adzan")
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(s) else startService(s)
        }
        @JavascriptInterface fun stop() { AdzanService.stop(this@MainActivity) }
    }
}
