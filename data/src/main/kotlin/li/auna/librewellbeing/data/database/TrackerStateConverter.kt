package li.auna.librewellbeing.data.database

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.json.Json
import li.auna.librewellbeing.domain.tracking.TrackerState

class TrackerStateConverter {
    @ColumnTypeConverter fun decode(json: String): TrackerState = Json.decodeFromString(json)

    @ColumnTypeConverter fun encode(state: TrackerState): String = Json.encodeToString(state)
}
