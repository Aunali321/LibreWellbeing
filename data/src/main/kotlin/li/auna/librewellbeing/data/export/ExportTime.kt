package li.auna.librewellbeing.data.export

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal fun ZoneId.format(at: Long): String =
    DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(Instant.ofEpochMilli(at).atZone(this))
