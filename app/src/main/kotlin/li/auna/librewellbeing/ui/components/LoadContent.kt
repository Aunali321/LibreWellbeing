package li.auna.librewellbeing.ui.components

import androidx.compose.runtime.Composable
import li.auna.librewellbeing.ui.state.LoadState

@Composable
fun <T> LoadContent(state: LoadState<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (state) {
        LoadState.Loading -> Loading()
        LoadState.Failed -> FailedMessage(onRetry)
        is LoadState.Loaded -> content(state.value)
    }
}
