package com.konforik.app

import android.Manifest
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.konforik.app.audio.AudioRouter
import com.konforik.app.audio.MicHub
import com.konforik.app.clone.CloneEngine
import com.konforik.app.permissions.PermissionBridge
import com.konforik.app.service.CaptureService
import com.konforik.app.service.MicService
import com.konforik.app.service.ProjectionHolder

class MainActivity : AppCompatActivity() {
    private lateinit var router: AudioRouter
    private lateinit var status: TextView

    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh() }

    private val captureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            val d = r.data
            if (r.resultCode == RESULT_OK && d != null) {
                val i = Intent(this, CaptureService::class.java)
                    .putExtra("code", r.resultCode).putExtra("data", d)
                ContextCompat.startForegroundService(this, i)
            }
            status.postDelayed({ refresh() }, 500)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        router = AudioRouter(this)
        router.onChanged = { runOnUiThread { refresh() } }

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        root.addView(TextView(this).apply {
            text = "Konforik app"; textSize = 26f; gravity = Gravity.CENTER
        })
        status = TextView(this).apply { setPadding(0, pad, 0, pad) }
        root.addView(status)

        fun button(t: String, onClick: () -> Unit) = root.addView(Button(this).apply {
            text = t; setOnClickListener { onClick() }
        })

        button("1. Ruxsatlar (mikrofon, kamera, bluetooth)") {
            val p = mutableListOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= 31) p += Manifest.permission.BLUETOOTH_CONNECT
            if (Build.VERSION.SDK_INT >= 33) p += Manifest.permission.POST_NOTIFICATIONS
            permLauncher.launch(p.toTypedArray())
        }
        button("2. Boshqa ilovalar ustida ko'rsatish") { PermissionBridge.requestOverlay(this) }
        button("3. Yagona mikrofonni yoqish") {
            ContextCompat.startForegroundService(this, Intent(this, MicService::class.java))
            status.postDelayed({ refresh() }, 500)
        }
        button("4. Ekran ulashishni yoqish") {
            val mpm = getSystemService(MediaProjectionManager::class.java)
            captureLauncher.launch(mpm.createScreenCaptureIntent())
        }

        root.addView(TextView(this).apply { text = "\nKlonlash uchun ilova:"; textSize = 16f })
        val apps = CloneEngine.listApps(this)
        val list = ListView(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, apps.map { it.label })
            setOnItemClickListener { _, _, pos, _ ->
                val ok = CloneEngine.clone(this@MainActivity, apps[pos].pkg)
                Toast.makeText(
                    this@MainActivity,
                    if (ok) "Klon yaratildi" else "Klonlash dvigateli hali ulanmagan (README'ga qarang)",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    override fun onResume() { super.onResume(); router.start(); refresh() }
    override fun onPause() { super.onPause(); router.stop() }

    private fun refresh() {
        val yes = "ha"; val no = "yo'q"
        status.text = buildString {
            appendLine("Ovoz chiqishi: ${router.best().first.title}")
            appendLine("Ustida ko'rsatish ruxsati: ${if (PermissionBridge.hasOverlay(this@MainActivity)) yes else no}")
            appendLine("Yagona mikrofon: ${if (MicHub.running) "yoqilgan" else "o'chiq"}")
            append("Ekran ulashish: ${if (ProjectionHolder.projection != null) "yoqilgan" else "o'chiq"}")
        }
    }
}
