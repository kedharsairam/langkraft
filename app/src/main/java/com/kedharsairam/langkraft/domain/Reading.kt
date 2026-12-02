package com.kedharsairam.langkraft.domain

/**
 * Split a `youSay` line into syllable chunks and mark the stressed ones (written in CAPS).
 * Pure so it can be tested without Compose. Hyphens are separators, not part of a chunk.
 */
fun stressChunks(youSay: String): List<Pair<String, Boolean>> =
    youSay.split('-').filter { it.isNotBlank() }.map { chunk ->
        chunk to chunk.any { it.isUpperCase() }
    }

/** Short, honest provenance label for a phrase row. */
fun sourceLabel(source: String): String =
    if (source.startsWith("Wikivoyage:")) "Wikivoyage" else "LangKraft authored"

/** The seven traveller situations shared by Home chips and the language index. */
data class Situation(val name: String, val subtitle: String, val lessonIds: Set<Int>)

val SITUATIONS = listOf(
    Situation("Basics", "Hello, Please, Thank you…", setOf(1, 2, 118)),
    Situation("Numbers & time", "Numbers, Dates, Time…", setOf(8, 9, 10, 11, 12, 82, 84)),
    Situation("Food & drink", "Food, Drinks, At a Restaurant…", setOf(52, 70, 71, 74, 75, 76)),
    Situation("Shopping & money", "Prices, Payment, Bargaining…", setOf(56, 57, 58)),
    Situation("Getting around", "Transport, Directions…", setOf(78, 79, 81)),
    Situation("Health", "Medicine, Help, Symptoms…", setOf(89, 90, 91, 92)),
    Situation("Travel & emergency", "Safety, Emergencies…", setOf(93, 94, 96, 97, 98, 99, 100, 123, 125)),
)
