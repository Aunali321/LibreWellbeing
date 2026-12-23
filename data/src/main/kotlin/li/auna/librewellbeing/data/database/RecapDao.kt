package li.auna.librewellbeing.data.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert

@Entity(tableName = "recaps")
data class RecapEntity(@PrimaryKey val date: String, val deliveredAt: Long)

@Dao
interface RecapDao {
    @Upsert suspend fun save(recap: RecapEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM recaps WHERE date = :date)")
    suspend fun isDelivered(date: String): Boolean
}
