package li.auna.librewellbeing.domain.tracking

class ResumedActivities(initial: List<ActivityRecord> = emptyList()) {
    private val records = initial.associateByTo(LinkedHashMap()) { it.packageName to it.activity }

    val all: List<ActivityRecord>
        get() = records.values.toList()

    val resumed: List<ActivityRecord>
        get() = records.values.filter { it.resumed > 0 }

    fun accept(event: TrackingEvent) =
        when (event.kind) {
            EventKind.RESUMED,
            EventKind.CONTINUED -> resume(event)
            EventKind.PAUSED -> pause(event)
            EventKind.STOPPED -> stop(event)
            else -> Unit
        }

    fun clear() = records.clear()

    fun forgetPackage(packageName: String) = keep { it.packageName != packageName }

    fun forgetPaused() = all.forEach { put(it.copy(paused = 0)) }

    /** Android pauses every activity when the display sleeps, so older ones lost their pause. */
    fun forgetResumedBefore(at: Long) = keep { it.resumedAt >= at }

    private fun resume(event: TrackingEvent) {
        if (event.packageName.isEmpty()) return
        val record = record(event)
        put(record.copy(resumed = record.resumed + 1, resumedAt = event.at))
    }

    private fun pause(event: TrackingEvent) {
        val record = record(event)
        if (record.resumed > 0)
            put(
                record.copy(
                    resumed = record.resumed - 1,
                    paused = record.paused + 1,
                    pausedAt = event.at,
                )
            )
    }

    /**
     * Android stops a paused instance within ten seconds. Without such a pause, a resumed instance
     * has crashed.
     */
    private fun stop(event: TrackingEvent) {
        val record = record(event)
        val crashed = record.resumed > 0 && event.at - record.pausedAt > LONGEST_STOP
        if (record.paused > 0 && !crashed) put(record.copy(paused = record.paused - 1))
        else if (record.resumed > 0) put(record.copy(resumed = record.resumed - 1))
    }

    private fun record(event: TrackingEvent) =
        records[event.packageName to event.activity]
            ?: ActivityRecord(event.packageName, event.activity)

    private fun put(record: ActivityRecord) {
        val key = record.packageName to record.activity
        if (record.resumed == 0 && record.paused == 0) records.remove(key)
        else records[key] = record
    }

    private fun keep(predicate: (ActivityRecord) -> Boolean) {
        records.values.retainAll(predicate)
    }

    private companion object {
        const val LONGEST_STOP = 10_000L
    }
}
