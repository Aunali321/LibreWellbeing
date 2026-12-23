package li.auna.librewellbeing.domain.tracking

import li.auna.librewellbeing.domain.model.TrackingRules

enum class RuleChange {
    TRACKING_PAUSED,
    TRACKING_RESUMED,
    APP_EXCLUDED,
    APP_INCLUDED,
    CALL_PAUSE_ENABLED,
    CALL_PAUSE_DISABLED,
    CALL_STARTED,
    CALL_ENDED,
}

data class RuleEntry(val at: Long, val change: RuleChange, val packageName: String = "")

data class RulePhase(
    val from: Long = Long.MIN_VALUE,
    val rules: TrackingRules = TrackingRules(),
    val inCall: Boolean = false,
) {
    val tracking: Boolean
        get() = rules.enabled && !(rules.pauseDuringCalls && inCall)

    fun records(packageName: String) = tracking && packageName !in rules.excludedPackages

    fun next(entry: RuleEntry): RulePhase {
        val next = copy(from = entry.at)
        return when (entry.change) {
            RuleChange.TRACKING_PAUSED -> next.copy(rules = rules.copy(enabled = false))
            RuleChange.TRACKING_RESUMED -> next.copy(rules = rules.copy(enabled = true))
            RuleChange.APP_EXCLUDED ->
                next.copy(
                    rules =
                        rules.copy(excludedPackages = rules.excludedPackages + entry.packageName)
                )
            RuleChange.APP_INCLUDED ->
                next.copy(
                    rules =
                        rules.copy(excludedPackages = rules.excludedPackages - entry.packageName)
                )
            RuleChange.CALL_PAUSE_ENABLED -> next.copy(rules = rules.copy(pauseDuringCalls = true))
            // Calls are observed only while they matter, so a call left open here never ends.
            RuleChange.CALL_PAUSE_DISABLED ->
                next.copy(rules = rules.copy(pauseDuringCalls = false), inCall = false)
            RuleChange.CALL_STARTED -> next.copy(inCall = true)
            RuleChange.CALL_ENDED -> next.copy(inCall = false)
        }
    }
}

class RuleJournal(entries: List<RuleEntry>) {
    private val phases = entries.runningFold(RulePhase(), RulePhase::next)

    val current: RulePhase
        get() = phases.last()

    val events: List<TrackingEvent> =
        phases.zipWithNext().flatMap { (before, after) ->
            buildList {
                if (before.tracking && !after.tracking)
                    add(TrackingEvent(after.from, EventKind.TRACKING_PAUSED))
                if (!before.tracking && after.tracking)
                    add(TrackingEvent(after.from, EventKind.TRACKING_RESUMED))
                (after.rules.excludedPackages - before.rules.excludedPackages).forEach {
                    add(TrackingEvent(after.from, EventKind.APP_EXCLUDED, it))
                }
            }
        }

    fun isChangedBy(entry: RuleEntry) = current.next(entry).copy(from = current.from) != current

    fun phaseAt(at: Long): RulePhase = phases.last { it.from <= at }
}
