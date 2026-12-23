package li.auna.librewellbeing.domain.tracking

import li.auna.librewellbeing.domain.model.TimeRange

class SessionLedger(state: TrackerState) {
    private val open = state.open.toMutableMap()
    private val ended = state.ended.toMutableMap()
    private val closed = mutableListOf<UsageInterval>()

    val openSessions: Map<String, OpenSession>
        get() = open.toMap()

    val endedSessions: Map<String, EndedSession>
        get() = ended.toMap()

    fun update(inUse: Set<String>, at: Long, paused: Boolean) {
        (open.keys - inUse).forEach { close(it, at, paused) }
        (inUse - open.keys).forEach { open(it, at) }
    }

    fun interruptAllBut(packageName: String) {
        ended.keys.retainAll { it == packageName }
    }

    fun forgetEnded() = ended.clear()

    fun forgetEnded(packageName: String) {
        ended.remove(packageName)
    }

    fun intervals(through: Long): List<UsageInterval> =
        closed +
            open
                .filterValues { it.start < through }
                .map { (packageName, session) ->
                    session.interval(packageName, through, ongoing = true)
                }

    private fun open(packageName: String, at: Long) {
        val previous =
            ended[packageName]?.takeIf { it.endedByPause || at - it.endedAt <= MAX_BLINK }
        open[packageName] = OpenSession(previous?.sessionStart ?: at, at)
        if (previous?.endedByPause == true)
            ended[packageName] = previous.copy(endedAt = at, endedByPause = false)
    }

    private fun close(packageName: String, at: Long, paused: Boolean) {
        val session = open.getValue(packageName)
        open.remove(packageName)
        if (at == session.start) return
        closed += session.interval(packageName, at, ongoing = false)
        ended[packageName] = EndedSession(session.sessionStart, at, endedByPause = paused)
    }

    private fun OpenSession.interval(packageName: String, end: Long, ongoing: Boolean) =
        UsageInterval(packageName, TimeRange(start, end), sessionStart, ongoing)

    companion object {
        const val MAX_BLINK = 1_000L
    }
}
