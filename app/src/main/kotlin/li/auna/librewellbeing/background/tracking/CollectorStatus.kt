package li.auna.librewellbeing.background.tracking

import kotlinx.coroutines.flow.MutableStateFlow

class CollectorStatus {
    val isRunning = MutableStateFlow(false)
}
