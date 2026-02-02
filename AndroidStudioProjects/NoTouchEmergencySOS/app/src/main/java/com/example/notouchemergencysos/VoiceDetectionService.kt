package com.example.notouchemergencysos

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.app.*
import android.content.Intent
import android.net.Uri
import android.os.*
import android.speech.*
import android.util.Log
import androidx.core.app.NotificationCompat
import java.util.Locale

class VoiceDetectionService : Service(), RecognitionListener {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var recognizerIntent: Intent

    override fun onCreate() {
        super.onCreate()

        startForegroundNotification()   // 🔴 MUST BE FIRST

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(this)

        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer.startListening(recognizerIntent)
    }

    // -------------------------
    // Foreground Service
    // -------------------------
    private fun startForegroundServiceProperly() {
        val channelId = "voice_detection_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Voice Detection",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Emergency Voice Detection")
            .setContentText("Listening for HELP / SAVE ME")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    private fun startForegroundNotification() {

        val channelId = "voice_detection_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Emergency Voice Detection",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Emergency Voice Detection")
            .setContentText("Listening for HELP / SAVE ME")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }


    // -------------------------
    // Speech Recognition
    // -------------------------
    private fun startSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(this)

        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer.startListening(recognizerIntent)
    }

    override fun onResults(results: Bundle?) {
        val text = results
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.joinToString(" ")
            ?.lowercase() ?: ""

        Log.d("VOICE_RESULT", text)

        if (text.contains("help") || text.contains("save me")) {
            triggerEmergency()
        }

        restartListening()
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val partial = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.joinToString(" ")

        Log.d("VOICE_PARTIAL", partial ?: "")
    }

    override fun onError(error: Int) {
        Log.e("VOICE_ERROR", "Error: $error")
        restartListening()
    }

    private fun restartListening() {
        speechRecognizer.cancel()
        speechRecognizer.startListening(recognizerIntent)
    }

    // -------------------------
    // Emergency Trigger
    // -------------------------
    private fun triggerEmergency() {
        Log.d("EMERGENCY", "Trigger detected")

        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:9894569494") // 🔴 change number
            putExtra("sms_body", "🚨 EMERGENCY! Please help me immediately.")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(smsIntent)
    }

    // -------------------------
    // Required Overrides
    // -------------------------
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {
        Log.d("MIC_LEVEL", "Mic level: $rmsdB")
    }
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
        Log.d("VOICE_SERVICE", "Service destroyed")
    }
}
