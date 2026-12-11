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
    private val mainHandler = Handler(Looper.getMainLooper())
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

                if (!modelFile.exists()) {
                    mainHandler.post {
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

                mainHandler.post {
                    onStatus("JARVIS AI BRAIN READY")
                }

            } catch (e: Exception) {
                ready = false

                mainHandler.post {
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
                mainHandler.post {
                    onAnswer("जी सर, AI मॉडल अभी तैयार नहीं है।")
                }
                return@execute
            }

            try {
                val response =
                    conversation!!.sendMessage(question)

                mainHandler.post {
                    onAnswer(response.toString())
                }

            } catch (e: Exception) {
                mainHandler.post {
                    onAnswer("जी सर, जवाब बनाने में समस्या हुई।")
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
