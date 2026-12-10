package com.consolelauncher.data

/**
 * Serialização pura do histórico de aberturas (pacote + epoch millis) usada pelo
 * DataStore. Isolada em um objeto sem dependências do Android para ser testável.
 */
internal object RecentsCodec {

    const val MAX_RECENTS = 20

    private const val ENTRY_SEPARATOR = ";"
    private const val FIELD_SEPARATOR = "|"

    fun encode(entries: List<RecentEntry>): String =
        entries.joinToString(ENTRY_SEPARATOR) { "${it.packageName}$FIELD_SEPARATOR${it.timestamp}" }

    fun decode(raw: String): List<RecentEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ENTRY_SEPARATOR).mapNotNull { chunk ->
            val parts = chunk.split(FIELD_SEPARATOR)
            if (parts.size != 2) return@mapNotNull null
            val packageName = parts[0]
            val timestamp = parts[1].toLongOrNull() ?: return@mapNotNull null
            if (packageName.isBlank()) return@mapNotNull null
            RecentEntry(packageName, timestamp)
        }
    }

    /** Coloca o pacote no topo, remove duplicatas e respeita o limite de itens. */
    fun push(entries: List<RecentEntry>, packageName: String, timestamp: Long): List<RecentEntry> =
        (listOf(RecentEntry(packageName, timestamp)) + entries.filterNot { it.packageName == packageName })
            .take(MAX_RECENTS)
}
