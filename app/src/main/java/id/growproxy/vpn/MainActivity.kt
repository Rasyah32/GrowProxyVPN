package id.growproxy.vpn

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val requestVpn = 1001
    private lateinit var status: TextView

    private fun text(value: String, size: Float, color: Int): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(12, 12, 12, 12)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dark = Color.rgb(15, 23, 42)
        val white = Color.WHITE
        val blue = Color.rgb(37, 99, 235)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 35, 22, 25)
            setBackgroundColor(dark)
        }

        val title = text("GROWPROXY", 30f, white).apply {
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = text("ANDROID VPN • ARM64", 13f, Color.LTGRAY).apply {
            gravity = Gravity.CENTER
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 22)
            setBackgroundColor(Color.rgb(30, 41, 59))
        }

        panel.addView(text("STATUS KONEKSI", 14f, Color.LTGRAY))
        status = text("BELUM AKTIF", 23f, Color.rgb(250, 204, 21)).apply {
            typeface = Typeface.DEFAULT_BOLD
        }
        panel.addView(status)
        panel.addView(text("Mode: Diagnostik VPN", 14f, white))
        panel.addView(text("Paket terdeteksi: lihat log diagnostik", 14f, white))

        val warning = text(
            "PERHATIAN\nMesin forwarding belum tersedia. Aplikasi ini belum meneruskan trafik Growtopia.",
            14f,
            Color.rgb(253, 186, 116)
        )

        val start = Button(this).apply {
            text = "AKTIFKAN VPN DIAGNOSTIK"
            setOnClickListener {
                val intent = VpnService.prepare(this@MainActivity)
                if (intent != null) {
                    startActivityForResult(intent, requestVpn)
                } else {
                    startVpn()
                }
            }
        }

        val stop = Button(this).apply {
            text = "MATIKAN VPN"
            setOnClickListener {
                stopService(Intent(this@MainActivity, GrowVpnService::class.java))
                status.text = "BELUM AKTIF"
                status.setTextColor(Color.rgb(250, 204, 21))
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(panel)
        layout.addView(warning)
        layout.addView(start)
        layout.addView(stop)

        setContentView(layout)
    }

    private fun startVpn() {
        startForegroundService(Intent(this, GrowVpnService::class.java))
        status.text = "DIAGNOSTIK AKTIF"
        status.setTextColor(Color.rgb(74, 222, 128))
    }

    @Deprecated("Kept for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestVpn && resultCode == RESULT_OK) {
            startVpn()
        }
    }
}
