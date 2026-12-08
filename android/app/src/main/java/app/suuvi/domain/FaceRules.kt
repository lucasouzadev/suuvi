package app.suuvi.domain

/** Faces da peca: ate 4 imagens (recorte ou foto), relativas a pasta do app; a primeira e a capa. Mesmas regras no iOS (FaceRules.swift); fixtures/faces.json valida as duas. */
object FaceRules {
    const val MAX = 4
    private const val SEP = "|"

    fun encode(faces: List<String>): String? = faces.joinToString(SEP).ifEmpty { null }

    fun decode(text: String?): List<String> = text?.split(SEP)?.filter { it.isNotEmpty() } ?: emptyList()

    /** Por foto: o recorte se houver, senao a propria foto. */
    fun fromCapture(cutouts: List<String?>, photos: List<String>, max: Int = MAX): List<String> =
        photos.indices.map { cutouts.getOrNull(it) ?: photos[it] }.take(max)

    fun cover(faces: List<String>): String? = faces.firstOrNull()

    /** max: faces que o tipo de objeto aceita (KindRules.maxFaces); padrao 4. */
    fun add(faces: List<String>, path: String, max: Int = MAX): List<String> =
        if (path.isEmpty() || faces.size >= max || path in faces) faces else faces + path

    fun remove(faces: List<String>, index: Int): List<String> =
        if (index !in faces.indices) faces else faces.filterIndexed { i, _ -> i != index }

    fun move(faces: List<String>, from: Int, to: Int): List<String> {
        if (from !in faces.indices || to !in faces.indices) return faces
        val l = faces.toMutableList()
        l.add(to, l.removeAt(from))
        return l
    }

    fun replace(faces: List<String>, index: Int, path: String): List<String> =
        if (index !in faces.indices || path.isEmpty()) faces else faces.mapIndexed { i, f -> if (i == index) path else f }

    /** Acoes do menu de uma face, em ordem: left, replace, remove, right (fixtures/faces.json "actions"). */
    fun actions(index: Int, count: Int): List<String> {
        if (index < 0 || index >= count) return emptyList()
        return buildList {
            if (index > 0) add("left")
            add("replace")
            if (count > 1) add("remove")
            if (index < count - 1) add("right")
        }
    }
}
