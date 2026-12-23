package li.auna.librewellbeing.data.android

import android.content.ContentResolver
import android.os.SystemClock
import android.provider.Settings

data class ClockReading(val wall: Long, val elapsedRealtime: Long, val bootCount: Int)

class DeviceClock(private val resolver: ContentResolver) {
    fun read() =
        ClockReading(
            wall = System.currentTimeMillis(),
            elapsedRealtime = SystemClock.elapsedRealtime(),
            bootCount = Settings.Global.getInt(resolver, Settings.Global.BOOT_COUNT),
        )
}
