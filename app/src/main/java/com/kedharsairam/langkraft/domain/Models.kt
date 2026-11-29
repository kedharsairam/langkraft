package com.kedharsairam.langkraft.domain

import kotlinx.serialization.Serializable

@Serializable
data class Phrase(
    val id: String,
    val lang: String,
    val theme: Int,
    val english: String,
    val romanization: String,
    val youSay: String,
    val soundTip: String,
    val note: String,
    val source: String = "curated",
    val checked: String = "2026-11-06",
    val anchor: String = ""
)

@Serializable
data class LanguageInfo(
    val code: String,
    val name: String,
    val status: String, // committed | bench
    val kitTotal: Int = 40
)

@Serializable
data class SoundCheck(
    val lang: String,
    val newSounds: String,
    val rhythm: String,
    val registerFirst: String,
    val trap: String
)

@Serializable
data class NumberEntry(
    val value: String,
    val word: String,
    val youSay: String,
    val note: String = "",
    val source: String = "curated",
    val checked: String = "2026-11-06"
)

@Serializable
data class EmergencyLine(
    val english: String,
    val romanization: String,
    val youSay: String,
    val soundTip: String = "",
    val note: String = "",
)

@Serializable
data class EmergencyCard(
    val prompts: List<String> = emptyList(),
    val languages: Map<String, List<EmergencyLine>> = emptyMap(),
)

// Pure domain helpers — no Android imports, fully unit-testable.
fun nextIndex(current: Int, total: Int): Int = if (total <= 0) 0 else (current + 1) % total
fun prevIndex(current: Int, total: Int): Int = if (total <= 0) 0 else (current - 1 + total) % total

fun progressLabel(done: Int, total: Int): String = "$done/$total"

