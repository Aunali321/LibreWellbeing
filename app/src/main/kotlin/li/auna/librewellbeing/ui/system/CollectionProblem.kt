package li.auna.librewellbeing.ui.system

import androidx.annotation.StringRes
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.CollectionState
import li.auna.librewellbeing.domain.model.CollectionStatus

enum class CollectionProblem(
    @StringRes val title: Int,
    @StringRes val text: Int,
    @StringRes val fix: Int,
) {
    ACCESS_MISSING(R.string.problem_access, R.string.problem_access_text, R.string.allow),
    STALLED(R.string.problem_stalled, R.string.problem_stalled_text, R.string.fix),
    PAUSED(R.string.problem_paused, R.string.problem_paused_text, R.string.resume),
    RESTRICTED(R.string.problem_restricted, R.string.problem_restricted_text, R.string.fix),
}

fun CollectionStatus.problem(): CollectionProblem? =
    when (state) {
        CollectionState.USAGE_ACCESS_MISSING -> CollectionProblem.ACCESS_MISSING
        CollectionState.STALLED -> CollectionProblem.STALLED
        CollectionState.PAUSED -> CollectionProblem.PAUSED
        CollectionState.ACTIVE -> CollectionProblem.RESTRICTED.takeIf { backgroundRestricted }
    }
