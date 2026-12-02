package com.kedharsairam.langkraft.navigation

import kotlinx.serialization.Serializable

/** Type-safe destinations — no string route literals in the app. */
@Serializable data object Home
@Serializable data object Search
@Serializable data object Hard
@Serializable data object Options
@Serializable data object Credits
@Serializable data object EmergencyLanguages
@Serializable data class Emergency(val code: String)
@Serializable data object Guide
@Serializable data object Privacy
@Serializable data object NumbersLanguages

@Serializable data class Language(val code: String, val lesson: Int? = null, val phrase: String? = null, val section: String? = null)
@Serializable data class Numbers(val code: String)
@Serializable data class Conversation(val code: String, val situation: String)
