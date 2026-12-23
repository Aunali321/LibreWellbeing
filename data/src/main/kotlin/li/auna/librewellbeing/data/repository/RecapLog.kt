package li.auna.librewellbeing.data.repository

import java.time.LocalDate
import li.auna.librewellbeing.data.database.RecapEntity
import li.auna.librewellbeing.data.database.UsageDatabase

class RecapLog(database: UsageDatabase) {
    private val dao = database.recapDao()

    suspend fun isDelivered(day: LocalDate) = dao.isDelivered(day.toString())

    suspend fun recordDelivery(day: LocalDate) =
        dao.save(RecapEntity(day.toString(), System.currentTimeMillis()))
}
