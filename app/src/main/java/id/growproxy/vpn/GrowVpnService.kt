package id.growproxy.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.util.concurrent.atomic.AtomicBoolean

class GrowVpnService : VpnService() {
    private var tun: ParcelFileDescriptor? = null
    private val running = AtomicBoolean(false)
    private var reader: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        startForeground(7, buildNotification())
        if (!running.get()) startDiagnosticTunnel()
        return START_NOT_STICKY
    }

    private fun startDiagnosticTunnel() {
        // Deliberately routes only the test subnet. It does NOT capture or disrupt
        // normal phone/Game traffic while the forwarding engine is not integrated.
        tun = Builder()
            .setSession("GrowProxy diagnostic")
            .addAddress("10.77.0.2", 24)
            .addRoute("10.77.0.0", 24)
            .addDnsServer("1.1.1.1")
            .setMtu(1500)
            .establish()

        if (tun == null) {
            stopSelf()
            return
        }

        running.set(true)
        val fd = tun!!.fileDescriptor
        reader = Thread {
            try {
                FileInputStream(fd).use { input ->
                    val packet = ByteArray(32767)
                    while (running.get()) {
                        val count = input.read(packet)
                        if (count <= 0) break
                        // Diagnostic only: count packets; do not drop or alter game traffic.
                        NativeBridge.onPacketObserved(count)
                    }
                }
            } catch (_: Exception) {
                // Closing the TUN descriptor ends the reader.
            }
        }.apply { name = "GrowProxy-TUN-monitor"; start() }
    }

    override fun onRevoke() {
        stopTunnel()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }

    private fun stopTunnel() {
        running.set(false)
        try { tun?.close() } catch (_: Exception) {}
        tun = null
        reader?.interrupt()
        reader = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("growproxy", "GrowProxy VPN", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "growproxy") else Notification.Builder(this)
        return builder.setContentTitle("GrowProxy VPN Starter")
            .setContentText("Diagnostic tunnel aktif — belum meneruskan trafik game")
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .build()
    }
}
