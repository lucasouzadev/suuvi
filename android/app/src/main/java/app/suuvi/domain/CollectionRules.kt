package app.suuvi.domain

data class PieceItem(val id: String, val title: String, val emoji: String, val imagePath: String? = null,
    /** true = peca salva pelo usuario (pode editar/apagar); false = exemplo. */
    val saved: Boolean = false,
    /** Faces da peca (FaceRules.decode); vazio = so imagePath. */
    val faces: List<String> = emptyList(),
    /** Tipo de objeto (KindRules); null = peca antiga ou exemplo. */
    val kind: String? = null,
)

data class CollectionDetail(val folder: FolderItem, val status: SouvenirStatus, val pieces: List<PieceItem>)

/** Regras da tela Colecao. Mesmas regras no iOS (CollectionRules.swift); fixtures/collection.json valida as duas. */
object CollectionRules {
    const val CAPACITY = 4
    val tilts = listOf(-2.5f, 2.0f, 1.5f, -2.0f)

    /** Posicoes da grade (2 colunas): no minimo 4; cresce com as pecas e fecha a ultima linha com uma vaga. true = peca, false = vaga. */
    fun slots(count: Int): List<Boolean> = List(maxOf(CAPACITY, count + count % 2)) { it < count }

    fun tilt(index: Int): Float = tilts[index % tilts.size]
}

fun SampleData.collectionDetail(id: String): CollectionDetail? {
    val folder = folders.firstOrNull { it.id == id } ?: return null
    return CollectionDetail(folder, SouvenirStatus.DRAFT, emptyList())
}
