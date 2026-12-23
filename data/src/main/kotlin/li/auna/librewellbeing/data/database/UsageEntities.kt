package li.auna.librewellbeing.data.database

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.GapReason
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.tracking.DeviceMoment
import li.auna.librewellbeing.domain.tracking.MomentKind
import li.auna.librewellbeing.domain.tracking.TrackerState
import li.auna.librewellbeing.domain.tracking.UsageInterval

@Entity(tableName = "intervals", primaryKeys = ["start", "packageName"], indices = [Index("end")])
data class IntervalEntity(
    val start: Long,
    val end: Long,
    val packageName: String,
    val sessionStart: Long,
    val ongoing: Boolean,
)

@Entity(tableName = "moments", primaryKeys = ["at", "kind"])
data class MomentEntity(val at: Long, val kind: MomentKind)

@Entity(tableName = "gaps", primaryKeys = ["start", "reason"])
data class GapEntity(val start: Long, val end: Long, val reason: GapReason)

@Entity(tableName = "checkpoints")
data class CheckpointEntity(@PrimaryKey val at: Long, val state: TrackerState)

@Entity(tableName = "collection")
data class CollectionEntity(
    @PrimaryKey val id: Int = 0,
    val trackedSince: Long,
    val importFloor: Long,
    val collectedUntil: Long,
    val elapsedRealtime: Long,
    val bootCount: Int,
)

fun IntervalEntity.toDomain() =
    UsageInterval(packageName, TimeRange(start, end), sessionStart, ongoing)

fun UsageInterval.toEntity() =
    IntervalEntity(range.start, range.end, packageName, sessionStart, ongoing)

fun MomentEntity.toDomain() = DeviceMoment(at, kind)

fun DeviceMoment.toEntity() = MomentEntity(at, kind)

fun GapEntity.toDomain() = CoverageGap(TimeRange(start, end), reason)

fun CoverageGap.toEntity() = GapEntity(range.start, range.end, reason)
