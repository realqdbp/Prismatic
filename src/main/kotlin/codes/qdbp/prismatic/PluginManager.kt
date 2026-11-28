package codes.qdbp.prismatic

import codes.qdbp.prismatic.settings.Settings
import codes.qdbp.prismatic.settings.toLocalTime
import com.intellij.ide.AppLifecycleListener
import com.intellij.ide.actions.QuickChangeLookAndFeel
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.laf.UIThemeLookAndFeelInfo
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import kotlinx.coroutines.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit.SECONDS
import kotlin.time.Duration.Companion.seconds


internal const val DEFAULT_TIME_FOR_DARK_THEME_START = "18:00"
internal const val DEFAULT_TIME_FOR_DARK_THEME_END = "06:00"

internal object PluginManager : AppLifecycleListener {

    lateinit var lafManager: LafManager
    lateinit var themeUpdateScheduler: ThemeUpdateScheduler
    lateinit var settings: Settings

    override fun appFrameCreated(commandLineArgs: List<String?>) {
        ApplicationManager.getApplication().invokeLater {
            lafManager = LafManager.getInstance()
            themeUpdateScheduler = service<ThemeUpdateScheduler>()
            settings = Settings.getInstance()

            updateThemeByTime()
            themeUpdateScheduler.scheduleThemeUpdate()
        }
    }

    internal fun updateThemeByTime() {
        val targetTheme = if (LocalTime.now().isInDarkThemeTime()) settings.darkTheme else settings.lightTheme

        val theme = themeByNameOrDefault(targetTheme)
        QuickChangeLookAndFeel.switchLafAndUpdateUI(lafManager, theme, false)
    }

    internal fun themeByNameOrDefault(name: String): UIThemeLookAndFeelInfo {
        return lafManager.installedThemes.firstOrNull { it.name == name } ?: lafManager.installedThemes.first()
    }

    private fun LocalTime.isInDarkThemeTime(): Boolean {
        // isAfter/isBefore are not inclusive, therefore pad start/end times with 1 minute
        val darkStart = settings.timeForDarkThemeStart.toLocalTime().minusMinutes(1)
        val darkEnd = settings.timeForDarkThemeEnd.toLocalTime().plusMinutes(1)

        // must use DateTime for calculations to take next day into account
        return if (darkEnd.isBefore(darkStart)) {
            val (darkStartDateTime, darkEndDateTime) = getDateTimes(darkStart, darkEnd)

            val thisDateTime = LocalDateTime.of(LocalDate.now(), this)
            thisDateTime.isAfter(darkStartDateTime) && thisDateTime.isBefore(darkEndDateTime)
        } else this.isAfter(darkStart) && this.isBefore(darkEnd)
    }


    @Service
    internal class ThemeUpdateScheduler(private val coroutineScope: CoroutineScope) {
        private var job: Job? = null

        fun scheduleThemeUpdate() {
            job?.cancel()
            val darkStart = settings.timeForDarkThemeStart.toLocalTime()
            val darkEnd = settings.timeForDarkThemeEnd.toLocalTime()

            // Because the DarkTheme times are inclusive, the theme switch needs to take that into account
            // When calculating the time for the next theme switch, we need to take the inclusiveness into account.
            // If we are coming into the darkTheme zone, we need to have inclusiveness
            // If we are currently in the darkTheme zone, and the next switch happens to be to lightTheme, we don't have inclusiveness
            // Therefore, the switch happens either exactly at the time, or with one minute of delay
            val timeUntilThemeChange = if (darkEnd.isBefore(darkStart)) {
                val nowDateTime = LocalDateTime.now()
                val (darkStartDateTime, darkEndDateTime) = getDateTimes(darkStart, darkEnd)

                maxOf(
                    SECONDS.between(nowDateTime, darkStartDateTime),
                    SECONDS.between(nowDateTime, darkEndDateTime.plusSeconds(61))
                )
            } else {
                val nowTime = LocalTime.now()
                maxOf(
                    SECONDS.between(nowTime, darkStart),
                    SECONDS.between(nowTime, darkEnd.plusSeconds(61))
                )
            }

            println(timeUntilThemeChange)

            job = coroutineScope.launch {
                delay(timeUntilThemeChange.seconds)
                withContext(Dispatchers.EDT) { updateThemeByTime() }
            }
        }
    }

    private fun getDateTimes(start: LocalTime, end: LocalTime): Pair<LocalDateTime, LocalDateTime> {
        val nowDate = LocalDate.now()
        return LocalDateTime.of(nowDate, start) to LocalDateTime.of(nowDate.plusDays(1), end)
    }
}