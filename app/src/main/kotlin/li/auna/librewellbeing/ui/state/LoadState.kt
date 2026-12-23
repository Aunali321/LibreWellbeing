package li.auna.librewellbeing.ui.state

import android.database.SQLException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>

    data object Failed : LoadState<Nothing>

    data class Loaded<T>(val value: T) : LoadState<T>
}

fun <T> Flow<T>.asLoadState(): Flow<LoadState<T>> =
    map<T, LoadState<T>> { LoadState.Loaded(it) }
        .catch { cause -> if (cause is SQLException) emit(LoadState.Failed) else throw cause }
