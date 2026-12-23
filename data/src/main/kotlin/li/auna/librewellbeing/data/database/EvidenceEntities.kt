package li.auna.librewellbeing.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import li.auna.librewellbeing.domain.tracking.EventKind
import li.auna.librewellbeing.domain.tracking.RuleChange
import li.auna.librewellbeing.domain.tracking.RuleEntry
import li.auna.librewellbeing.domain.tracking.TrackingEvent

@Entity(
    tableName = "events",
    primaryKeys = ["at", "kind", "packageName", "activity", "ordinal"],
    withoutRowId = true,
)
data class EventEntity(
    val at: Long,
    val kind: EventKind,
    val packageName: String,
    val activity: String,
    val ordinal: Int,
    val sourceOrder: Int,
)

@Entity(tableName = "rule_changes")
data class RuleChangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val at: Long,
    val change: RuleChange,
    val packageName: String,
)

@Entity(tableName = "deletions")
data class DeletionEntity(@PrimaryKey val packageName: String, val before: Long)

fun EventEntity.toDomain() =
    TrackingEvent(at, kind, packageName, activity, order = sourceOrder, ordinal = ordinal)

fun TrackingEvent.toEntity() =
    EventEntity(at, kind, packageName, activity, ordinal = ordinal, sourceOrder = order)

fun RuleChangeEntity.toDomain() = RuleEntry(at, change, packageName)

fun RuleEntry.toEntity() = RuleChangeEntity(at = at, change = change, packageName = packageName)
