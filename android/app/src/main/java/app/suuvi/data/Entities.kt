package app.suuvi.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class SouvenirCollection(
    @PrimaryKey val id: String,
    val name: String,
    /** Ultimo #n emitido. So cresce: apagar peca nao devolve o numero. */
    val lastIssued: Int = 0,
    val createdAt: Long,
)

@Entity(
    tableName = "souvenirs",
    foreignKeys = [ForeignKey(
        entity = SouvenirCollection::class,
        parentColumns = ["id"], childColumns = ["collectionId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("collectionId")],
)
data class Souvenir(
    @PrimaryKey val id: String,
    val collectionId: String,
    val number: Int,
    val title: String,
    /** PieceTier.name */
    val tier: String,
    /** SouvenirStatus.name */
    val status: String,
    val createdAt: Long,
)

@Entity(
    tableName = "assets",
    foreignKeys = [ForeignKey(
        entity = Souvenir::class,
        parentColumns = ["id"], childColumns = ["souvenirId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("souvenirId")],
)
data class Asset(
    @PrimaryKey val id: String,
    val souvenirId: String,
    /** "photo", "cutout" ou "model" */
    val kind: String,
    /** Caminho relativo dentro da pasta do app (nunca absoluto). */
    val relativePath: String,
)

/** Peca criada pela Edicao, guardada por colecao (folderId). O #n vem de PieceRules/Numbering. */
@Entity(tableName = "saved_pieces", indices = [Index("folderId")])
data class SavedPiece(
    @PrimaryKey val id: String,
    val folderId: String,
    val number: Int,
    val title: String,
    val place: String,
    val tag: String?,
    val emoji: String,
    /** Imagem da peca (recorte ou foto), relativa a filesDir/suuvi; null = so emoji. */
    val imagePath: String? = null,
    val createdAt: Long,
    /** Nota opcional (ate 140 caracteres); aparece no card "suvenir do dia". */
    val note: String? = null,
    /** Faces (ate 4 imagens, separadas por '|'; a primeira = imagePath). null = so a imagem da capa. Ver FaceRules. */
    val faces: String? = null,
    /** Coordenadas do botao "usar localizacao atual"; null = lugar digitado a mao. */
    val lat: Double? = null,
    val lon: Double? = null,
    /** Formato da peca ("cutout" ou "polaroid", FormatRules); null = cutout (pecas antigas). */
    val format: String? = null,
    /** Tipo de objeto ("object", "coin", "card", "puzzle", "cube", KindRules); null = peca antiga (frente, lados, verso). */
    val kind: String? = null,
)

/** Pasta editavel (nome, @lugar, dia base). Uma pasta por colecao; sem linha = valores de exemplo. */
@Entity(tableName = "saved_folders")
data class SavedFolder(
    @PrimaryKey val id: String,
    val name: String,
    val place: String,
    val baseEpochDay: Long,
)
