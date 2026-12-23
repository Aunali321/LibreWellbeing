package li.auna.librewellbeing.domain.model

import kotlinx.serialization.Serializable

/** Half-open `[start, end)` in epoch milliseconds. */
@Serializable
data class TimeRange(val start: Long, val end: Long) {
    init {
        require(end >= start) { "Range ends before it starts: $start..$end" }
    }

    val duration: Long
        get() = end - start

    operator fun contains(instant: Long) = instant in start until end

    fun overlaps(other: TimeRange) = start < other.end && other.start < end

    fun clip(bounds: TimeRange): TimeRange? {
        val from = maxOf(start, bounds.start)
        val to = minOf(end, bounds.end)
        return if (from < to) TimeRange(from, to) else null
    }
}

fun Iterable<TimeRange>.merged(): List<TimeRange> =
    sortedBy { it.start }
        .fold(mutableListOf()) { merged, range ->
            val last = merged.lastOrNull()
            if (last != null && range.start <= last.end)
                merged[merged.lastIndex] = TimeRange(last.start, maxOf(last.end, range.end))
            else merged += range
            merged
        }

fun Iterable<TimeRange>.unionDuration(): Long = merged().sumOf { it.duration }
