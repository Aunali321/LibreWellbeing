package li.auna.librewellbeing.domain.model

data class TrackingRules(
    val enabled: Boolean = true,
    val excludedPackages: Set<String> = emptySet(),
    val pauseDuringCalls: Boolean = false,
)

data class CollectionStatus(
    val state: CollectionState,
    val lastCollected: Long?,
    val backgroundRestricted: Boolean,
)

enum class CollectionState {
    ACTIVE,
    PAUSED,
    STALLED,
    USAGE_ACCESS_MISSING,
}

data class DevicePermissions(
    val usageAccess: Boolean,
    val notifications: Boolean,
    val phoneState: Boolean,
)
