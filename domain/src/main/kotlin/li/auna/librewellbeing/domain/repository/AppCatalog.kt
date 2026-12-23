package li.auna.librewellbeing.domain.repository

import li.auna.librewellbeing.domain.model.AppInfo

interface AppCatalog {
    suspend fun installed(): List<AppInfo>

    suspend fun info(packageName: String): AppInfo
}
