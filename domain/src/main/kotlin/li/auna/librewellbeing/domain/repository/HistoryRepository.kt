package li.auna.librewellbeing.domain.repository

interface HistoryRepository {
    suspend fun deleteAll()

    suspend fun deleteApp(packageName: String)
}
