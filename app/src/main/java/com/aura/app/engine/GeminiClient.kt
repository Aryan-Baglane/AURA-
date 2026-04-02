package com.aura.app.engine

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeminiInsightResult(
    val text: String? = null,
    val error: String? = null
) {
    val isSuccess: Boolean
        get() = !text.isNullOrBlank()
}

class GeminiClient(
    private val apiKey: String,
    private val model: String = "gemini-2.5-flash"
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean = apiKey.isNotBlank()

    fun buildReflectionPrompt(
        metrics: BehaviorMetrics,
        recentPatterns: List<String>,
        onDeviceNarrative: String
    ): String {
        val patterns = if (recentPatterns.isEmpty()) {
            "No dominant app names available."
        } else {
            recentPatterns.joinToString()
        }

        return """
You are Aura, a calm and privacy-aware digital wellbeing guide.

Safety rules:
- Use only the supplied aggregate behavior data.
- Do not diagnose, pathologize, or imply a medical condition.
- Do not mention therapy, treatment, or addiction as a diagnosis.
- Keep the tone supportive, observant, and practical.

Write one short reflection paragraph for a mobile dashboard.
Requirements:
- 65 to 95 words.
- No headings.
- No markdown.
- No bullet points.
- Mention one positive signal, one caution, and one concrete next step.

Aggregate metrics:
- Focus score: ${metrics.focusScore}/100
- Distraction score: ${metrics.addictionScore}/100
- Usage minutes: ${metrics.totalUsageMinutes}
- App switches: ${metrics.appSwitches}
- Notifications: ${metrics.notifications}
- Doomscroll minutes: ${metrics.doomscrollMinutes}
- Late-night minutes: ${metrics.lateNightMinutes}
- Habit loops: ${metrics.habitLoopCount}
- Micro interruptions: ${metrics.microInterruptionCount}

Recent app themes:
$patterns

On-device summary:
$onDeviceNarrative
""".trimIndent()
    }

    fun buildOverviewPrompt(
        weekLabel: String,
        focusTrend: List<Int>,
        activePeakWindowText: String,
        socialFrictionScore: Int,
        sleepSummary: String,
        moodSummary: String,
        onDeviceNarrative: String,
        recentPatterns: List<String>
    ): String {
        val trendText = if (focusTrend.isEmpty()) "No focus trend available." else focusTrend.joinToString()
        val patterns = if (recentPatterns.isEmpty()) "No dominant app themes available." else recentPatterns.joinToString()

        return """
You are Aura, a high-context digital wellbeing strategist.

Safety rules:
- Use only the supplied aggregate and already-redacted summaries.
- Do not diagnose or use medical framing.
- Keep the tone intelligent, calm, and practical.

Write one mobile-ready overview paragraph.
Requirements:
- 70 to 110 words
- no markdown
- no headings
- synthesize the week, not just today's metrics
- mention one key pattern, one risk, and one tactical suggestion

Week label: $weekLabel
Focus trend by day: $trendText
Peak focus window: $activePeakWindowText
Social friction score: $socialFrictionScore
Recent pattern themes: $patterns

On-device overview:
$onDeviceNarrative

On-device sleep summary:
$sleepSummary

On-device mood summary:
$moodSummary
""".trimIndent()
    }

    fun generateReflection(prompt: String): GeminiInsightResult {
        return generateText(prompt)
    }

    fun generateText(
        prompt: String,
        maxOutputTokens: Int = 220,
        temperature: Double = 0.7,
        topP: Double = 0.9
    ): GeminiInsightResult {
        if (!isConfigured()) {
            return GeminiInsightResult(error = "Gemini API key is not configured.")
        }

        val bodyJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put(
                            "parts",
                            JSONArray().put(
                                JSONObject().apply { put("text", prompt) }
                            )
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    put("topP", topP)
                    put("maxOutputTokens", maxOutputTokens)
                }
            )
        }

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        return client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                GeminiInsightResult(
                    error = "Gemini request failed (${response.code}): ${extractErrorMessage(body).ifBlank { response.message }}"
                )
            } else {
                val text = extractText(body)
                if (text.isBlank()) {
                    GeminiInsightResult(error = "Gemini returned an empty response.")
                } else {
                    GeminiInsightResult(text = text)
                }
            }
        }
    }

    private fun extractText(body: String): String {
        return try {
            val root = JSONObject(body)
            root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.let { parts ->
                    buildString {
                        for (index in 0 until parts.length()) {
                            val part = parts.optJSONObject(index) ?: continue
                            val text = part.optString("text").trim()
                            if (text.isNotBlank()) {
                                if (isNotBlank()) {
                                    append('\n')
                                }
                                append(text)
                            }
                        }
                    }
                }
                .orEmpty()
        } catch (_: Exception) {
            body
        }
    }

    private fun extractErrorMessage(body: String): String {
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Exception) {
            body
        }
    }
}
