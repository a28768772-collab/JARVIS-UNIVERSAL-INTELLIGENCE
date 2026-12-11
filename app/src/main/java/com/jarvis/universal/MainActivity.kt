package com.jarvis.universal

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var voice: JarvisVoice
    private lateinit var speech: JarvisSpeech
    private lateinit var status: TextView
    private lateinit var conversation: TextView

    companion object {
        private const val REQUEST_MODEL = 200
        private const val REQUEST_MIC = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        voice = JarvisVoice(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(5, 12, 28))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        val subtitle = TextView(this).apply {
            text = "UNIVERSAL INTELLIGENCE"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        status = TextView(this).apply {
            text = "\nSYSTEM READY"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
        }

        conversation = TextView(this).apply {
            text = "\nसर, मैं आपकी सेवा में तैयार हूँ।"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        val importButton = Button(this).apply {
            text = "📁 IMPORT AI MODEL"
            textSize = 17f
            setOnClickListener {
                openModelPicker()
            }
        }

        val micButton = Button(this).apply {
            text = "🎙 START LISTENING"
            textSize = 17f
            setOnClickListener {
                startVoice()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(conversation)
        layout.addView(importButton)
        layout.addView(micButton)

        setContentView(layout)

        speech = JarvisSpeech(
            this,
            onResult = { command ->
                conversation.text = "आप: $command"

                val reply = "जी सर, मैंने आपकी बात सुनी।"
                conversation.append("\n\nJARVIS: $reply")
                status.text = "VOICE RECEIVED"
                voice.speak(reply)
            },
            onError = { error ->
                status.text = error
            }
        )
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
                        status.text = "MODEL IMPORTED"
                        conversation.text =
                            "मॉडल सफलतापूर्वक कॉपी हो गया।"
                        Toast.makeText(
                            this,
                            "AI Model Imported",
                            Toast.LENGTH_LONG
                        ).show()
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
            ) != PackageManager.PERMISSION_GRANTED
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
            grantResults[0] == PackageManager.PERMISSION_GRANTED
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

        if (::voice.isInitialized) {
            voice.release()
        }

        super.onDestroy()
    }
}
