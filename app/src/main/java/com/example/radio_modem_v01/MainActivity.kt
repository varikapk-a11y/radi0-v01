package com.example.radio_modem_v01

import android.Manifest
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.radio_modem_v01.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var audioModem: AudioModem? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.d(TAG, "Разрешение на запись аудио получено")
                initializeModem()
            } else {
                Log.e(TAG, "Разрешение на запись аудио не получено")
                Toast.makeText(this, "Необходимо разрешение на запись аудио", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            initializeModem()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        binding.buttonTransmit.setOnClickListener {
            val text = binding.textToTransmit.text.toString()
            if (text.isNotEmpty()) {
                audioModem?.startTransmission(text)
            } else {
                Toast.makeText(this, "Введите текст для передачи", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonReceive.setOnClickListener {
            binding.receivedText.text = ""
            audioModem?.startReception { receivedText ->
                runOnUiThread {
                    binding.receivedText.append(receivedText)
                }
            }
            Toast.makeText(this, "Прием начат...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeModem() {
        try {
            audioModem = AudioModem()
            Toast.makeText(this, "Модем инициализирован", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка инициализации модема", e)
            Toast.makeText(this, "Ошибка инициализации модема: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioModem?.release()
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}