package li.auna.librewellbeing.data.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    version = 1,
    entities =
        [
            EventEntity::class,
            RuleChangeEntity::class,
            DeletionEntity::class,
            IntervalEntity::class,
            MomentEntity::class,
            GapEntity::class,
            CheckpointEntity::class,
            CollectionEntity::class,
            RecapEntity::class,
        ],
)
@ColumnTypeConverters(TrackerStateConverter::class)
abstract class UsageDatabase : RoomDatabase() {
    abstract fun evidenceDao(): EvidenceDao

    abstract fun usageDao(): UsageDao

    abstract fun recapDao(): RecapDao
}
