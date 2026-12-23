package li.auna.librewellbeing.domain.model

import java.time.ZoneId

data class UsageReport(
    val period: ReportPeriod,
    val zone: ZoneId,
    val elapsed: TimeRange,
    val screenTime: Long,
    val opens: Int,
    val unlocks: Int,
    val screenActivations: Int,
    val previousScreenTime: Long?,
    val apps: List<AppUsage>,
    val buckets: List<UsageBucket>,
    val timeline: List<TimelineBlock>,
    val coverage: Coverage,
)

data class AppUsage(
    val app: AppInfo,
    val screenTime: Long,
    val opens: Int,
    val longestSession: Long,
    val previousScreenTime: Long?,
)

data class UsageBucket(val range: TimeRange, val screenTime: Long)

data class TimelineBlock(
    val id: String,
    val range: TimeRange,
    val screenTime: Long,
    val entries: List<TimelineEntry>,
)

data class TimelineEntry(
    val id: String,
    val app: AppInfo,
    val range: TimeRange,
    val ongoing: Boolean,
)

data class Coverage(val fraction: Float, val gaps: List<CoverageGap>) {
    val complete: Boolean
        get() = gaps.isEmpty()
}

data class CoverageGap(val range: TimeRange, val reason: GapReason)

enum class GapReason {
    BEFORE_TRACKING,
    COLLECTION_INTERRUPTED,
    CLOCK_CHANGED,
    TRACKING_PAUSED,
}

data class AppUsageReport(
    val period: ReportPeriod,
    val zone: ZoneId,
    val elapsed: TimeRange,
    val usage: AppUsage,
    val buckets: List<UsageBucket>,
    val sessions: List<TimelineEntry>,
    val coverage: Coverage,
)
