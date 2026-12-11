package com.jarvis.universal

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var voice: JarvisVoice
    private lateinit var speech: JarvisSpeech
    private lateinit var brain: JarvisBrain

    private lateinit var status: TextView
    private lateinit var conversation: TextView
    private lateinit var questionInput: EditText

    companion object {
        private const val REQUEST_MODEL = 200
        private const val REQUEST_MIC = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        voice = JarvisVoice(this)
        brain = JarvisBrain(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(5, 12, 28))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        val subtitle = TextView(this).apply {
            text = "UNIVERSAL INTELLIGENCE"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        status = TextView(this).apply {
            text = "SYSTEM READY"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
        }

        conversation = TextView(this).apply {
            text = "सर, मैं आपकी सेवा में तैयार हूँ।"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        questionInput = EditText(this).apply {
            hint = "अपना सवाल लिखें..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setSingleLine(false)
        }

        val askButton = Button(this).apply {
            text = "ASK JARVIS"
            setOnClickListener {
                val question = questionInput.text.toString().trim()

                if (question.isNotEmpty()) {
                    questionInput.text.clear()
                    askJarvis(question)
                }
            }
        }

        val downloadButton = Button(this).apply {
            text = "DOWNLOAD AI MODEL"
            setOnClickListener {
                status.text = "OPENING MODEL DOWNLOAD..."
                JarvisModelDownloader.openDownloadPage(this@MainActivity)
            }
        }

        val importButton = Button(this).apply {
            text = "IMPORT AI MODEL"
            setOnClickListener {
                openModelPicker()
            }
        }

        val micButton = Button(this).apply {
            text = "START LISTENING"
            setOnClickListener {
                startVoice()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(conversation)
        layout.addView(questionInput)
        layout.addView(askButton)
        layout.addView(downloadButton)
        layout.addView(importButton)
        layout.addView(micButton)

        setContentView(layout)

        speech = JarvisSpeech(
            this,
            onResult = { command ->
                askJarvis(command)
            },
            onError = { error ->
                status.text = error
            }
        )

        val modelFile = File(
            filesDir,
            "models/jarvis.litertlm"
        )

        if (modelFile.exists()) {
            loadBrain()
        }
    }

    private fun loadBrain() {
        status.text = "LOADING AI MODEL..."

        brain.initialize { message ->
            status.text = message
        }
    }

    private fun askJarvis(question: String) {
        status.text = "JARVIS THINKING..."
        conversation.text = "आप: $question"

        brain.ask(question) { answer ->
            conversation.text = "JARVIS: $answer"
            status.text = "RESPONSE READY"
            voice.speak(answer)
        }
    }

    private fun openModelPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, REQUEST_MODEL)
    }

    @Deprecated("Using Activity result callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_MODEL &&
            resultCode == RESULT_OK
        ) {
            val uri: Uri = data?.data ?: return

            status.text = "IMPORTING MODEL..."

            Thread {
                val success = JarvisModelImporter.importModel(
                    this,
                    uri
                )

                runOnUiThread {
                    if (success) {
                        conversation.text =
                            "मॉडल कॉपी हो गया। अब लोड कर रहा हूँ।"
                        loadBrain()
                    } else {
                        status.text = "MODEL IMPORT FAILED"

                        Toast.makeText(
                            this,
                            "मॉडल कॉपी नहीं हो पाया।",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }.start()
        }
    }

    private fun startVoice() {
        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_MIC
            )
            return
        }

        status.text = "LISTENING..."
        speech.startListening()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_MIC &&
            grantResults.isNotEmpty() &&
            grantResults[0] ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            startVoice()
        } else if (requestCode == REQUEST_MIC) {
            Toast.makeText(
                this,
                "Microphone permission जरूरी है",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        if (::speech.isInitialized) {
            speech.stopListening()
        }

        if (::brain.isInitialized) {
            brain.close()
        }

        if (::voice.isInitialized) {
            voice.release()
        }

        super.onDestroy()
    }
}
