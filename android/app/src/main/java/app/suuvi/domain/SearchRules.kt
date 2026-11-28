package app.suuvi.domain

data class SearchItem(
    val id: String,
    val name: String,
    val emoji: String,
    val place: String,
    val number: Int,
    val tags: List<String>,
)

/** Regras da Busca. Mesmas regras no iOS (SearchRules.swift); fixtures/search.json valida as duas. */
object SearchRules {
    /** Consulta (nome, lugar ou tag) E todas as tags selecionadas. Ordem original preservada. */
    fun filter(items: List<SearchItem>, query: String, selected: Set<String>): List<SearchItem> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val matchesQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.place.lowercase().contains(q) ||
                item.tags.any { it.lowercase().contains(q) }
            matchesQuery && selected.all { it in item.tags }
        }
    }

    /** Tags unicas em ordem alfabetica (minusculo). */
    fun allTags(items: List<SearchItem>): List<String> =
        items.flatMap { it.tags }.distinct().sortedBy { it.lowercase() }

    const val CHIP_ROW_CAPACITY = 30
    const val CHIP_ROW_MAX = 3

    /** Empacota rotulos em linhas: custo = tamanho + 4, capacidade 30, no maximo 3 por linha. */
    fun chipRows(labels: List<String>): List<List<String>> {
        val rows = mutableListOf<MutableList<String>>()
        var used = 0
        for (label in labels) {
            val cost = label.length + 4
            val last = rows.lastOrNull()
            if (last != null && last.size < CHIP_ROW_MAX && used + cost <= CHIP_ROW_CAPACITY) {
                last.add(label)
                used += cost
            } else {
                rows.add(mutableListOf(label))
                used = cost
            }
        }
        return rows
    }
}

val SampleData.searchItems: List<SearchItem>
    get() = emptyList()
