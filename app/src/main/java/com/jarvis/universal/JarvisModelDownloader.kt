package com.jarvis.universal

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object JarvisModelDownloader {

    private const val MODEL_URL =
        "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.litertlm?download=true"

    fun openDownloadPage(context: Context) {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(MODEL_URL)
            )

            context.startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Download page नहीं खुल पाया।",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
