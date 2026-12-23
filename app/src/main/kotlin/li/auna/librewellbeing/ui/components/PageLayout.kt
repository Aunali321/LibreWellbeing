package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.ui.theme.Dimens

private val TwoColumnWidth = 680.dp
private val BottomRoom = 104.dp

@Stable
class TwoPartState(internal val first: LazyListState, internal val second: LazyListState) {
    internal var joined = true

    suspend fun scrollToSide(index: Int, mainItems: Int) =
        if (joined) first.animateScrollToItem(mainItems + index)
        else second.animateScrollToItem(index)
}

@Composable
fun rememberTwoPartState(): TwoPartState {
    val first = rememberLazyListState()
    val second = rememberLazyListState()
    return remember(first, second) { TwoPartState(first, second) }
}

@Composable
fun TwoPartList(
    main: LazyListScope.() -> Unit,
    side: LazyListScope.() -> Unit,
    modifier: Modifier = Modifier,
    state: TwoPartState = rememberTwoPartState(),
    contentPadding: PaddingValues = PaddingValues(),
) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val joined = maxWidth < TwoColumnWidth
        SideEffect { state.joined = joined }
        if (joined)
            GroupedList(contentPadding = contentPadding, state = state.first) {
                main()
                side()
            }
        else
            Row {
                GroupedList(Modifier.weight(1f), contentPadding, state.first, main)
                GroupedList(Modifier.weight(1f), contentPadding, state.second, side)
            }
    }
}

@Composable
fun GroupedList(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    state: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val insets = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = Dimens.readableWidth).fillMaxHeight(),
            state = state,
            contentPadding =
                PaddingValues(
                    start = Dimens.screenPadding,
                    end = Dimens.screenPadding,
                    top = contentPadding.calculateTopPadding() + 4.dp,
                    bottom = insets + BottomRoom,
                ),
            verticalArrangement = Arrangement.spacedBy(Dimens.groupGap),
            content = content,
        )
    }
}
