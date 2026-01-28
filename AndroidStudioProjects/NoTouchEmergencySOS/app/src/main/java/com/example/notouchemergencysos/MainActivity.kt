package com.example.notouchemergencysos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var recognizerIntent: Intent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val serviceIntent = Intent(this, VoiceDetectionService::class.java)
        startForegroundService(serviceIntent)

        val tv = TextView(this)
        tv.text = "🎧 Listening for emergency words...\nSay: HELP / SAVE ME"
        tv.textSize = 18f
        tv.setPadding(40, 200, 40, 40)
        setContentView(tv)

        // Mic permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                1
            )
        } else {
            startListening()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startListening()
        }
    }

    private fun startListening() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                Log.d("SR", "Ready for speech")
            }

            override fun onBeginningOfSpeech() {
                Log.d("SR", "Speech started")
            }

            override fun onRmsChanged(rmsdB: Float) {
                Log.d("MIC", "Mic level: $rmsdB")
            }

            override fun onResults(results: Bundle?) {
                val matches =
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)

                matches?.forEach {
                    Log.d("RESULT", it)
                    if (it.lowercase().contains("help") ||
                        it.lowercase().contains("save me")
                    ) {
                        Toast.makeText(
                            this@MainActivity,
                            "🚨 EMERGENCY DETECTED",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                // restart listening
                speechRecognizer.startListening(recognizerIntent)
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onError(error: Int) {
                Log.e("SR_ERROR", error.toString())
                speechRecognizer.startListening(recognizerIntent)
            }

            override fun onEndOfSpeech() {
                Log.d("SR", "Speech ended")
            }

            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(recognizerIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}
