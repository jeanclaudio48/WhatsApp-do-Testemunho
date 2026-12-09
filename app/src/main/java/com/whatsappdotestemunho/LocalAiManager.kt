package com.whatsappdotestemunho

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File
import java.util.concurrent.Executors

class LocalAiManager(context: Context, private val systemInstruction: String) {
    companion object {
        const val MODEL_URL = "https://huggingface.co/litert-community/LFM2.5-VL-450M/resolve/main/LFM2.5-VL-450M_int4_fixB.litertlm"
        private const val MODEL_FILE_NAME = "LFM2.5-VL-450M_int4_fixB.litertlm"
        fun modelFile(context: Context) = File(context.applicationContext.filesDir, MODEL_FILE_NAME)
        fun isModelInstalled(context: Context): Boolean {
            val file = modelFile(context)
            return file.exists() && file.length() > 300L * 1024L * 1024L
        }
    }

    private val appContext = context.applicationContext
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: Conversation? = null
    @Volatile private var closed = false

    fun generateResponse(prompt: String, callback: (String?) -> Unit) {
        if (closed) {
            mainHandler.post { callback(null) }
            return
        }
        worker.execute {
            var answer: String? = null
            try {
                if (isModelInstalled(appContext)) {
                    if (engine == null || conversation == null) {
                        val newEngine = Engine(
                            EngineConfig(
                                modelPath = modelFile(appContext).absolutePath,
                                backend = Backend.CPU(),
                                cacheDir = appContext.cacheDir.absolutePath,
                                maxNumTokens = 2048
                            )
                        )
                        newEngine.initialize()
                        val newConversation = newEngine.createConversation(
                            ConversationConfig(systemInstruction = Contents.of(systemInstruction))
                        )
                        engine = newEngine
                        conversation = newConversation
                    }
                    answer = conversation?.sendMessage(prompt, maxOutputToken = 160)
                        ?.toString()?.trim()?.takeIf { it.isNotBlank() }
                }
            } catch (_: Throwable) {
                answer = null
            }
            mainHandler.post { if (!closed) callback(answer) }
        }
    }

    fun close() {
        if (closed) return
        closed = true
        worker.execute {
            try { conversation?.close() } catch (_: Throwable) {}
            try { engine?.close() } catch (_: Throwable) {}
            conversation = null
            engine = null
            worker.shutdown()
        }
    }
}
