
package com.example.weblocklite.vpn

import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import com.example.weblocklite.data.SiteStore
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class BlockVpnService : VpnService() {

    companion object {
        const val ACTION_START = "com.example.weblocklite.vpn.START"
        const val ACTION_STOP = "com.example.weblocklite.vpn.STOP"

        @Volatile
        var running = false

        private const val VPN_ADDRESS = "10.7.0.1"
        private const val DNS_ADDRESS = "10.7.0.2"
        private const val UPSTREAM_DNS = "8.8.8.8"
        private const val MAX_REPLY = 1400
    }

    private var tunnel: ParcelFileDescriptor? = null
    private var worker: Thread? = null
    private var pool: ExecutorService = Executors.newCachedThreadPool()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        SiteStore.init(applicationContext)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_STOP -> {
                stopVpn()
                SiteStore.setBlockingEnabled(false)
                stopSelf(startId)
            }

            ACTION_START, null -> {
                if (!running) {
                    startVpn()
                }
            }

            else -> {
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private fun startVpn() {
        val builder = Builder()
            .setSession("WebLock Lite")
            .addAddress(VPN_ADDRESS, 32)
            .addDnsServer(DNS_ADDRESS)
            .addRoute(DNS_ADDRESS, 32)
            .setMtu(1500)

        if (Build.VERSION.SDK_INT >= 29) {
            builder.setBlocking(true)
        }

        val fd = try {
            builder.establish()
        } catch (e: Exception) {
            null
        }

        if (fd == null) {
            running = false
            mainHandler.post {
                SiteStore.setBlockingEnabled(false)
            }
            stopSelf()
            return
        }

        tunnel = fd
        running = true

        worker = Thread {
            runLoop(fd)
        }.also {
            it.start()
        }

        mainHandler.post {
            SiteStore.setBlockingEnabled(true)
        }
    }

    private fun runLoop(fd: ParcelFileDescriptor) {
        val input = FileInputStream(fd.fileDescriptor)
        val output = FileOutputStream(fd.fileDescriptor)
        val buffer = ByteArray(32767)

        try {
            while (running) {
                val length = input.read(buffer)

                if (length > 0) {
                    handlePacket(buffer.copyOf(length), output)
                } else if (length < 0) {
                    break
                } else {
                    Thread.sleep(20)
                }
            }
        } catch (e: Exception) {
            // VPN interface closed.
        }
    }

    private fun handlePacket(
        packet: ByteArray,
        output: FileOutputStream
    ) {
        if (packet.size < 28) return

        val version = (packet[0].toInt() shr 4) and 0x0F
        if (version != 4) return

        val headerLength = (packet[0].toInt() and 0x0F) * 4
        val protocol = packet[9].toInt() and 0xFF

        if (protocol != 17) return
        if (packet.size < headerLength + 8) return

        val destPort =
            ((packet[headerLength + 2].toInt() and 0xFF) shl 8) or
                    (packet[headerLength + 3].toInt() and 0xFF)

        if (destPort != 53) return

        val dns = packet.copyOfRange(
            headerLength + 8,
            packet.size
        )

        val question = readQuestion(dns) ?: return
        val siteId = SiteStore.matchBlockedSiteId(question.name)

        if (siteId != null) {

            if (question.type == 1) {
                SiteStore.recordBlock(siteId)
            }

            val reply = buildBlockedReply(
                dns,
                question.endOffset
            )

            writeReply(
                output,
                packet,
                headerLength,
                reply
            )

        } else {
            pool.execute {
                forwardToRealDns(
                    dns,
                    packet,
                    headerLength,
                    output
                )
            }
        }
    }

    // ---------- DNS helpers ----------

    private class Question(
        val name: String,
        val type: Int,
        val endOffset: Int
    )

    private fun readQuestion(dns: ByteArray): Question? {
        if (dns.size < 12) return null

        val count =
            ((dns[4].toInt() and 0xFF) shl 8) or
                    (dns[5].toInt() and 0xFF)

        if (count < 1) return null

        var pos = 12
        val name = StringBuilder()

        while (true) {
            if (pos >= dns.size) return null

            val len = dns[pos].toInt() and 0xFF

            if (len == 0) {
                pos++
                break
            }

            if ((len and 0xC0) != 0) return null
            if (pos + 1 + len > dns.size) return null

            if (name.isNotEmpty()) {
                name.append('.')
            }

            name.append(
                String(
                    dns,
                    pos + 1,
                    len,
                    Charsets.US_ASCII
                )
            )

            pos += 1 + len
        }

        if (pos + 4 > dns.size) return null

        val type =
            ((dns[pos].toInt() and 0xFF) shl 8) or
                    (dns[pos + 1].toInt() and 0xFF)

        return Question(
            name.toString().lowercase(),
            type,
            pos + 4
        )
    }

    private fun buildBlockedReply(
        query: ByteArray,
        questionEnd: Int
    ): ByteArray {

        val reply = query.copyOfRange(0, questionEnd)

        reply[2] = 0x81.toByte()
        reply[3] = 0x83.toByte()

        reply[4] = 0
        reply[5] = 1

        for (i in 6..11) {
            reply[i] = 0
        }

        return reply
    }

    // ---------- DNS forwarding ----------

    private fun forwardToRealDns(
        dns: ByteArray,
        request: ByteArray,
        headerLength: Int,
        output: FileOutputStream
    ) {
        var socket: DatagramSocket? = null

        try {
            socket = DatagramSocket()
            protect(socket)
            socket.soTimeout = 3000

            val server = InetAddress.getByName(UPSTREAM_DNS)

            socket.send(
                DatagramPacket(
                    dns,
                    dns.size,
                    server,
                    53
                )
            )

            val buffer = ByteArray(4096)

            val answer = DatagramPacket(
                buffer,
                buffer.size
            )

            socket.receive(answer)

            if (answer.length <= MAX_REPLY) {
                writeReply(
                    output,
                    request,
                    headerLength,
                    buffer.copyOf(answer.length)
                )
            }

        } catch (e: Exception) {
            // DNS request failed or timed out.
        } finally {
            socket?.close()
        }
    }

    // ---------- Packet building ----------

    private fun writeReply(
        output: FileOutputStream,
        request: ByteArray,
        headerLength: Int,
        dnsReply: ByteArray
    ) {
        val total = 20 + 8 + dnsReply.size
        val p = ByteArray(total)

        // IPv4 header
        p[0] = 0x45.toByte()
        p[2] = (total shr 8).toByte()
        p[3] = total.toByte()
        p[6] = 0x40.toByte()
        p[8] = 64
        p[9] = 17

        System.arraycopy(request, 16, p, 12, 4)
        System.arraycopy(request, 12, p, 16, 4)

        val sum = checksum(p, 0, 20)

        p[10] = (sum shr 8).toByte()
        p[11] = sum.toByte()

        // UDP header
        p[20] = 0
        p[21] = 53

        p[22] = request[headerLength]
        p[23] = request[headerLength + 1]

        val udpLength = 8 + dnsReply.size

        p[24] = (udpLength shr 8).toByte()
        p[25] = udpLength.toByte()

        // UDP checksum 0 is allowed for IPv4.
        System.arraycopy(
            dnsReply,
            0,
            p,
            28,
            dnsReply.size
        )

        synchronized(output) {
            output.write(p)
        }
    }

    private fun checksum(
        data: ByteArray,
        offset: Int,
        length: Int
    ): Int {

        var sum = 0L
        var i = offset

        while (i < offset + length - 1) {
            sum += (
                    ((data[i].toInt() and 0xFF) shl 8) or
                            (data[i + 1].toInt() and 0xFF)
                    )
            i += 2
        }

        if ((length and 1) == 1) {
            sum += (
                    (data[offset + length - 1].toInt() and 0xFF) shl 8
                    )
        }

        while ((sum shr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum shr 16)
        }

        return (sum.inv() and 0xFFFF).toInt()
    }

    // ---------- Stop ----------

    private fun stopVpn() {
        running = false

        try {
            tunnel?.close()
        } catch (e: Exception) {
            // Ignore close errors.
        }

        tunnel = null

        worker?.interrupt()
        worker = null
    }

    override fun onRevoke() {
        stopVpn()

        mainHandler.post {
            SiteStore.setBlockingEnabled(false)
        }

        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        pool.shutdownNow()
        super.onDestroy()
    }
}
