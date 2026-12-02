package com.kedharsairam.langkraft.domain

/** Group items into rows for a compact grid. Pure so the layout rule is testable. */
fun <T> chunkRows(items: List<T>, columns: Int): List<List<T>> =
    items.chunked(columns.coerceAtLeast(1))
