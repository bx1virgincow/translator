import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationDao {
    @Insert
    suspend fun insertTranslation(translation: TranslationEntity)

    @Query("SELECT * FROM translations ORDER BY id DESC")
    fun getAllTranslations(): Flow<List<TranslationEntity>>
}
