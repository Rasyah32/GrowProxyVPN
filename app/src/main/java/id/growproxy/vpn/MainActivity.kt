package id.growproxy.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val requestVpn = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply {
            text = "GROWPROXY VPN STARTER\\nAndroid + C++ / ARM64"
            textSize = 22f
            setPadding(24, 32, 24, 20)
        }
        val note = TextView(this).apply {
            text = "Tahap 1: kerangka VPN diagnostik. Belum meneruskan trafik Growtopia. Jangan gunakan untuk bermain; mesin forwarding belum dipasang."
            textSize = 16f
            setPadding(24, 12, 24, 24)
        }
        val start = Button(this).apply {
            text = "Aktifkan VPN diagnostik"
            setOnClickListener {
                val intent = VpnService.prepare(this@MainActivity)
                if (intent != null) startActivityForResult(intent, requestVpn)
                else onActivityResult(requestVpn, RESULT_OK, null)
            }
        }
        val stop = Button(this).apply {
            text = "Matikan VPN"
            setOnClickListener { stopService(Intent(this@MainActivity, GrowVpnService::class.java)) }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            addView(title); addView(note); addView(start); addView(stop)
        }
        setContentView(layout)
    }

    @Deprecated("Deprecated in Android API; kept for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestVpn && resultCode == RESULT_OK) {
            startForegroundService(Intent(this, GrowVpnService::class.java))
        }
    }
}
