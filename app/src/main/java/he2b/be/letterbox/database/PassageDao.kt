package he2b.be.letterbox.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PassageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPassage(passage: PassageEntity)

    @Delete
    suspend fun deletePassage(passage: PassageEntity)

    @Query("SELECT * FROM passages WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun getPassagesForBook(bookId: String): Flow<List<PassageEntity>>

    @Query("SELECT * FROM passages ORDER BY createdAt DESC")
    fun getAllPassages(): Flow<List<PassageEntity>>
}
