package com.jarvis.universal

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.graphics.Color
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
        layout.addView(micButton)

        setContentView(layout)

        speech = JarvisSpeech(
            this,
            onResult = { command ->
                conversation.text = "आप: $command"
                status.text = "VOICE RECEIVED"

                val reply = "जी सर, मैंने आपकी बात सुनी।"
                conversation.append("\n\nJARVIS: $reply")
                voice.speak(reply)
            },
            onError = { error ->
                status.text = error
            }
        )
    }

    private fun startVoice() {
        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                100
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
            requestCode, permissions, grantResults
        )

        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startVoice()
        } else {
            Toast.makeText(
                this,
                "Microphone permission जरूरी है",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        speech.stopListening()
        voice.release()
        super.onDestroy()
    }
}
