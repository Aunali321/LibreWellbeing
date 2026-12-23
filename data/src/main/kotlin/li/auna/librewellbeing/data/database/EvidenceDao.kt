package li.auna.librewellbeing.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {
    @Upsert suspend fun saveEvents(events: List<EventEntity>)

    @Query(
        """
        SELECT * FROM events WHERE at >= :from AND at < :until
        ORDER BY at, sourceOrder, kind, packageName, activity, ordinal
        """
    )
    suspend fun events(from: Long, until: Long): List<EventEntity>

    @Query("SELECT MIN(at) FROM events") suspend fun firstEventAt(): Long?

    @Query("DELETE FROM events WHERE at >= :from") suspend fun deleteEventsFrom(from: Long)

    @Query("DELETE FROM events") suspend fun deleteEvents()

    @Query(
        """
        INSERT OR IGNORE INTO events (at, kind, packageName, activity, ordinal, sourceOrder)
        SELECT at, kind, '', '', 0, sourceOrder FROM events
        WHERE at >= :from AND kind = 'RESUMED' AND packageName IN (:packageNames)
        """
    )
    suspend fun copyResumesAnonymously(from: Long, packageNames: List<String>)

    @Query("DELETE FROM events WHERE at >= :from AND packageName IN (:packageNames)")
    suspend fun deleteAppEvents(from: Long, packageNames: List<String>)

    @Insert suspend fun insertRuleChange(change: RuleChangeEntity)

    @Query("SELECT * FROM rule_changes ORDER BY at, id")
    suspend fun ruleChanges(): List<RuleChangeEntity>

    @Query("SELECT * FROM rule_changes ORDER BY at, id")
    fun observeRuleChanges(): Flow<List<RuleChangeEntity>>

    @Query("UPDATE rule_changes SET at = :latest WHERE at > :latest")
    suspend fun clampRuleChanges(latest: Long)

    @Upsert suspend fun saveDeletion(deletion: DeletionEntity)

    @Query("SELECT * FROM deletions") suspend fun deletions(): List<DeletionEntity>

    @Query("UPDATE deletions SET before = :latest WHERE before > :latest")
    suspend fun clampDeletions(latest: Long)
}
