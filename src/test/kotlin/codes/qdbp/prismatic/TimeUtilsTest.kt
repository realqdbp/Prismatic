package codes.qdbp.prismatic

import codes.qdbp.prismatic.settings.Settings
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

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


    private fun hour(int: Int) = LocalTime.of(int, 0)
}