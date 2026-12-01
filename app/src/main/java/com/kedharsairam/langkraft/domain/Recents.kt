package com.kedharsairam.langkraft.domain

/**
 * Order the recently used languages for Home.
 *
 * The stored list is already newest-first. An unknown code is dropped, the language the user is
 * continuing is excluded (it has its own row), and the result is capped so the section stays
 * scannable. Pure so it can be tested on the JVM without Android or DataStore.
 */
fun orderRecent(
    stored: List<String>,
    lastCode: String?,
    availableCodes: List<String>,
    limit: Int = 3,
): List<String> {
    val available = availableCodes.toSet()
    return stored.filter { it != lastCode && it in available }.distinct().take(limit)
}
