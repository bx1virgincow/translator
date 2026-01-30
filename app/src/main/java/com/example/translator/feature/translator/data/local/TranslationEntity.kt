import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val original: String,
    val translated: String,
    val sourceLang: String,
    val targetLang: String
)
