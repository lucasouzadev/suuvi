package app.suuvi.domain

data class FolderItem(
    val id: String,
    val name: String,
    val emoji: String,
    val place: String,
    val number: Int,
    val lastUsedEpochDay: Long,
    /** Imagem da peca mais recente da pasta (relativa a filesDir/suuvi); null = so emoji. */
    val thumbPath: String? = null,
)

/** Regras da tela Pastas. Mesmas regras no iOS (FolderRules.swift); fixtures/folders.json valida as duas. */
object FolderRules {
    /** Mais usada recentemente primeiro; empate por nome (minusculo, alfabetico). */
    fun ordered(items: List<FolderItem>): List<FolderItem> =
        items.sortedWith(
            compareByDescending<FolderItem> { it.lastUsedEpochDay }
                .thenBy { it.name.lowercase() },
        )

    /** Dia de ultimo uso efetivo: o maior entre o dia base da pasta e o dia da peca salva mais recente. */
    fun lastUsed(base: Long, pieceDays: List<Long>): Long = maxOf(base, pieceDays.maxOrNull() ?: base)

    /** Miniatura da pasta: imagem da peca mais recente (createdAt maior) que tenha imagem; null se nenhuma. */
    fun thumbnail(pieces: List<Pair<Long, String?>>): String? =
        pieces.filter { !it.second.isNullOrEmpty() }.maxByOrNull { it.first }?.second
}

/** Pastas de exemplo sobrepostas pelo que o usuario salvou (nome, lugar, dia base); ultimo uso = maior entre o dia base e as pecas. */
fun SampleData.foldersUsedBy(saved: List<app.suuvi.data.SavedPiece>, stored: List<app.suuvi.data.SavedFolder> = emptyList()): List<FolderItem> =
    folders.map { f ->
        val s = stored.firstOrNull { it.id == f.id }
        val mine = saved.filter { it.folderId == f.id }
        val days = mine.map { ShelfRules.epochDay(it.createdAt) }
        f.copy(
            thumbPath = FolderRules.thumbnail(mine.map { it.createdAt to it.imagePath }),
            name = s?.name ?: f.name,
            place = s?.place ?: f.place,
            lastUsedEpochDay = FolderRules.lastUsed(s?.baseEpochDay ?: f.lastUsedEpochDay, days),
        )
    }

/** Linhas da Shelf a partir das pastas (mesmo id usado para abrir a colecao). */
fun SampleData.shelfItems(items: List<FolderItem>): List<ShelfItem> =
    items.map { ShelfItem(it.id, it.name, it.emoji, it.place, PieceTier.COIN, it.number, SouvenirStatus.DRAFT) }

/** Id da pasta pelo nome (a Shelf de exemplo resume as mesmas colecoes). */
fun SampleData.folderId(name: String): String? = folders.firstOrNull { it.name == name }?.id

val SampleData.folders: List<FolderItem>
    get() = listOf(FolderItem("f1", "Minha coleção", "🪙", "", 0, 0))
