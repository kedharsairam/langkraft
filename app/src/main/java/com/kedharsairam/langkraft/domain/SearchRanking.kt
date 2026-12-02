package com.kedharsairam.langkraft.domain

/** Offline search relevance. Higher is better; 0 means no match. */
fun phraseScore(english: String, romanization: String, youSay: String,
                anchor: String, theme: Int, query: String,
                situationThemes: Set<Int> = emptySet()): Int {
    val q = query.trim().lowercase()
    if (q.isBlank()) return 0
    return when {
        english.equals(q, ignoreCase = true) -> 100
        english.startsWith(q, ignoreCase = true) -> 80
        english.contains(q, ignoreCase = true) -> 60
        romanization.contains(q, ignoreCase = true) -> 45
        youSay.contains(q, ignoreCase = true) -> 35
        anchor.substringAfter(":", "").trim().contains(q, ignoreCase = true) -> 25
        theme in situationThemes -> 20
        else -> 0
    }
}

/** Situation names and subtitles also match, so "Health" finds the whole section. */
fun matchingSituationThemes(query: String): Set<Int> {
    val q = query.trim().lowercase()
    if (q.isBlank()) return emptySet()
    return SITUATIONS.filter { s ->
        s.name.lowercase().contains(q) || s.subtitle.lowercase().contains(q)
    }.flatMap { it.lessonIds }.toSet()
}
