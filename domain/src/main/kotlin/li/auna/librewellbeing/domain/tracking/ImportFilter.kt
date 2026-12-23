package li.auna.librewellbeing.domain.tracking

class ImportFilter(
    private val journal: RuleJournal,
    private val importFloor: Long,
    private val deletedBefore: Map<String, Long>,
) {
    fun permits(packageName: String, at: Long) =
        packageName.isNotEmpty() &&
            at >= importFloor &&
            at >= deletedBefore.getOrDefault(packageName, Long.MIN_VALUE) &&
            journal.phaseAt(at).records(packageName)

    /** An app that must stay anonymous still ends the session of the app before it. */
    fun admit(event: TrackingEvent): TrackingEvent? =
        when (event.kind) {
            EventKind.RESUMED ->
                if (permits(event.packageName, event.at)) event else event.anonymous()
            EventKind.PAUSED,
            EventKind.STOPPED -> event.takeIf { permits(it.packageName, it.at) }
            else -> event
        }

    private fun TrackingEvent.anonymous() =
        TrackingEvent(at = at, kind = EventKind.RESUMED, order = order)
}
