package com.aura.app.runanywhere

import com.aura.app.engine.BehaviorMetrics

object AiAdvisor {

    suspend fun getAdvice(
        type: String,
        metrics: BehaviorMetrics,
        involvedApps: List<String> = emptyList(),
        localNarrative: String = "",
        onStatus: ((String) -> Unit)? = null
    ): String {
        val prompt = ContextBuilder.buildContext(
            type = type,
            metrics = metrics,
            involvedApps = involvedApps,
            localNarrative = localNarrative
        )
        return RunAnywhereManager.generate(prompt, onStatus)
    }
}
