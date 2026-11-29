package app.suuvi.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import app.suuvi.domain.Numbering
import kotlinx.coroutines.flow.Flow

@Dao
interface SuuviDao {
    @Insert suspend fun insertCollection(c: SouvenirCollection)
    @Insert suspend fun insertSouvenir(s: Souvenir)
    @Insert suspend fun insertAsset(a: Asset)
    @Insert suspend fun insertSavedPiece(p: SavedPiece)
    @Insert suspend fun insertSavedFolder(f: SavedFolder)

    @Query("UPDATE saved_folders SET name = :name, place = :place, baseEpochDay = :baseEpochDay WHERE id = :id")
    suspend fun updateSavedFolder(id: String, name: String, place: String, baseEpochDay: Long)

    @Query("SELECT * FROM saved_folders WHERE id = :id")
    suspend fun savedFolder(id: String): SavedFolder?

    @Query("SELECT * FROM saved_folders")
    fun savedFolders(): Flow<List<SavedFolder>>

    @Query("SELECT * FROM saved_pieces WHERE folderId = :folderId ORDER BY number")
    fun savedPieces(folderId: String): Flow<List<SavedPiece>>

    @Query("SELECT * FROM saved_pieces ORDER BY createdAt DESC")
    fun allSavedPieces(): Flow<List<SavedPiece>>

    @Query("SELECT * FROM saved_pieces WHERE id = :id")
    suspend fun savedPiece(id: String): SavedPiece?

    @Query("UPDATE saved_pieces SET title = :title, place = :place, tag = :tag, note = :note WHERE id = :id")
    suspend fun updateSavedPiece(id: String, title: String, place: String, tag: String?, note: String?)

    @Query("UPDATE saved_pieces SET lat = :lat, lon = :lon WHERE id = :id")
    suspend fun updateSavedPieceLocation(id: String, lat: Double?, lon: Double?)

    @Query("UPDATE saved_pieces SET faces = :faces, imagePath = :cover WHERE id = :id")
    suspend fun updateFaces(id: String, faces: String?, cover: String?)

    @Query("DELETE FROM saved_pieces WHERE id = :id")
    suspend fun deleteSavedPiece(id: String)

    @Query("SELECT number FROM saved_pieces WHERE folderId = :folderId")
    suspend fun savedNumbers(folderId: String): List<Int>

    @Query("SELECT * FROM collections WHERE id = :id") suspend fun collection(id: String): SouvenirCollection?
    @Query("SELECT number FROM souvenirs WHERE collectionId = :id") suspend fun numbers(id: String): List<Int>
    @Query("UPDATE collections SET lastIssued = :n WHERE id = :id") suspend fun setLastIssued(id: String, n: Int)
    @Query("SELECT * FROM souvenirs WHERE collectionId = :id ORDER BY number DESC")
    fun souvenirs(id: String): Flow<List<Souvenir>>

    /** Reserva o proximo #n e atualiza o contador na mesma transacao. */
    @Transaction
    suspend fun issueNumber(collectionId: String): Int {
        val last = collection(collectionId)?.lastIssued ?: 0
        val n = Numbering.next(numbers(collectionId), last)
        setLastIssued(collectionId, n)
        return n
    }
}
