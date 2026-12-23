package li.auna.librewellbeing.domain.tracking

import kotlinx.serialization.Serializable
import li.auna.librewellbeing.domain.model.GapReason

@Serializable
data class TrackerState(
    val gate: Gate = Gate(),
    val activities: List<ActivityRecord> = emptyList(),
    val open: Map<String, OpenSession> = emptyMap(),
    val ended: Map<String, EndedSession> = emptyMap(),
    val openGaps: Map<GapReason, Long> = emptyMap(),
)

@Serializable
data class Gate(
    val screenOn: Boolean? = null,
    val keyguardShown: Boolean? = null,
    val trackingPaused: Boolean = false,
    val darkSince: Long? = null,
) {
    val awake: Boolean
        get() = screenOn != false && keyguardShown != true

    val open: Boolean
        get() = awake && !trackingPaused
}

/** Android does not expose activity instances, so instances of one class are counted. */
@Serializable
data class ActivityRecord(
    val packageName: String,
    val activity: String,
    val resumed: Int = 0,
    val paused: Int = 0,
    val resumedAt: Long = 0,
    val pausedAt: Long = 0,
)

@Serializable data class OpenSession(val sessionStart: Long, val start: Long)

@Serializable
data class EndedSession(val sessionStart: Long, val endedAt: Long, val endedByPause: Boolean)
