package app.suuvi.domain

/** Linha da lista da Shelf (resumo de uma colecao). */
data class ShelfItem(
    val id: String,
    val name: String,
    val emoji: String,
    val place: String,
    val tier: PieceTier,
    val number: Int,
    val status: SouvenirStatus,
)

data class DailyPick(
    val emoji: String,
    val title: String,
    val note: String,
    val epochDay: Long,
    val place: String,
)

/** Dados de exemplo ate a Shelf ler do banco local. */
/** Unica colecao padrao, vazia: o app nao traz dados de exemplo. */
object SampleData {
    val collection = listOf(
        ShelfItem("f1", "Minha coleção", "🪙", "", PieceTier.COIN, 0, SouvenirStatus.DRAFT),
    )
    val received = emptyList<ShelfItem>()
    val dailyPicks = emptyList<DailyPick>()
}
