package gg.weao.companion.data

enum class PriceFilter { ALL, FREE, PAID }

enum class StatusFilter { ALL, UPDATED, OUTDATED }

enum class SortMode { RECOMMENDED, NAME, RECENT, SUNC, PRICE }

data class ExploitFilters(
    val query: String = "",
    val platforms: Set<String> = emptySet(),
    val kinds: Set<ExploitKind> = emptySet(),
    val price: PriceFilter = PriceFilter.ALL,
    val status: StatusFilter = StatusFilter.ALL,
    val undetectedOnly: Boolean = false,
    val favoritesOnly: Boolean = false,
    val keysOnly: Boolean = false,
    val sort: SortMode = SortMode.RECOMMENDED
) {
    val activeCount: Int
        get() = platforms.size +
            kinds.size +
            (if (price != PriceFilter.ALL) 1 else 0) +
            (if (status != StatusFilter.ALL) 1 else 0) +
            (if (undetectedOnly) 1 else 0) +
            (if (favoritesOnly) 1 else 0) +
            (if (keysOnly) 1 else 0) +
            (if (sort != SortMode.RECOMMENDED) 1 else 0)

    val isDefault: Boolean
        get() = query.isBlank() &&
            platforms.isEmpty() &&
            kinds.isEmpty() &&
            price == PriceFilter.ALL &&
            status == StatusFilter.ALL &&
            !undetectedOnly &&
            !favoritesOnly &&
            !keysOnly &&
            sort == SortMode.RECOMMENDED

    val quickFiltersEmpty: Boolean
        get() = platforms.isEmpty() &&
            kinds.isEmpty() &&
            price == PriceFilter.ALL &&
            status == StatusFilter.ALL &&
            !undetectedOnly &&
            !favoritesOnly &&
            !keysOnly
}

fun filterExploits(
    source: List<Exploit>,
    filters: ExploitFilters,
    favorites: Set<String> = emptySet()
): List<Exploit> {
    val query = filters.query.trim()
    return source.filter { exploit ->
        val matchesQuery = query.isEmpty() ||
            exploit.title.contains(query, ignoreCase = true) ||
            exploit.owner?.contains(query, ignoreCase = true) == true
        val matchesPlatform = filters.platforms.isEmpty() ||
            filters.platforms.any { it.equals(exploit.platform, ignoreCase = true) }
        val matchesKind = filters.kinds.isEmpty() || exploit.kind in filters.kinds
        val matchesPrice = when (filters.price) {
            PriceFilter.ALL -> true
            PriceFilter.FREE -> exploit.free
            PriceFilter.PAID -> !exploit.free
        }
        val matchesStatus = when (filters.status) {
            StatusFilter.ALL -> true
            StatusFilter.UPDATED -> exploit.updateStatus
            StatusFilter.OUTDATED -> !exploit.updateStatus
        }
        val matchesDetection = !filters.undetectedOnly || !exploit.detected
        val matchesFavorites = !filters.favoritesOnly || exploit.id in favorites
        val matchesKeys = !filters.keysOnly || exploit.keysystem
        matchesQuery && matchesPlatform && matchesKind && matchesPrice &&
            matchesStatus && matchesDetection && matchesFavorites && matchesKeys
    }
}

data class ExploitGroup(val section: ExploitSection, val items: List<Exploit>)

fun groupExploits(source: List<Exploit>, sort: SortMode): List<ExploitGroup> {
    return ExploitSection.entries
        .sortedBy { it.order }
        .mapNotNull { section ->
            val items = source.filter { it.section == section }
            if (items.isEmpty()) return@mapNotNull null
            val sorted = when (sort) {
                SortMode.RECOMMENDED -> items.sortedWith(
                    compareByDescending<Exploit> { recommendationScore(it) }
                        .thenBy { it.index }
                        .thenBy { it.title.lowercase() }
                )
                SortMode.NAME -> items.sortedBy { it.title.lowercase() }
                SortMode.RECENT -> items.sortedWith(
                    compareByDescending<Exploit> { it.updatedAt ?: Long.MIN_VALUE }
                        .thenBy { it.title.lowercase() }
                )
                SortMode.SUNC -> items.sortedWith(
                    compareByDescending<Exploit> { it.suncPercentage ?: -1 }
                        .thenBy { it.title.lowercase() }
                )
                SortMode.PRICE -> items.sortedWith(
                    compareBy<Exploit> { pricePerDayValue(it) }
                        .thenByDescending { recommendationScore(it) }
                        .thenBy { it.title.lowercase() }
                )
            }
            ExploitGroup(section, sorted)
        }
}
