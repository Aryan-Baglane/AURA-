package com.aura.app.ui.model

data class InsightPresentation(
    val headline: String,
    val detail: String
)

fun presentInsightText(
    text: String,
    fallbackHeadline: String
): InsightPresentation {
    val cleaned = text.trim().trim('"')
    if (cleaned.isBlank()) {
        return InsightPresentation(
            headline = fallbackHeadline,
            detail = ""
        )
    }

    val parts = Regex("(?<=[.!?])\\s+").split(cleaned, limit = 2)
    val headline = parts.firstOrNull().orEmpty().ifBlank { fallbackHeadline }
    val detail = parts.getOrNull(1).orEmpty()
    return InsightPresentation(
        headline = headline,
        detail = detail
    )
}
