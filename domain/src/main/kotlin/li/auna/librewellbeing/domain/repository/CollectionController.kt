package li.auna.librewellbeing.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import li.auna.librewellbeing.domain.model.CollectionStatus
import li.auna.librewellbeing.domain.model.DevicePermissions

interface CollectionController {
    val status: Flow<CollectionStatus>
    val permissions: StateFlow<DevicePermissions>

    suspend fun onAppVisible()
}
