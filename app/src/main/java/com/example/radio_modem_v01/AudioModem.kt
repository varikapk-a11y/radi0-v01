package com.example.radio_modem_v01

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import kotlin.concurrent.thread

class AudioModem {

    private val sampleRate = 44100
    private val channelConfigOut = AudioFormat.CHANNEL_OUT_MONO
    private val channelConfigIn = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    private var audioTrack: AudioTrack? = null
    private var audioRecord: AudioRecord? = null
    private var isTransmitting = false
    private var isReceiving = false

    private var modulatorHandle: Long = 0
    private var demodulatorHandle: Long = 0

    init {
        modulatorHandle = nativeInitModulator()
        demodulatorHandle = nativeInitDemodulator()
    }

    fun startTransmission(text: String) {
        if (isTransmitting || modulatorHandle == 0L) return

        Log.d(TAG, "Starting transmission...")
        isTransmitting = true

        thread {
            try {
                val audioSamples = nativeModulate(modulatorHandle, text)
                if (audioSamples.isEmpty()) {
                    Log.e(TAG, "Modulation failed or returned empty samples.")
                    return@thread
                }

                val bufferSize = AudioTrack.getMinBufferSize(sampleRate, channelConfigOut, audioFormat)
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(audioFormat)
                            .setSampleRate(sampleRate)
                            .setChannelMask(channelConfigOut)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(bufferSize, audioSamples.size))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack?.play()
                Log.d(TAG, "Playing modulated audio...")

                audioTrack?.write(audioSamples, 0, audioSamples.size)

            } catch (e: Exception) {
                Log.e(TAG, "Transmission failed", e)
            } finally {
                stopTransmission()
            }
        }
    }

    fun stopTransmission() {
        if (!isTransmitting) return
        Log.d(TAG, "Stopping transmission.")
        isTransmitting = false
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }

    @SuppressLint("MissingPermission")
    fun startReception(onTextReceived: (String) -> Unit) {
        if (isReceiving || demodulatorHandle == 0L) return

        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfigIn, audioFormat)
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfigIn,
            audioFormat,
            bufferSize
        )

        Log.d(TAG, "Starting reception...")
        isReceiving = true
        audioRecord?.startRecording()

        thread {
            val audioBuffer = ByteArray(bufferSize)
            while (isReceiving) {
                val readSize = audioRecord?.read(audioBuffer, 0, audioBuffer.size) ?: 0
                if (readSize > 0) {
                    val receivedText = nativeDemodulate(demodulatorHandle, audioBuffer)
                    if (receivedText.isNotEmpty()) {
                        Log.d(TAG, "Received text: $receivedText")
                        onTextReceived(receivedText)
                    }
                }
            }
        }
    }

    fun stopReception() {
        if (!isReceiving) return
        Log.d(TAG, "Stopping reception.")
        isReceiving = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
    
    fun release() {
        stopTransmission()
        stopReception()
        nativeDestroyModulator(modulatorHandle)
        nativeDestroyDemodulator(demodulatorHandle)
        modulatorHandle = 0
        demodulatorHandle = 0
    }

    private external fun nativeInitModulator(): Long
    private external fun nativeDestroyModulator(handler: Long)
    private external fun nativeModulate(handler: Long, text: String): ByteArray
    private external fun nativeInitDemodulator(): Long
    private external fun nativeDestroyDemodulator(handler: Long)
    private external fun nativeDemodulate(handler: Long, audioSamples: ByteArray): String

    companion object {
        private const val TAG = "AudioModem"

        init {
            System.loadLibrary("radio_modem_v01")
        }
    }
}