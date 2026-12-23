package li.auna.librewellbeing.data.repository

import androidx.room3.withReadTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import li.auna.librewellbeing.data.android.DeviceClock
import li.auna.librewellbeing.data.database.UsageDatabase
import li.auna.librewellbeing.data.database.toDomain
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.GapReason
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.reporting.UsageSlice

class UsageSliceReader(
    private val database: UsageDatabase,
    private val collector: UsageCollector,
    private val clock: DeviceClock,
) {
    private val usage = database.usageDao()

    val changes: Flow<Unit> =
        combine(
                database.invalidationTracker.createFlow(
                    "intervals",
                    "moments",
                    "gaps",
                    "collection",
                ),
                collector.failedAt,
            ) { _, _ ->
            }
            .conflate()

    suspend fun read(range: TimeRange): UsageSlice = database.withReadTransaction {
        val collection = usage.collection()
        val collectedUntil = collection?.collectedUntil ?: clock.read().wall
        val trackedSince = collection?.trackedSince ?: collectedUntil
        val failedAt = collector.failedAt.value
        val observedUntil = maxOf(collectedUntil, failedAt ?: collectedUntil)
        UsageSlice(
            intervals = usage.intervals(range.start, range.end).map { it.toDomain() },
            moments = usage.moments(range.start, range.end).map { it.toDomain() },
            gaps =
                usage.gaps(maxOf(range.start, trackedSince), range.end).map { it.toDomain() } +
                    listOf(
                        CoverageGap(
                            TimeRange(minOf(range.start, trackedSince), trackedSince),
                            GapReason.BEFORE_TRACKING,
                        ),
                        CoverageGap(
                            TimeRange(collectedUntil, observedUntil),
                            GapReason.COLLECTION_INTERRUPTED,
                        ),
                    ),
            observedUntil = observedUntil,
        )
    }
}
