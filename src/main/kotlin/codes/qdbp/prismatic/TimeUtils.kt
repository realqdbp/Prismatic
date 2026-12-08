package codes.qdbp.prismatic

import codes.qdbp.prismatic.PluginManager.settings
import java.time.LocalDateTime
import java.time.LocalTime

fun LocalDateTime.isInDarkThemeTime(): Boolean {
    // isAfter/isBefore are not inclusive, therefore pad start/end times with 1 minute
    val darkStart = settings.darkStartAsLocalDateTime().minusMinutes(1)
    val darkEnd = settings.darkEndAsLocalDateTime().plusMinutes(1)

    return this.isBetween(darkStart, darkEnd) || this.isBetween(darkStart.minusDays(1), darkEnd.minusDays(1))
}

private fun LocalDateTime.isBetween(start: LocalDateTime, end: LocalDateTime) = this.isAfter(start) && this.isBefore(end)

fun String.asTimeString(): String {
    return try {
        val parts = this.split(":")
        String.format("%02d:%02d", parts[0].toIntOrZero(), parts[1].toIntOrZero())
    } catch (_: Exception) { "00:00" }
}

fun String.toLocalTime(): LocalTime {
    return try {
        val parts = this.split(":")
        LocalTime.of(parts[0].toIntOrZero(), parts[1].toIntOrZero())
    } catch (_: Exception) { LocalTime.of(0, 0) }
}

fun String.toIntOrZero() = this.toIntOrNull() ?: 0