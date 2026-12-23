package li.auna.librewellbeing.domain.tracking

import li.auna.librewellbeing.domain.model.CoverageGap
import li.auna.librewellbeing.domain.model.TimeRange

data class UsageInterval(
    val packageName: String,
    val range: TimeRange,
    val sessionStart: Long,
    val ongoing: Boolean,
)

enum class MomentKind {
    SCREEN_ACTIVATION,
    UNLOCK,
}

data class DeviceMoment(val at: Long, val kind: MomentKind)

data class TrackedUsage(
    val state: TrackerState,
    val intervals: List<UsageInterval>,
    val moments: List<DeviceMoment>,
    val gaps: List<CoverageGap>,
)
