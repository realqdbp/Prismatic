package codes.qdbp.prismatic

import codes.qdbp.prismatic.PluginManager.settings
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit.SECONDS
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun LocalDateTime.isInDarkThemeTime(): Boolean {
    val darkStart = settings.darkStartAsLocalDateTime()
    val darkEnd = settings.darkEndAsLocalDateTime().plusSeconds(59)

    return this.isBetweenInclusive(darkStart, darkEnd) || this.isBetweenInclusive(darkStart.minusDays(1), darkEnd.minusDays(1))
}

private fun LocalDateTime.isBetweenInclusive(start: LocalDateTime, end: LocalDateTime) =
    this.isAfter(start.minusSeconds(1)) && this.isBefore(end.plusSeconds(1))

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

fun secondsUntilThemeChange(): Duration {
    val darkStart = settings.darkStartAsLocalDateTime()
    val darkEnd = settings.darkEndAsLocalDateTime()

    // Because the DarkTheme times are inclusive, the theme switch needs to take that into account
    // When calculating the time for the next theme switch, we need to take the inclusiveness into account.
    // If we are coming into the darkTheme zone, we need to have inclusiveness
    // If we are currently in the darkTheme zone, and the next switch happens to be to lightTheme, we don't have inclusiveness
    // Therefore, the switch happens either exactly at the time, or with one minute of delay
    val now = LocalDateTime.now()

    val untilStart = SECONDS.between(now, darkStart) // inclusive
    val untilEnd = SECONDS.between(now, darkEnd.plusMinutes(1)) // full min inclusive

    println("Current Time: ${LocalDateTime.now()} | Start: $darkStart | End: $darkEnd")
    println("UNTIL START: $untilStart | UNTIL END: $untilEnd")
    return if (untilStart <= 0 && untilEnd <= 0) SECONDS.between(now, darkStart.plusDays(1)).seconds
    else if (untilStart <= 0) untilEnd.seconds
    else untilStart.seconds
}