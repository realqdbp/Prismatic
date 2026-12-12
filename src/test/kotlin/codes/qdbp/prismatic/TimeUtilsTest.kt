package codes.qdbp.prismatic

import codes.qdbp.prismatic.settings.Settings
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.*
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class TimeUtilsTest {

    private lateinit var settings: Settings

    @Before
    fun setUp() {
        settings = Settings()
        mockkObject(PluginManager)
        every { PluginManager.settings } returns settings
    }

    @After
    fun cleanUp() {
        unmockkObject(PluginManager)
    }

    private val date = LocalDate.now()

    @Test
    fun `isInDarkThemeTime - same day time before darkStart returns false`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, hour(9))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - same day one second before darkStart returns false`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, LocalTime.of(9, 59, 59))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - same day time at darkStart returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, hour(10))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - same day time inside window returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, hour(15))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - same day time within inclusive end minute returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, LocalTime.of(20, 0, 59))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - same day time right after inclusive end minute returns false`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val now = LocalDateTime.of(date, LocalTime.of(20, 1, 0))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - overnight after start returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val now = LocalDateTime.of(date, LocalTime.of(22, 0))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - overnight before end returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val now = LocalDateTime.of(date, LocalTime.of(11, 59))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - overnight within inclusive end minute returns true`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val now = LocalDateTime.of(date, LocalTime.of(12, 0, 59))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - overnight right after inclusive end minute returns false`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val now = LocalDateTime.of(date, LocalTime.of(12, 1, 0))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - overnight daytime gap between end and start returns false`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val now = LocalDateTime.of(date, LocalTime.of(14, 0))

        // WHEN
        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day before darkStart returns time until darkStart`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(9)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.hours, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day one second before darkStart returns one second`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(9, 59, 59)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.seconds, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day at darkStart returns time until darkEnd plus padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(10)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(10.hours + 1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day in DarkThemeTime returns time until darkEnd plus padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(15)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(5.hours + 1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day at darkEnd returns one minute padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(20)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day one second before darkEnd plus padding returns one second`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(20, 0, 59)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.seconds, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day in beginning DarkThemeTime returns time until darkStartNextDay`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(20, 1)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(13.hours + 59.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day after DarkThemeTime returns time until darkStartNextDay`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(21)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(13.hours, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - overnight before darkStart returns time until today darkEnd plus padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val nowClock = clockAt(11, 59)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(2.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - overnight at darkEnd returns one minute padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val nowClock = clockAt(12)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - overnight in daytime zone returns time until today darkStart`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val nowClock = clockAt(14)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(2.hours + 30.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - overnight before midnight returns time until tomorrow darkEnd plus padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val nowClock = clockAt(22)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(14.hours + 1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - overnight after midnight returns time until today darkEnd plus padding`() {
        // GIVEN
        settings.timeForDarkThemeStart = "16:30"
        settings.timeForDarkThemeEnd = "12:00"
        val nowClock = clockAt(2)

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(10.hours + 1.minutes, untilThemeChangeTime)
    }

    @Test
    fun `secondsUntilThemeChange - same day before darkStart with milliseconds extra time returns time until darkStart in full seconds`() {
        // GIVEN
        settings.timeForDarkThemeStart = "10:00"
        settings.timeForDarkThemeEnd = "20:00"
        val nowClock = clockAt(LocalDateTime.of(date, hour(9).plusNanos(1)))
        // calc only happens on seconds, so they should be floored

        // WHEN
        val untilThemeChangeTime = secondsUntilThemeChange(nowClock)

        // THEN
        assertEquals(1.hours, untilThemeChangeTime)
    }

    private fun hour(hour: Int) = LocalTime.of(hour, 0)

    private fun clockAt(hour: Int, minute: Int = 0, second: Int = 0, nano: Int = 0, date: LocalDate = this.date) = Clock.fixed(
        LocalDateTime.of(date, LocalTime.of(hour, minute, second, nano))
            .atZone(ZoneId.systemDefault())
            .toInstant(),
        ZoneId.systemDefault()
    )
    
    private fun clockAt(time: LocalDateTime) = clockAt(time.hour, time.minute, time.second, time.nano, time.toLocalDate())
}