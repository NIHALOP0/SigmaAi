package com.sigma.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var speechIntent: Intent
    private lateinit var tts: TextToSpeech

    private lateinit var status: TextView
    private lateinit var micButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        micButton = findViewById(R.id.micButton)

        tts = TextToSpeech(this, this)

        requestMicrophonePermission()

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            setupSpeechRecognizer()
        } else {
            status.text = "SPEECH NOT AVAILABLE"
        }

        micButton.setOnClickListener {
            startListening()
        }
    }

    private fun requestMicrophonePermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                100
            )
        }
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        speechIntent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
            )
            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                true
            )
        }

        speechRecognizer.setRecognitionListener(
            object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    status.text = "LISTENING..."
                }

                override fun onBeginningOfSpeech() {
                    status.text = "HEARING..."
                }

                override fun onEndOfSpeech() {
                    status.text = "PROCESSING..."
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    val text = matches?.firstOrNull()?.lowercase(Locale.getDefault())

                    if (!text.isNullOrEmpty()) {
                        handleCommand(text)
                    } else {
                        status.text = "READY"
                    }
                }

                override fun onError(error: Int) {
                    status.text = "TRY AGAIN"
                }

                override fun onPartialResults(partialResults: Bundle?) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onEvent(
                    eventType: Int,
                    params: Bundle?
                ) {}
            }
        )
    }

    private fun startListening() {
        status.text = "LISTENING..."
        speechRecognizer.startListening(speechIntent)
    }

    private fun handleCommand(text: String) {

        status.text = text.uppercase(Locale.getDefault())

        when {
            text.contains("hello sigma") ||
            text.contains("hello") -> {
                speak("Hello Sigma, I am ready.")
            }

            text.contains("youtube") -> {
                speak("Opening YouTube.")
                openUrl("https://youtube.com")
            }

            text.contains("camera") -> {
                speak("Opening camera.")
                val intent = Intent(
                    "android.media.action.IMAGE_CAPTURE"
                )
                startActivity(intent)
            }

            else -> {
                speak("I heard you say $text.")
            }
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = android.net.Uri.parse(url)
        startActivity(intent)
    }

    private fun speak(text: String) {
        tts.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "SIGMA_REPLY"
        )
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        }
    }

    override fun onDestroy() {
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }

        tts.stop()
        tts.shutdown()

        super.onDestroy()
    }
}
