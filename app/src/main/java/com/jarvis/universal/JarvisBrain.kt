package com.jarvis.universal

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File
import java.util.concurrent.Executors

class JarvisBrain(context: Context) {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    private var engine: Engine? = null
    private var conversation:
        com.google.ai.edge.litertlm.Conversation? = null

    @Volatile
    private var ready = false

    fun initialize(onStatus: (String) -> Unit) {
        executor.execute {
            try {
                val modelFile = File(
                    appContext.filesDir,
                    "models/jarvis.litertlm"
                )

                if (!modelFile.exists() ||
                    modelFile.length() == 0L
                ) {
                    handler.post {
                        onStatus("AI MODEL NOT FOUND")
                    }
                    return@execute
                }

                val newEngine = Engine(
                    EngineConfig(
                        modelPath = modelFile.absolutePath,
                        cacheDir = appContext.cacheDir.absolutePath
                    )
                )

                newEngine.initialize()

                val newConversation =
                    newEngine.createConversation()

                engine = newEngine
                conversation = newConversation
                ready = true

                handler.post {
                    onStatus("JARVIS AI READY")
                }

            } catch (e: Exception) {
                ready = false

                handler.post {
                    onStatus(
                        "AI ERROR: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun ask(
        question: String,
        onAnswer: (String) -> Unit
    ) {
        executor.execute {
            if (!ready || conversation == null) {
                handler.post {
                    onAnswer("जी सर, AI मॉडल अभी तैयार नहीं है।")
                }
                return@execute
            }

            try {
                val hindiPrompt = """
                    You are JARVIS, a helpful Android assistant.
                    Always reply in simple, natural Hindi.
                    Use Devanagari script.
                    Do not reply in English unless the user
                    specifically requests English.
                    Keep answers clear and concise.
                    If you do not know something, say so honestly.

                    User question: $question

                    JARVIS answer in Hindi:
                """.trimIndent()

                val response =
                    conversation!!.sendMessage(hindiPrompt)

                val answer = response.toString()

                handler.post {
                    onAnswer(answer)
                }

            } catch (e: Exception) {
                handler.post {
                    onAnswer(
                        "जी सर, जवाब बनाने में समस्या हुई।"
                    )
                }
            }
        }
    }

    fun close() {
        ready = false

        executor.execute {
            try {
                conversation?.close()
                conversation = null

                engine?.close()
                engine = null
            } catch (_: Exception) {
            }
        }

        executor.shutdown()
    }
}
