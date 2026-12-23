package li.auna.librewellbeing.domain.tracking

enum class EventKind {
    RESUMED,
    PAUSED,
    STOPPED,
    SCREEN_ON,
    SCREEN_OFF,
    KEYGUARD_SHOWN,
    KEYGUARD_HIDDEN,
    SHUTDOWN,
    STARTUP,
    TRACKING_PAUSED,
    TRACKING_RESUMED,
    APP_EXCLUDED,
    CONTINUED,
    HISTORY_LOST,
    HISTORY_RESTORED,
    CLOCK_CHANGED,
    CLOCK_SETTLED,
}

/**
 * [packageName] is empty when the app must stay anonymous or is no app at all, like a launcher.
 * [order] is the position among events of the same instant, [ordinal] tells identical ones apart.
 */
data class TrackingEvent(
    val at: Long,
    val kind: EventKind,
    val packageName: String = "",
    val activity: String = "",
    val order: Int = 0,
    val ordinal: Int = 0,
)
