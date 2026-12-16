
package com.thenuka.edith

import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var language = "en-US"

    private lateinit var status: TextView
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 40)
            setBackgroundColor(Color.rgb(5, 12, 22))
        }

        val title = TextView(this).apply {
            text = "E.D.I.T.H."
            textSize = 38f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        result = TextView(this).apply {
            text = "Hello. I am E.D.I.T.H."
            textSize = 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 35, 10, 35)
        }

        val languageButton = Button(this).apply {
            text = "Language: English"
            setOnClickListener {
                language = if (language == "en-US") "si-LK" else "en-US"
                text = if (language == "en-US")
                    "Language: English" else "භාෂාව: සිංහල"
            }
        }

        val speakButton = Button(this).apply {
            text = "TALK TO E.D.I.T.H."
            textSize = 18f
            setOnClickListener { startListening() }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(result)

        layout.addView(languageButton)
        layout.addView(speakButton)

        setContentView(layout)
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition unavailable"
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 100
            )
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "Listening..."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                status.text = "Processing..."
            }

            override fun onError(error: Int) {
                status.text = "Try again"
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val command = matches?.firstOrNull() ?: ""
                result.text = command
                respond(command)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        speechRecognizer?.startListening(intent)
    }

    private fun respond(command: String) {
        val input = command.lowercase(Locale.ROOT)

        val answer = when {
            input.contains("hello") || input.contains("hi") ||
            input.contains("ආයුබෝවන්") ||
            input.contains("හෙලෝ") ->
                if (language == "si-LK")
                    "ආයුබෝවන්! මම එඩිත්."
                else "Hello! I am E.D.I.T.H."

            input.contains("time") || input.contains("වෙලාව") ->
                SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(Date())

            input.contains("date") || input.contains("දිනය") ->
                SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                    .format(Date())

            input.contains("your name") ||
            input.contains("ඔයාගේ නම") ->
                "I am E.D.I.T.H."

            else ->
                if (language == "si-LK")
                    "මට ඒ විධානය තවම තේරෙන්නේ නැහැ."
                else "I don't understand that command yet."
        }

        result.text = answer
        status.text = "SYSTEM ONLINE"

        tts?.language = if (language == "si-LK")
            Locale("si", "LK") else Locale.US

        tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "EDITH")
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
