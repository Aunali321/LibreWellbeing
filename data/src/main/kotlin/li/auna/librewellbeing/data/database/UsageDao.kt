package li.auna.librewellbeing.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDao {
    @Upsert suspend fun saveIntervals(intervals: List<IntervalEntity>)

    @Upsert suspend fun saveMoments(moments: List<MomentEntity>)

    @Upsert suspend fun saveGaps(gaps: List<GapEntity>)

    @Upsert suspend fun saveCheckpoint(checkpoint: CheckpointEntity)

    @Upsert suspend fun saveCollection(collection: CollectionEntity)

    @Query("SELECT * FROM intervals WHERE `end` > :from AND start < :until ORDER BY start")
    suspend fun intervals(from: Long, until: Long): List<IntervalEntity>

    @Query("SELECT * FROM moments WHERE at >= :from AND at < :until ORDER BY at")
    suspend fun moments(from: Long, until: Long): List<MomentEntity>

    @Query("SELECT * FROM gaps WHERE `end` > :from AND start < :until ORDER BY start")
    suspend fun gaps(from: Long, until: Long): List<GapEntity>

    @Query("SELECT * FROM checkpoints ORDER BY at DESC LIMIT 1")
    suspend fun latestCheckpoint(): CheckpointEntity?

    @Query("SELECT * FROM collection") suspend fun collection(): CollectionEntity?

    @Query("SELECT collectedUntil FROM collection") fun observeCollectedUntil(): Flow<Long?>

    @Query("DELETE FROM intervals WHERE start >= :from") suspend fun deleteIntervalsFrom(from: Long)

    @Query("DELETE FROM moments WHERE at >= :from") suspend fun deleteMomentsFrom(from: Long)

    @Query("DELETE FROM gaps WHERE start >= :from") suspend fun deleteGapsFrom(from: Long)

    @Query("DELETE FROM checkpoints WHERE at > :after")
    suspend fun deleteCheckpointsAfter(after: Long)

    @Query(
        """
        DELETE FROM checkpoints
        WHERE at < :oldest OR
            at < (SELECT MAX(at) FROM checkpoints) AND
            at NOT IN (SELECT MIN(at) FROM checkpoints GROUP BY at / 3600000)
        """
    )
    suspend fun pruneCheckpoints(oldest: Long)
}
