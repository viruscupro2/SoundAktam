package com.pc2phonemic

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioAttributes
import java.net.Socket
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    @Volatile private var running = false
    private var socket: Socket? = null
    private var track: AudioTrack? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        val title = TextView(this).apply {
            text = "PC2PHONE_MIC\n\nPC sesini USB üzerinden telefona aktar"
            textSize = 22f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Hazır. Önce PC'de Python sunucusunu başlat."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 28)
        }
        val start = Button(this).apply {
            text = "BAĞLAN / SESİ DİNLE"
            setOnClickListener { if (!running) connectAudio() }
        }
        val stop = Button(this).apply {
            text = "DURDUR"
            setOnClickListener { stopAudio() }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun connectAudio() {
        running = true
        status.text = "USB yönlendirmesine bağlanıyor..."
        thread {
            try {
                // adb reverse tcp:5000 tcp:5000 ile USB üzerinden yönlendirilir.
                socket = Socket("127.0.0.1", 5000)
                socket!!.tcpNoDelay = true
                val minBuffer = AudioTrack.getMinBufferSize(
                    48000, AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = maxOf(minBuffer, 8192)
                track = AudioTrack(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                    AudioFormat.Builder()
                        .setSampleRate(48000)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build(),
                    bufferSize,
                    AudioTrack.MODE_STREAM,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
                track?.play()
                runOnUiThread { status.text = "Bağlandı! Bilgisayar sesini telefonda dinliyorsun." }
                val input = socket!!.getInputStream()
                val bytes = ByteArray(4096)
                while (running) {
                    val count = input.read(bytes)
                    if (count <= 0) break
                    track?.write(bytes, 0, count)
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Bağlantı hatası: ${e.message}\nPython sunucusu çalışıyor mu?" }
            } finally {
                stopAudio()
            }
        }
    }

    private fun stopAudio() {
        running = false
        try { socket?.close() } catch (_: Exception) {}
        try { track?.stop() } catch (_: Exception) {}
        try { track?.release() } catch (_: Exception) {}
        track = null
        socket = null
        runOnUiThread { status.text = "Durduruldu." }
    }

    override fun onDestroy() {
        stopAudio()
        super.onDestroy()
    }
}
