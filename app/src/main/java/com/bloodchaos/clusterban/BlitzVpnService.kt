package com.bloodchaos.clusterban

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import kotlin.concurrent.thread

class BlitzVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    @Volatile
    private var isRunning = false

    companion object {
        const val ACTION_START = "com.bloodchaos.clusterban.ACTION_START"
        const val ACTION_STOP = "com.bloodchaos.clusterban.ACTION_STOP"
        private const val CHANNEL_ID = "bloodchaos_vpn_channel"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVpn()
                return START_NOT_STICKY
            }
            else -> {
                startVpn()
                return START_STICKY
            }
        }
    }

    private fun startVpn() {
        if (isRunning) return
        createNotificationChannel()
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Bloodchaos cluster ban")
                .setContentText("Новогодний VPN-фильтр кластеров активен")
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification()
        }
        startForeground(2027, notification)

        val builder = Builder()
            .setSession("Bloodchaos cluster ban")
            .addAddress("10.0.0.1", 32)
            .addDnsServer("10.0.0.2")
            .addRoute("10.0.0.2", 32)

        vpnInterface = builder.establish() ?: return
        isRunning = true
        FilterState.isVpnRunning.value = true

        thread(name = "BloodchaosVpnThread") {
            runPacketLoop()
        }
    }

    private fun runPacketLoop() {
        val fd = vpnInterface?.fileDescriptor ?: return
        val input = FileInputStream(fd)
        val output = FileOutputStream(fd)
        val packet = ByteArray(32767)

        while (isRunning) {
            try {
                val length = input.read(packet)
                if (length <= 0) {
                    Thread.sleep(10)
                    continue
                }
                handleIpPacket(packet, length, output)
            } catch (_: Exception) {
                if (!isRunning) break
            }
        }
    }

    private fun handleIpPacket(raw: ByteArray, length: Int, output: FileOutputStream) {
        val version = (raw[0].toInt() shr 4) and 0xF
        if (version != 4) return

        val ihl = (raw[0].toInt() and 0xF) * 4
        val protocol = raw[9].toInt() and 0xFF
        if (protocol != 17 || length < ihl + 8) return

        val srcIp = raw.copyOfRange(12, 16)
        val dstIp = raw.copyOfRange(16, 20)

        val srcPort = ((raw[ihl].toInt() and 0xFF) shl 8) or (raw[ihl + 1].toInt() and 0xFF)
        val dstPort = ((raw[ihl + 2].toInt() and 0xFF) shl 8) or (raw[ihl + 3].toInt() and 0xFF)

        if (dstPort != 53) return

        val dnsOffset = ihl + 8
        val dnsLen = length - dnsOffset
        if (dnsLen <= 12) return

        val dnsPayload = raw.copyOfRange(dnsOffset, length)
        val queriedDomain = parseDnsDomain(dnsPayload)

        val dnsResponse: ByteArray? = if (queriedDomain != null && FilterState.isHostBlocked(queriedDomain)) {
            buildNxDomainResponse(dnsPayload)
        } else {
            forwardDnsToUpstream(dnsPayload)
        }

        if (dnsResponse != null) {
            val responsePacket = buildUdpIpPacket(
                srcIp = dstIp,
                dstIp = srcIp,
                srcPort = dstPort,
                dstPort = srcPort,
                payload = dnsResponse
            )
            synchronized(output) {
                output.write(responsePacket)
            }
        }
    }

    private fun parseDnsDomain(dns: ByteArray): String? {
        return try {
            var pos = 12
            val sb = StringBuilder()
            while (pos < dns.size) {
                val len = dns[pos].toInt() and 0xFF
                if (len == 0) break
                if (pos + 1 + len > dns.size) return null
                if (sb.isNotEmpty()) sb.append('.')
                sb.append(String(dns, pos + 1, len, Charsets.UTF_8))
                pos += len + 1
            }
            sb.toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun buildNxDomainResponse(query: ByteArray): ByteArray {
        val resp = query.copyOf()
        resp[2] = (resp[2].toInt() or 0x80).toByte()
        resp[3] = ((resp[3].toInt() and 0xF0) or 0x03).toByte()
        for (i in 6..11) resp[i] = 0
        return resp
    }

    private fun forwardDnsToUpstream(query: ByteArray): ByteArray? {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket()
            protect(socket)
            socket.soTimeout = 2000
            val upstream = InetAddress.getByName("8.8.8.8")
            socket.send(DatagramPacket(query, query.size, upstream, 53))
            val buf = ByteArray(4096)
            val reply = DatagramPacket(buf, buf.size)
            socket.receive(reply)
            buf.copyOf(reply.length)
        } catch (_: Exception) {
            null
        } finally {
            socket?.close()
        }
    }

    private fun buildUdpIpPacket(
        srcIp: ByteArray,
        dstIp: ByteArray,
        srcPort: Int,
        dstPort: Int,
        payload: ByteArray
    ): ByteArray {
        val udpLen = 8 + payload.size
        val totalLen = 20 + udpLen
        val buf = ByteBuffer.allocate(totalLen)

        buf.put(0x45.toByte())
        buf.put(0x00.toByte())
        buf.putShort(totalLen.toShort())
        buf.putShort(0)
        buf.putShort(0x4000.toShort())
        buf.put(64.toByte())
        buf.put(17.toByte())
        buf.putShort(0)
        buf.put(srcIp)
        buf.put(dstIp)

        val arr = buf.array()
        var sum = 0
        for (i in 0 until 20 step 2) {
            sum += ((arr[i].toInt() and 0xFF) shl 8) or (arr[i + 1].toInt() and 0xFF)
        }
        while ((sum shr 16) > 0) {
            sum = (sum and 0xFFFF) + (sum shr 16)
        }
        val ipChecksum = sum.inv() and 0xFFFF
        arr[10] = (ipChecksum shr 8).toByte()
        arr[11] = (ipChecksum and 0xFF).toByte()

        buf.putShort(srcPort.toShort())
        buf.putShort(dstPort.toShort())
        buf.putShort(udpLen.toShort())
        buf.putShort(0)
        buf.put(payload)

        return arr
    }

    private fun stopVpn() {
        isRunning = false
        FilterState.isVpnRunning.value = false
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }
        vpnInterface = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bloodchaos cluster ban",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }
}
