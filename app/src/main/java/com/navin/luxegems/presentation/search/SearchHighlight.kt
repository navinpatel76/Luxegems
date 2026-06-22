package com.navin.luxegems.presentation.search

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

fun buildHighlightedText(text: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)
    val lowerText = text.lowercase()
    val lowerQuery = query.trim().lowercase()
    if (lowerQuery.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        var startIndex = 0
        while (true) {
            val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
            if (matchIndex < 0) {
                append(text.substring(startIndex))
                break
            }
            if (matchIndex > startIndex) {
                append(text.substring(startIndex, matchIndex))
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(text.substring(matchIndex, matchIndex + lowerQuery.length))
            }
            startIndex = matchIndex + lowerQuery.length
        }
    }
}

fun suggestSimilarTerms(query: String): List<String> {
    val normalized = query.trim().lowercase()
    if (normalized.isEmpty()) return emptyList()

    val suggestions = linkedSetOf<String>()
    val keywordMap = mapOf(
        "diamond" to listOf("Diamond Ring", "Diamond Necklace", "Diamond Earrings"),
        "gold" to listOf("Gold Necklace Set", "22K Gold Ring", "Gold Bangles"),
        "ring" to listOf("Diamond Ring", "Gold Ring", "Engagement Ring"),
        "necklace" to listOf("Gold Necklace Set", "Pearl Necklace", "Diamond Necklace"),
        "pearl" to listOf("Pearl Earrings", "Pearl Necklace"),
        "bridal" to listOf("Bridal Bangles", "Wedding Collection", "Bridal Necklace Set"),
        "bangle" to listOf("Bridal Bangles", "Gold Bangles"),
        "earring" to listOf("Pearl Earrings", "Diamond Earrings"),
    )

    keywordMap.forEach { (keyword, terms) ->
        if (normalized.contains(keyword)) {
            suggestions.addAll(terms)
        }
    }

    if (suggestions.isEmpty()) {
        suggestions.addAll(
            listOf("Diamond Ring", "Gold Necklace Set", "Bridal Bangles", "Pearl Earrings"),
        )
    }

    return suggestions
        .filterNot { it.equals(query, ignoreCase = true) }
        .take(4)
        .toList()
}

val TRENDING_SEARCHES = listOf(
    "Diamond Ring",
    "Gold Necklace Set",
    "Bridal Bangles",
    "Pearl Earrings",
)
