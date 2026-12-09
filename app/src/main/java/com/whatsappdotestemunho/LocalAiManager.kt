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
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.RepetitionPenaltyConfig
import java.io.File
import java.util.concurrent.Executors

class LocalAiManager(context: Context, private val systemInstruction: String) {
    companion object {
        const val MODEL_URL = "https://huggingface.co/litert-community/LFM2.5-VL-450M/resolve/main/LFM2.5-VL-450M_int4_fixB.litertlm"
        private const val MODEL_FILE_NAME = "LFM2.5-VL-450M_int4_fixB.litertlm"
        fun modelFile(context: Context): File =
            LocalAiModelStore.selectedModelFile(context)
                ?: File(context.applicationContext.filesDir, MODEL_FILE_NAME)

        fun isModelInstalled(context: Context): Boolean =
            LocalAiModelStore.isUsableModel(LocalAiModelStore.selectedModelFile(context))
    }

    private val appContext = context.applicationContext
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: Conversation? = null
    @Volatile private var closed = false

    fun generateResponse(prompt: String, callback: (String?, String?) -> Unit) {
        if (closed) {
            mainHandler.post { callback(null, "O mecanismo de IA local foi encerrado.") }
            return
        }
        worker.execute {
            var answer: String? = null
            var errorMessage: String? = null
            try {
                val model = modelFile(appContext)
                if (!model.exists()) {
                    throw IllegalStateException("Modelo não encontrado no armazenamento interno do aplicativo.")
                }
                if (!LocalAiModelStore.isUsableModel(model)) {
                    throw IllegalStateException("Arquivo do modelo incompleto ou inválido (${model.length() / (1024 * 1024)} MB).")
                }

                if (engine == null || conversation == null) {
                    val newEngine = Engine(
                        EngineConfig(
                            modelPath = model.absolutePath,
                            backend = Backend.CPU(),
                            cacheDir = appContext.cacheDir.absolutePath,
                            maxNumTokens = 2048
                        )
                    )
                    newEngine.initialize()
                    val newConversation = newEngine.createConversation(
                        ConversationConfig(
                            systemInstruction = Contents.of(systemInstruction),
                            // Seed diferente por conversa; o padrão do LiteRT-LM é 0.
                            samplerConfig = SamplerConfig(
                                topK = 20,
                                topP = 0.90,
                                temperature = 0.85,
                                seed = (System.nanoTime() xor System.currentTimeMillis()).toInt()
                            )
                        )
                    )
                    engine = newEngine
                    conversation = newConversation
                }

                // O Qwen3 usa thinking por padrão. Desativamos esse modo apenas
                // para esse modelo, mantendo o comportamento do LFM2.5 inalterado.
                val isQwen3 = model.name.contains("qwen3", ignoreCase = true) ||
                    model.name.contains("0.6B_dynamic_wi4b32_afp32_gpu_composites", ignoreCase = true)

                val message = conversation!!.sendMessage(
                    prompt,
                    extraContext = if (isQwen3) mapOf("enable_thinking" to false) else emptyMap(),
                    repetitionPenaltyConfig = RepetitionPenaltyConfig(
                        repetitionPenalty = 1.12f,
                        windowSize = 96
                    )
                )
                answer = message.toString().trim()
                if (answer.isNullOrBlank()) {
                    throw IllegalStateException("O modelo foi executado, mas não retornou texto.")
                }
            } catch (error: Throwable) {
                errorMessage = "${error.javaClass.simpleName}: ${error.message ?: "sem detalhes"}"
                    .take(350)
                try { conversation?.close() } catch (_: Throwable) {}
                try { engine?.close() } catch (_: Throwable) {}
                conversation = null
                engine = null
            }
            mainHandler.post {
                if (!closed) callback(answer, errorMessage)
            }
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
