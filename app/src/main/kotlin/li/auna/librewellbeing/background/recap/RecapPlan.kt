package li.auna.librewellbeing.background.recap

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

data class RecapPlan(val at: ZonedDateTime, val day: LocalDate) {
    companion object {
        fun next(now: ZonedDateTime, time: LocalTime): RecapPlan {
            val today = now.toLocalDate().atTime(time).atZone(now.zone)
            val at =
                if (today > now) today
                else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
            val date = at.toLocalDate()
            return RecapPlan(at, day = if (time < LocalTime.NOON) date.minusDays(1) else date)
        }
    }
}
