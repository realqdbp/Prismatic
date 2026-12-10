package codes.qdbp.prismatic

import codes.qdbp.prismatic.settings.Settings
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class TimeUtilsTest {

    @Before
    fun setUp() {
        mockkObject(PluginManager)
        every { PluginManager.settings } returns settings
    }

    private val settings = mockk<Settings>()

    private val date = LocalDate.now()

    @Test
    fun `isInDarkThemeTime - time before DarkThemeTime returns false`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(9))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time exactly before DarkThemeTime returns false`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, LocalTime.of(9, 59, 59))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time in DarkThemeTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(15))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time after DarkThemeTime returns false`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(21))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time on start of DarkThemeTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(10))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time on end DarkThemeTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(20))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time on exact end DarkThemeTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, LocalTime.of(20, 0, 59))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time before DarkThemeTime when endTime is after startTime returns false`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(20))
        val darkEnd = LocalDateTime.of(date.plusDays(1), hour(10))
        val now = LocalDateTime.of(date, hour(19))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time in DarkThemeTime when endTime is after startTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(20))
        val darkEnd = LocalDateTime.of(date.plusDays(1), hour(10))
        val now = LocalDateTime.of(date, hour(21))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time after DarkThemeTime when endTime is after startTime returns false`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(20))
        val darkEnd = LocalDateTime.of(date.plusDays(1), hour(10))
        val now = LocalDateTime.of(date, hour(11))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertFalse(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time on start of DarkThemeTime when endTime is after startTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(20))
        val darkEnd = LocalDateTime.of(date.plusDays(1), hour(10))
        val now = LocalDateTime.of(date, hour(10))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }

    @Test
    fun `isInDarkThemeTime - time on end of DarkThemeTime when endTime is after startTime returns true`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(20))
        val darkEnd = LocalDateTime.of(date.plusDays(1), hour(10))
        val now = LocalDateTime.of(date, hour(20))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd

        val isInDarkTime = now.isInDarkThemeTime()

        // THEN
        assertTrue(isInDarkTime)
    }


    @Test
    fun `secondsUntilThemeChange - time before DarkThemeTime returns time until darkStart`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(9))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            1.hours,
            untilThemeChangeTime
        )
    }

    @Test
    fun `secondsUntilThemeChange - time in DarkThemeTime returns time until darkEnd + padding`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(15))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            5.hours + 1.minutes,
            untilThemeChangeTime
        )
    }

    @Test
    fun `secondsUntilThemeChange - time after DarkThemeTime returns time until darkStartNextDay`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(21))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            13.hours,
            untilThemeChangeTime
        )
    }

    @Test
    fun `secondsUntilThemeChange - time on start of DarkThemeTime returns time until darkEnd + padding`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(10))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            10.hours + 1.minutes,
            untilThemeChangeTime
        )
    }

    @Test
    fun `secondsUntilThemeChange - time on end of DarkThemeTime returns 1 minute`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, hour(20))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            1.minutes,
            untilThemeChangeTime
        )
    }

    @Test
    fun `secondsUntilThemeChange - time on exact end of DarkThemeTime returns 1 second`() {

        // GIVEN
        val darkStart = LocalDateTime.of(date, hour(10))
        val darkEnd = LocalDateTime.of(date, hour(20))
        val now = LocalDateTime.of(date, LocalTime.of(20, 0, 59))

        // WHEN
        every { settings.darkStartAsLocalDateTime() } returns darkStart
        every { settings.darkEndAsLocalDateTime() } returns darkEnd
        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns now

        val untilThemeChangeTime = secondsUntilThemeChange()

        // THEN
        assertEquals(
            1.seconds,
            untilThemeChangeTime
        )
    }

    private fun hour(int: Int) = LocalTime.of(int, 0)
}