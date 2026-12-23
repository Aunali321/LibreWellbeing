package li.auna.librewellbeing.data.repository

import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.repository.HistoryRepository

class CollectedHistoryRepository(private val collector: UsageCollector) : HistoryRepository {
    override suspend fun deleteAll() = collector.deleteAll()

    override suspend fun deleteApp(packageName: String) = collector.deleteApp(packageName)
}
