package com.aura.app.runanywhere

import android.content.Context
import com.runanywhere.sdk.core.types.InferenceFramework
import com.runanywhere.sdk.foundation.bridge.extensions.CppBridgeModelPaths
import com.runanywhere.sdk.llm.llamacpp.LlamaCPP
import com.runanywhere.sdk.public.RunAnywhere
import com.runanywhere.sdk.public.SDKEnvironment
import com.runanywhere.sdk.public.extensions.LLM.LLMGenerationOptions
import com.runanywhere.sdk.public.extensions.Models.ModelCategory
import com.runanywhere.sdk.public.extensions.downloadModel
import com.runanywhere.sdk.public.extensions.generate
import com.runanywhere.sdk.public.extensions.loadLLMModel
import com.runanywhere.sdk.public.extensions.registerModel
import com.runanywhere.sdk.storage.AndroidPlatformContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object RunAnywhereManager {
    private const val MODEL_ID = "smollm2-360m-private"
    private const val MODEL_NAME = "SmolLM2 360M Q8_0"
    private const val MODEL_URL =
        "https://huggingface.co/prithivMLmods/SmolLM2-360M-GGUF/resolve/main/SmolLM2-360M.Q8_0.gguf"
    private const val DEFAULT_SYSTEM_PROMPT =
        "You are Aura, a calm private wellbeing analyst. Respond concisely, warmly, and only from the prompt context."

    private val prepareMutex = Mutex()

    @Volatile
    private var initialized = false

    @Volatile
    private var modelRegistered = false

    @Volatile
    private var modelLoaded = false

    fun init(context: Context) {
        if (initialized) {
            return
        }

        synchronized(this) {
            if (initialized) {
                return
            }

            val appContext = context.applicationContext
            AndroidPlatformContext.initialize(appContext)
            RunAnywhere.initialize(environment = SDKEnvironment.PRODUCTION)

            val modelDirectory = appContext.filesDir.resolve("runanywhere").also { it.mkdirs() }
            CppBridgeModelPaths.setBaseDirectory(modelDirectory.absolutePath)

            try {
                LlamaCPP.register(priority = 100)
            } catch (_: Exception) {
                // Some devices may already have the backend registered; ignore duplicate init noise.
            }

            registerModelIfNeeded()
            initialized = true
        }
    }

    suspend fun generate(
        prompt: String,
        onStatus: ((String) -> Unit)? = null
    ): String = withContext(Dispatchers.IO) {
        ensureModelReady(onStatus)
        val result = with(RunAnywhere) {
            generate(
                prompt = prompt,
                options = LLMGenerationOptions(
                    maxTokens = 280,
                    temperature = 0.65f,
                    topP = 0.92f,
                    systemPrompt = DEFAULT_SYSTEM_PROMPT
                )
            )
        }
        result.text.ifBlank {
            throw IllegalStateException("RunAnywhere returned an empty response.")
        }
    }

    private suspend fun ensureModelReady(onStatus: ((String) -> Unit)? = null) {
        prepareMutex.withLock {
            if (modelLoaded) {
                return
            }

            registerModelIfNeeded()
            RunAnywhere.completeServicesInitialization()

            onStatus?.invoke("Loading private on-device model...")
            val loaded = runCatching {
                with(RunAnywhere) { loadLLMModel(MODEL_ID) }
            }.isSuccess

            if (loaded) {
                modelLoaded = true
                onStatus?.invoke("RunAnywhere private model ready.")
                return
            }

            onStatus?.invoke("Downloading RunAnywhere private model...")
            with(RunAnywhere) { downloadModel(MODEL_ID) }.collect { progress ->
                val percent = (progress.progress * 100).toInt().coerceIn(0, 100)
                onStatus?.invoke("Downloading RunAnywhere private model... $percent%")
            }

            onStatus?.invoke("Loading private on-device model...")
            with(RunAnywhere) { loadLLMModel(MODEL_ID) }
            modelLoaded = true
            onStatus?.invoke("RunAnywhere private model ready.")
        }
    }

    private fun registerModelIfNeeded() {
        if (modelRegistered) {
            return
        }

        runCatching {
            RunAnywhere.registerModel(
                id = MODEL_ID,
                name = MODEL_NAME,
                url = MODEL_URL,
                framework = InferenceFramework.LLAMA_CPP,
                modality = ModelCategory.LANGUAGE,
                memoryRequirement = 450_000_000L
            )
        }

        modelRegistered = true
    }
}
