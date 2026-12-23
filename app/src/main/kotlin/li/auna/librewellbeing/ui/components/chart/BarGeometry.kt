package li.auna.librewellbeing.ui.components.chart

import java.util.concurrent.TimeUnit
import kotlin.math.ceil

data class Bar(val value: Long?, val label: String?, val detail: String, val spoken: String)

enum class BarUnit(private val steps: List<Long>) {
    DURATION(
        listOf(5L, 10, 15, 20, 30, 60, 120, 180, 240, 360, 480).map(TimeUnit.MINUTES::toMillis)
    ),
    COUNT(listOf(1, 2, 5, 10, 20, 50, 100, 200, 500, 1_000, 2_000));

    fun scaleUpTo(highest: Long): BarScale {
        val step = steps.first { highest <= it * MAX_STEPS || it == steps.last() }
        return BarScale(step, ceil(highest.toDouble() / step).toInt().coerceAtLeast(1))
    }

    private companion object {
        const val MAX_STEPS = 3
    }
}

data class BarScale(val step: Long, val steps: Int) {
    val max: Long
        get() = step * steps

    val marks: List<Long>
        get() = List(steps + 1) { it * step }
}

data class BarSlots(val count: Int, val slot: Float, val bar: Float) {
    fun center(index: Int): Float = slot * (index + 0.5f)

    companion object {
        private const val FILL = 0.72f

        fun of(count: Int, width: Float, maxBar: Float): BarSlots {
            val slot = width / count
            return BarSlots(count, slot, minOf(slot * FILL, maxBar))
        }
    }
}
