package li.auna.librewellbeing.background.tracking

import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import li.auna.librewellbeing.data.android.DeviceAccess
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.model.CollectionState
import li.auna.librewellbeing.domain.model.CollectionStatus
import li.auna.librewellbeing.domain.model.DevicePermissions
import li.auna.librewellbeing.domain.repository.CollectionController
import li.auna.librewellbeing.domain.repository.TrackingRepository

class DeviceCollectionController(
    private val collector: UsageCollector,
    private val supervisor: CollectionSupervisor,
    private val access: DeviceAccess,
    private val limits: BackgroundLimits,
    tracking: TrackingRepository,
    service: CollectorStatus,
) : CollectionController {
    override val permissions: StateFlow<DevicePermissions> = access.permissions

    private val isStalled: Flow<Boolean> =
        combine(collector.collectedUntil, collector.failedAt, service.isRunning, minutes()) {
            collectedUntil,
            failedAt,
            isRunning,
            now ->
            failedAt != null ||
                collectedUntil != null && !isRunning && now - collectedUntil > MISSED_RECOVERY
        }

    override val status: Flow<CollectionStatus> =
        combine(tracking.rules, permissions, isStalled, collector.collectedUntil) {
                rules,
                permissions,
                isStalled,
                collectedUntil ->
                CollectionStatus(
                    state =
                        when {
                            !permissions.usageAccess -> CollectionState.USAGE_ACCESS_MISSING
                            !rules.enabled -> CollectionState.PAUSED
                            isStalled -> CollectionState.STALLED
                            else -> CollectionState.ACTIVE
                        },
                    lastCollected = collectedUntil,
                    backgroundRestricted = limits.apply(),
                )
            }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)

    override suspend fun onAppVisible() {
        access.refresh()
        supervisor.ensureRunning()
        collector.collect()
    }

    private fun minutes() = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1.minutes)
        }
    }

    private companion object {
        val MISSED_RECOVERY = 1.hours.inWholeMilliseconds
    }
}
