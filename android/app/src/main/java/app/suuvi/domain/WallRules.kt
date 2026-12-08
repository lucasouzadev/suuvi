package app.suuvi.domain

/** Regras do mural (parede 2,5D de memorias). Mesmas regras no iOS (WallRules.swift); fixtures/wall.json valida as duas. */
object WallRules {
    const val COLUMNS = 2

    /** Coluna da peca de indice [index] na parede. */
    fun col(index: Int): Int = index % COLUMNS

    /** Linha da peca de indice [index] na parede. */
    fun row(index: Int): Int = index / COLUMNS

    /** Numero de linhas para [count] pecas. */
    fun rows(count: Int): Int = (count + COLUMNS - 1) / COLUMNS

    /** Inclinacao da peca: a mesma das pecas da Colecao. */
    fun tilt(index: Int): Float = CollectionRules.tilt(index)
}
