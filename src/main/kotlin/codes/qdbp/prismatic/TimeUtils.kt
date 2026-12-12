package codes.qdbp.prismatic

import codes.qdbp.prismatic.PluginManager.CLOCK
import codes.qdbp.prismatic.PluginManager.settings
import java.time.Clock
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit.SECONDS
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun LocalDateTime.isInDarkThemeTime(): Boolean {
    val (darkStart, darkEnd) = settings.darkZone(this)

    return this.isBetweenInclusive(darkStart, darkEnd.plusSeconds(59))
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

fun secondsUntilThemeChange(clock: Clock = CLOCK): Duration {
    val now = LocalDateTime.now(clock).truncatedTo(SECONDS)
    val (darkStart, darkEnd) = settings.darkZone(now)

    val untilStart = SECONDS.between(now, darkStart) // inclusive
    val untilEnd = SECONDS.between(now, darkEnd.plusMinutes(1)) // full min inclusive

    println("Current Time: ${now} | Start: $darkStart | End: $darkEnd")
    println("UNTIL START: $untilStart | UNTIL END: $untilEnd")
    return when(now.isInDarkThemeTime()) {
        true if untilEnd <= 0 -> SECONDS.between(now, darkEnd.plusMinutes(1).plusDays(1))
        true -> untilEnd
        false if untilStart <= 0 -> SECONDS.between(now, darkStart.plusDays(1))
        false -> untilStart
    }.seconds
}