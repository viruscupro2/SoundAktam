
package com.pc2phonemic

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {

    private val running = AtomicBoolean(false)

    @Volatile
    private var socket: Socket? = null

    @Volatile
    private var audioTrack: AudioTrack? = null

    private lateinit var statusText: TextView
    private lateinit var detailText: TextView
    private lateinit var connectButton: Button
    private lateinit var disconnectButton: Button
    private lateinit var logs: TextView
    private lateinit var logScroll: ScrollView

    private val blue = Color.rgb(48, 115, 220)
    private val dark = Color.rgb(35, 48, 68)
    private val gray = Color.rgb(105, 119, 139)
    private val green = Color.rgb(35, 155, 105)
    private val red = Color.rgb(205, 70, 70)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        createInterface()
        addLog("PC2PHONE_MIC hazır.")
        addLog("Bilgisayar bağlantısı bekleniyor.")
    }

    private fun createInterface() {
        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(Color.rgb(246, 248, 252))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        header.addView(label(
            "PC2PHONE_MIC",
            27f,
            dark,
            true
        ))

        header.addView(label(
            "LIVE AUDIO CONNECTION",
            11f,
            gray,
            true
        ))

        main.addView(header)

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.WHITE)
            elevation = 3f
        }

        val statusTitle = label(
            "BAĞLANTI DURUMU",
            12f,
            gray,
            true
        )

        statusCard.addView(statusTitle)

        statusText = label(
            "HAZIR",
            25f,
            blue,
            true
        )

        statusCard.addView(statusText)

        detailText = label(
            "Bilgisayar bağlantısı bekleniyor.",
            13f,
            gray
        )

        statusCard.addView(detailText)

        val cardParams = LinearLayout.LayoutParams(
            -1, -2
        ).apply {
            topMargin = 28
        }

        main.addView(statusCard, cardParams)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        connectButton = Button(this).apply {
            text = "BAĞLAN"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                connectToPC()
            }
        }

        disconnectButton = Button(this).apply {
            text = "BAĞLANTIYI KES"
            isAllCaps = false
            textSize = 14f
            setTextColor(dark)
            setBackgroundColor(Color.rgb(226, 232, 241))
            isEnabled = false
            setOnClickListener {
                disconnect()
            }
        }

        buttons.addView(
            connectButton,
            LinearLayout.LayoutParams(0, 58, 1f).apply {
                rightMargin = 6
            }
        )

        buttons.addView(
            disconnectButton,
            LinearLayout.LayoutParams(0, 58, 1f).apply {
                leftMargin = 6
            }
        )

        main.addView(
            buttons,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = 18
            }
        )

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(Color.WHITE)
            elevation = 2f
        }

        infoCard.addView(label(
            "BAĞLANTI BİLGİLERİ",
            12f,
            gray,
            true
        ))

        infoCard.addView(label(
            "Adres: 127.0.0.1",
            14f,
            dark
        ))

        infoCard.addView(label(
            "Port: 5000  |  48 kHz Stereo",
            14f,
            dark
        ))

        main.addView(
            infoCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = 18
            }
        )

        main.addView(
            label("İŞLEM KAYITLARI", 12f, gray, true),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = 22
                bottomMargin = 8
            }
        )

        logScroll = ScrollView(this).apply {
            setBackgroundColor(Color.WHITE)
            elevation = 2f
        }

        logs = TextView(this).apply {
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(dark)
            setPadding(14, 14, 14, 14)
        }

        logScroll.addView(logs)

        main.addView(
            logScroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(main)
    }

    private fun label(
        textValue: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = textValue
            textSize = size
            setTextColor(color)
            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
            setPadding(0, 5, 0, 5)
        }
    }

    private fun addLog(message: String) {
        runOnUiThread {
            logs.append("• $message\n")
            logScroll.post {
                logScroll.fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    private fun setStatus(
        title: String,
        detail: String,
        color: Int
    ) {
        runOnUiThread {
            statusText.text = title
            statusText.setTextColor(color)
            detailText.text = detail
        }
    }

    private fun connectToPC() {
        if (!running.compareAndSet(false, true)) return

        connectButton.isEnabled = false
        disconnectButton.isEnabled = true

        setStatus(
            "BAĞLANIYOR...",
            "Bilgisayar aranıyor.",
            blue
        )

        addLog("Bağlantı başlatıldı.")

        Thread {
            try {
                val newSocket = Socket()
                socket = newSocket

                newSocket.connect(
                    java.net.InetSocketAddress(
                        "127.0.0.1",
                        5000
                    ),
                    5000
                )

                if (!running.get()) {
                    newSocket.close()
                    return@Thread
                }

                newSocket.soTimeout = 0

                setStatus(
                    "BAĞLANDI",
                    "Bilgisayardan ses alınıyor.",
                    green
                )

                addLog("Bilgisayara bağlanıldı.")

                startAudio(newSocket)

            } catch (e: Exception) {
                if (running.get()) {
                    addLog("Bağlantı hatası: ${e.message}")
                    setStatus(
                        "BAĞLANTI HATASI",
                        e.message ?: "Bağlantı kurulamadı.",
                        red
                    )
                }
            } finally {
                running.set(false)

                try {
                    audioTrack?.stop()
                } catch (_: Exception) {}

                try {
                    audioTrack?.release()
                } catch (_: Exception) {}

                audioTrack = null

                try {
                    socket?.close()
                } catch (_: Exception) {}

                socket = null

                runOnUiThread {
                    connectButton.isEnabled = true
                    disconnectButton.isEnabled = false

                    if (statusText.text == "BAĞLANDI") {
                        setStatus(
                            "BAĞLANTI KESİLDİ",
                            "Ses aktarımı sona erdi.",
                            gray
                        )
                    }
                }
            }
        }.start()
    }

    private fun startAudio(connection: Socket) {
        val minBuffer = AudioTrack.getMinBufferSize(
            48000,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        if (minBuffer <= 0) {
            throw Exception("Ses sistemi başlatılamadı: $minBuffer")
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_MUSIC
                    )
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(48000)
                    .setEncoding(
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    .setChannelMask(
                        AudioFormat.CHANNEL_OUT_STEREO
                    )
                    .build()
            )
            .setBufferSizeInBytes(
                maxOf(minBuffer * 2, 16384)
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        val input = connection.getInputStream()
        val buffer = ByteArray(4096)

        addLog("Ses alıcısı başlatıldı.")

        while (running.get()) {
            val count = input.read(buffer)

            if (count == -1) {
                throw Exception("Bilgisayar bağlantıyı kapattı.")
            }

            var offset = 0

            while (offset < count && running.get()) {
                val written = track.write(
                    buffer,
                    offset,
                    count - offset,
                    AudioTrack.WRITE_BLOCKING
                )

                if (written < 0) {
                    throw Exception("Ses oynatma hatası: $written")
                }

                offset += written
            }
        }
    }

    private fun disconnect() {
        if (!running.get()) return

        addLog("Bağlantı kesiliyor...")
        running.set(false)

        try {
            socket?.close()
        } catch (_: Exception) {}

        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (_: Exception) {}

        setStatus(
            "DURDURULUYOR",
            "Bağlantı kapatılıyor.",
            gray
        )
    }

    override fun onDestroy() {
        running.set(false)

        try {
            socket?.close()
        } catch (_: Exception) {}

        try {
            audioTrack?.release()
        } catch (_: Exception) {}

        super.onDestroy()
    }
}
